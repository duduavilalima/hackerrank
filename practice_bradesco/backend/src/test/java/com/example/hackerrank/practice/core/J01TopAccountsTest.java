package com.example.hackerrank.practice.core;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** J01 — Top N contas por valor movimentado. */
class J01TopAccountsTest {

    private static Transaction tx(String account, String amount) {
        return new Transaction(account, new BigDecimal(amount));
    }

    @Nested
    @Tag("visible")
    class Visible {

        @Test
        void J01_shouldReturnTopNAccountsByTotalDesc() {
            List<Transaction> txs = List.of(
                    tx("alice", "100.00"), tx("bob", "50.00"), tx("carol", "300.00"),
                    tx("alice", "250.00"), tx("bob", "20.00"));

            assertThat(J01TopAccounts.topAccounts(txs, 2)).containsExactly("alice", "carol");
        }

        @Test
        void J01_shouldBreakTiesByAccountName() {
            List<Transaction> txs = List.of(
                    tx("zeta", "100"), tx("alpha", "100"), tx("mike", "100"), tx("big", "500"));

            assertThat(J01TopAccounts.topAccounts(txs, 4)).containsExactly("big", "alpha", "mike", "zeta");
        }
    }

    @Nested
    @Tag("hidden")
    class Hidden {

        @Test
        void J01_shouldReturnEmptyListForEmptyInput() {
            assertThat(J01TopAccounts.topAccounts(List.of(), 3)).isEmpty();
        }

        @Test
        void J01_shouldReturnAllAccountsWhenNExceedsAccountCount() {
            List<Transaction> txs = List.of(tx("a", "1"), tx("b", "2"));

            assertThat(J01TopAccounts.topAccounts(txs, 10)).containsExactly("b", "a");
        }

        @Test
        void J01_shouldIncludeNegativeAmountsInSum() {
            // alice: 1000 - 900 = 100; bob: 200
            List<Transaction> txs = List.of(
                    tx("alice", "1000.00"), tx("bob", "200.00"), tx("alice", "-900.00"));

            assertThat(J01TopAccounts.topAccounts(txs, 2)).containsExactly("bob", "alice");
        }

        @Test
        void J01_shouldCompareTotalsByValueNotByScale() {
            // 10.0 e 10.00 são o mesmo total: o desempate é pelo nome
            List<Transaction> txs = List.of(tx("b", "10.0"), tx("a", "10.00"));

            assertThat(J01TopAccounts.topAccounts(txs, 2)).containsExactly("a", "b");
        }

        @Test
        void J01_shouldHandle100kTransactionsUnderOneSecond() {
            Random random = new Random(42);
            List<Transaction> txs = new ArrayList<>(100_000);
            for (int i = 0; i < 100_000; i++) {
                txs.add(new Transaction("acc-" + random.nextInt(5_000),
                        BigDecimal.valueOf(random.nextInt(10_000), 2)));
            }
            // conta conhecida no topo, por construção
            txs.add(tx("whale", "1000000000.00"));

            List<String> result = assertTimeoutPreemptively(Duration.ofSeconds(1),
                    () -> J01TopAccounts.topAccounts(txs, 10));

            assertThat(result).hasSize(10).first().isEqualTo("whale");
        }
    }
}
