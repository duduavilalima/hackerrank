package com.example.threadspratica.basico;

import static com.example.threadspratica.support.ThreadTestSupport.runConcurrently;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** B02 (variante) — Conta bancária thread-safe com AtomicLong. */
class B02AtomicBankAccountTest {

    @Nested
    @Tag("visible")
    class Visible {

        @Test
        void B02_shouldDepositAndWithdraw() {
            B02AtomicBankAccount account = new B02AtomicBankAccount(100);
            account.deposit(50);

            assertThat(account.withdraw(30)).isTrue();
            assertThat(account.balance()).isEqualTo(120);
        }

        @Test
        void B02_withdrawWithoutFundsReturnsFalse() {
            B02AtomicBankAccount account = new B02AtomicBankAccount(10);

            assertThat(account.withdraw(11)).isFalse();
            assertThat(account.balance()).isEqualTo(10);
        }
    }

    @Nested
    @Tag("hidden")
    class Hidden {

        @Test
        void B02_concurrentDepositsAreNotLost() throws InterruptedException {
            for (int round = 0; round < 5; round++) {
                B02AtomicBankAccount account = new B02AtomicBankAccount(0);
                runConcurrently(8, () -> {
                    for (int i = 0; i < 10_000; i++) {
                        account.deposit(1);
                    }
                });
                assertThat(account.balance()).as("rodada %d", round).isEqualTo(80_000);
            }
        }

        @Test
        void B02_concurrentWithdrawalsNeverOverdraw() throws InterruptedException {
            for (int round = 0; round < 5; round++) {
                B02AtomicBankAccount account = new B02AtomicBankAccount(500);
                AtomicInteger successes = new AtomicInteger();
                runConcurrently(100, () -> {
                    if (account.withdraw(10)) {
                        successes.incrementAndGet();
                    }
                });
                assertThat(successes.get()).as("saques aceitos na rodada %d", round).isEqualTo(50);
                assertThat(account.balance()).isZero();
            }
        }

        @Test
        void B02_mixedOperationsKeepBalanceConsistent() throws InterruptedException {
            B02AtomicBankAccount account = new B02AtomicBankAccount(0);
            AtomicInteger withdrawn = new AtomicInteger();
            runConcurrently(8, () -> {
                boolean depositor = Thread.currentThread().getName().endsWith("0")
                        || Thread.currentThread().getName().endsWith("2")
                        || Thread.currentThread().getName().endsWith("4")
                        || Thread.currentThread().getName().endsWith("6");
                for (int i = 0; i < 10_000; i++) {
                    if (depositor) {
                        account.deposit(1);
                    } else if (account.withdraw(1)) {
                        withdrawn.incrementAndGet();
                    }
                }
            });
            assertThat(account.balance()).isEqualTo(40_000L - withdrawn.get()).isNotNegative();
        }

        @Test
        void B02_invalidAmountsAreRejected() {
            B02AtomicBankAccount account = new B02AtomicBankAccount(100);

            assertThatThrownBy(() -> account.deposit(0)).isInstanceOf(IllegalArgumentException.class);
            assertThatThrownBy(() -> account.deposit(-5)).isInstanceOf(IllegalArgumentException.class);
            assertThatThrownBy(() -> account.withdraw(0)).isInstanceOf(IllegalArgumentException.class);
            assertThatThrownBy(() -> account.withdraw(-5)).isInstanceOf(IllegalArgumentException.class);
            assertThat(account.balance()).isEqualTo(100);
        }

        @Test
        void B02_negativeInitialBalanceIsRejected() {
            assertThatThrownBy(() -> new B02AtomicBankAccount(-1)).isInstanceOf(IllegalArgumentException.class);
        }
    }
}
