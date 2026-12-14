package com.example.threadspratica.avancado;

import static com.example.threadspratica.support.ThreadTestSupport.runConcurrently;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import java.time.Duration;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** A01 — Transferências sem deadlock (ordem de locks). */
class A01BankTest {

    @Nested
    @Tag("visible")
    class Visible {

        @Test
        void A01_shouldTransferBetweenAccounts() {
            A01Bank bank = new A01Bank(new long[] {100, 50});

            assertThat(bank.transfer(0, 1, 30)).isTrue();
            assertThat(bank.balance(0)).isEqualTo(70);
            assertThat(bank.balance(1)).isEqualTo(80);
            assertThat(bank.totalBalance()).isEqualTo(150);
        }

        @Test
        void A01_transferWithoutFundsReturnsFalse() {
            A01Bank bank = new A01Bank(new long[] {10, 0});

            assertThat(bank.transfer(0, 1, 11)).isFalse();
            assertThat(bank.balance(0)).isEqualTo(10);
            assertThat(bank.balance(1)).isZero();
        }
    }

    @Nested
    @Tag("hidden")
    class Hidden {

        @Test
        void A01_invalidArgumentsAreRejected() {
            A01Bank bank = new A01Bank(new long[] {100, 100});

            assertThatThrownBy(() -> bank.transfer(0, 0, 1)).isInstanceOf(IllegalArgumentException.class);
            assertThatThrownBy(() -> bank.transfer(0, 2, 1)).isInstanceOf(IllegalArgumentException.class);
            assertThatThrownBy(() -> bank.transfer(-1, 1, 1)).isInstanceOf(IllegalArgumentException.class);
            assertThatThrownBy(() -> bank.transfer(0, 1, 0)).isInstanceOf(IllegalArgumentException.class);
            assertThatThrownBy(() -> bank.balance(5)).isInstanceOf(IllegalArgumentException.class);
            assertThat(bank.totalBalance()).isEqualTo(200);
        }

        @Test
        void A01_negativeInitialBalanceIsRejected() {
            assertThatThrownBy(() -> new A01Bank(new long[] {10, -1})).isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        void A01_crossTransfersDoNotDeadlock() {
            A01Bank bank = new A01Bank(new long[] {1_000_000, 1_000_000});
            AtomicInteger direction = new AtomicInteger();

            assertTimeoutPreemptively(Duration.ofSeconds(5), () -> runConcurrently(2, () -> {
                boolean forward = direction.getAndIncrement() == 0;
                for (int i = 0; i < 200_000; i++) {
                    if (forward) {
                        bank.transfer(0, 1, 1);
                    } else {
                        bank.transfer(1, 0, 1);
                    }
                }
            }), "deadlock? as duas threads devem travar as contas na mesma ordem");

            assertThat(bank.totalBalance()).isEqualTo(2_000_000);
        }

        @Test
        void A01_concurrentDebitsNeverOverdraw() throws InterruptedException {
            for (int round = 0; round < 5; round++) {
                A01Bank bank = new A01Bank(new long[] {100, 0});
                AtomicInteger successes = new AtomicInteger();

                runConcurrently(50, () -> {
                    if (bank.transfer(0, 1, 10)) {
                        successes.incrementAndGet();
                    }
                });

                assertThat(successes.get()).as("transferências aceitas na rodada %d", round).isEqualTo(10);
                assertThat(bank.balance(0)).isZero();
                assertThat(bank.balance(1)).isEqualTo(100);
            }
        }

        @Test
        void A01_randomTransfersPreserveTotalAndNeverGoNegative() {
            long[] initial = new long[10];
            java.util.Arrays.fill(initial, 1_000);
            A01Bank bank = new A01Bank(initial);
            AtomicInteger seeds = new AtomicInteger(42);

            assertTimeoutPreemptively(Duration.ofSeconds(5), () -> runConcurrently(8, () -> {
                Random random = new Random(seeds.getAndIncrement());
                for (int i = 0; i < 50_000; i++) {
                    int from = random.nextInt(10);
                    int to = (from + 1 + random.nextInt(9)) % 10;
                    bank.transfer(from, to, 1 + random.nextInt(50));
                }
            }));

            assertThat(bank.totalBalance()).isEqualTo(10_000);
            for (int i = 0; i < 10; i++) {
                assertThat(bank.balance(i)).as("saldo da conta %d", i).isNotNegative();
            }
        }
    }
}
