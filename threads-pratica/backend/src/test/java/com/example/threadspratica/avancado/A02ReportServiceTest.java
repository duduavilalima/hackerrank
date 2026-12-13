package com.example.threadspratica.avancado;

import static com.example.threadspratica.support.ThreadTestSupport.sleep;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.example.threadspratica.avancado.A02Clients.Order;
import com.example.threadspratica.avancado.A02Clients.OrderClient;
import com.example.threadspratica.avancado.A02Clients.Report;
import com.example.threadspratica.avancado.A02Clients.User;
import com.example.threadspratica.avancado.A02Clients.UserClient;

/** A02 — Relatório assíncrono (CompletableFuture). */
class A02ReportServiceTest {

    ExecutorService executor;

    @BeforeEach
    void setUp() {
        AtomicInteger ids = new AtomicInteger();
        executor = Executors.newFixedThreadPool(4, r -> {
            Thread t = new Thread(r, "report-pool-" + ids.incrementAndGet());
            t.setDaemon(true);
            return t;
        });
    }

    @AfterEach
    void tearDown() {
        executor.shutdownNow();
    }

    private static UserClient user(String name) {
        return id -> new User(id, name);
    }

    private static OrderClient orders(String... totals) {
        return userId -> java.util.Arrays.stream(totals)
                .map(t -> new Order(t.hashCode(), new BigDecimal(t)))
                .toList();
    }

    private static Report await(CompletableFuture<Report> future) throws Exception {
        return future.get(3, TimeUnit.SECONDS);
    }

    @Nested
    @Tag("visible")
    class Visible {

        @Test
        void A02_shouldBuildReportFromUserAndOrders() throws Exception {
            Report report = await(A02ReportService.buildReport(7, user("Ana"), orders("10.50", "4.50"), executor));

            assertThat(report.userName()).isEqualTo("Ana");
            assertThat(report.orderCount()).isEqualTo(2);
            assertThat(report.total()).isEqualByComparingTo("15.00");
        }

        @Test
        void A02_userWithoutOrdersHasZeroTotal() throws Exception {
            Report report = await(A02ReportService.buildReport(7, user("Bia"), orders(), executor));

            assertThat(report.orderCount()).isZero();
            assertThat(report.total()).isEqualByComparingTo(BigDecimal.ZERO);
        }
    }

    @Nested
    @Tag("hidden")
    class Hidden {

        @Test
        void A02_returnsWithoutBlockingTheCaller() throws Exception {
            UserClient slowUser = id -> {
                sleep(300);
                return new User(id, "Caio");
            };
            OrderClient slowOrders = id -> {
                sleep(300);
                return List.of();
            };

            long start = System.nanoTime();
            CompletableFuture<Report> future = A02ReportService.buildReport(1, slowUser, slowOrders, executor);
            long elapsedMs = (System.nanoTime() - start) / 1_000_000;

            assertThat(elapsedMs).as("tempo até buildReport retornar (ms)").isLessThan(100);
            assertThat(await(future).userName()).isEqualTo("Caio");
        }

        @Test
        void A02_callsRunInParallel() {
            UserClient slowUser = id -> {
                sleep(300);
                return new User(id, "Duda");
            };
            OrderClient slowOrders = id -> {
                sleep(300);
                return List.of(new Order(1, BigDecimal.ONE));
            };
            // em série seriam ~600 ms
            Report report = assertTimeoutPreemptively(Duration.ofMillis(520),
                    () -> A02ReportService.buildReport(1, slowUser, slowOrders, executor).join());

            assertThat(report.orderCount()).isEqualTo(1);
        }

        @Test
        void A02_callsRunOnTheGivenExecutor() throws Exception {
            Set<String> threads = ConcurrentHashMap.newKeySet();
            UserClient users = id -> {
                threads.add(Thread.currentThread().getName());
                return new User(id, "Eva");
            };
            OrderClient orders = id -> {
                threads.add(Thread.currentThread().getName());
                return List.of();
            };

            await(A02ReportService.buildReport(1, users, orders, executor));

            assertThat(threads).isNotEmpty().allSatisfy(name -> assertThat(name).startsWith("report-pool-"));
        }

        @Test
        void A02_ordersFailureFallsBackToEmptyReport() throws Exception {
            OrderClient failing = id -> {
                throw new IllegalStateException("orders down");
            };

            Report report = await(A02ReportService.buildReport(1, user("Fábio"), failing, executor));

            assertThat(report.userName()).isEqualTo("Fábio");
            assertThat(report.orderCount()).isZero();
            assertThat(report.total()).isEqualByComparingTo(BigDecimal.ZERO);
        }

        @Test
        void A02_slowOrdersTimeOutAndFallBack() {
            OrderClient hanging = id -> {
                sleep(3_000);
                return List.of(new Order(1, BigDecimal.TEN));
            };

            Report report = assertTimeoutPreemptively(Duration.ofMillis(1_000),
                    () -> A02ReportService.buildReport(1, user("Gil"), hanging, executor).join());

            assertThat(report.orderCount()).isZero();
            assertThat(report.total()).isEqualByComparingTo(BigDecimal.ZERO);
        }

        @Test
        void A02_userFailureCompletesExceptionallyWithOriginalCause() {
            IllegalArgumentException boom = new IllegalArgumentException("user not found");
            UserClient failing = id -> {
                throw boom;
            };

            CompletableFuture<Report> future = A02ReportService.buildReport(1, failing, orders("1.00"), executor);

            assertThatThrownBy(() -> future.get(3, TimeUnit.SECONDS))
                    .isInstanceOf(ExecutionException.class)
                    .cause().isSameAs(boom);
        }

        @Test
        void A02_totalSumsAllOrders() throws Exception {
            Report report = await(A02ReportService.buildReport(1, user("Hugo"),
                    orders("0.10", "0.20", "99.70", "100"), executor));

            assertThat(report.orderCount()).isEqualTo(4);
            assertThat(report.total()).isEqualByComparingTo("200.00");
        }
    }
}
