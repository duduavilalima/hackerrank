package com.example.threadspratica.intermediario;

import static com.example.threadspratica.support.ThreadTestSupport.runConcurrently;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import java.io.IOException;
import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.example.threadspratica.support.ThreadTestSupport.ConcurrencyProbe;

/** M01 — Limitador de concorrência (Semaphore). */
class M01ConcurrencyLimiterTest {

    private static void executeQuietly(M01ConcurrencyLimiter limiter, ConcurrencyProbe probe, long millis) {
        try {
            limiter.execute(() -> {
                probe.work(millis);
                return null;
            });
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    @Nested
    @Tag("visible")
    class Visible {

        @Test
        void M01_shouldReturnTaskResult() throws Exception {
            M01ConcurrencyLimiter limiter = new M01ConcurrencyLimiter(2);
            assertThat(limiter.execute(() -> "ok")).isEqualTo("ok");
        }

        @Test
        void M01_allPermitsAvailableWhenIdle() throws Exception {
            M01ConcurrencyLimiter limiter = new M01ConcurrencyLimiter(3);
            limiter.execute(() -> 1);
            assertThat(limiter.available()).isEqualTo(3);
        }
    }

    @Nested
    @Tag("hidden")
    class Hidden {

        @Test
        void M01_nonPositiveLimitIsRejected() {
            assertThatThrownBy(() -> new M01ConcurrencyLimiter(0)).isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        void M01_neverExceedsLimit() throws InterruptedException {
            M01ConcurrencyLimiter limiter = new M01ConcurrencyLimiter(3);
            ConcurrencyProbe probe = new ConcurrencyProbe();

            runConcurrently(20, () -> executeQuietly(limiter, probe, 30));

            assertThat(probe.max()).as("concorrência máxima").isBetween(2, 3);
            assertThat(limiter.available()).isEqualTo(3);
        }

        @Test
        void M01_allowsUpToLimitInParallel() {
            M01ConcurrencyLimiter limiter = new M01ConcurrencyLimiter(10);
            ConcurrencyProbe probe = new ConcurrencyProbe();
            // 30 tarefas de 100 ms com limite 10: ~300 ms; em série seriam 3 s
            assertTimeoutPreemptively(Duration.ofMillis(900),
                    () -> runConcurrently(30, () -> executeQuietly(limiter, probe, 100)));
        }

        @Test
        void M01_availableReflectsRunningTasks() throws Exception {
            M01ConcurrencyLimiter limiter = new M01ConcurrencyLimiter(3);
            CountDownLatch running = new CountDownLatch(1);
            CountDownLatch release = new CountDownLatch(1);
            Thread worker = new Thread(() -> {
                try {
                    limiter.execute(() -> {
                        running.countDown();
                        release.await();
                        return null;
                    });
                } catch (Exception e) {
                    throw new IllegalStateException(e);
                }
            });
            worker.start();
            running.await();

            assertThat(limiter.available()).isEqualTo(2);

            release.countDown();
            worker.join();
            assertThat(limiter.available()).isEqualTo(3);
        }

        @Test
        void M01_failureIsRethrownAsIsAndPermitIsReleased() {
            M01ConcurrencyLimiter limiter = new M01ConcurrencyLimiter(2);
            IOException boom = new IOException("boom");

            for (int i = 0; i < 100; i++) {
                assertThatThrownBy(() -> limiter.execute(() -> {
                    throw boom;
                })).isSameAs(boom);
            }
            assertThat(limiter.available()).as("vagas depois de 100 falhas").isEqualTo(2);
        }

        @Test
        void M01_interruptWhileWaitingDoesNotLeakPermits() throws Exception {
            M01ConcurrencyLimiter limiter = new M01ConcurrencyLimiter(1);
            CountDownLatch holding = new CountDownLatch(1);
            CountDownLatch release = new CountDownLatch(1);
            Thread holder = new Thread(() -> {
                try {
                    limiter.execute(() -> {
                        holding.countDown();
                        release.await();
                        return null;
                    });
                } catch (Exception e) {
                    throw new IllegalStateException(e);
                }
            });
            holder.start();
            holding.await();

            AtomicBoolean interrupted = new AtomicBoolean();
            Thread waiter = new Thread(() -> {
                try {
                    limiter.execute(() -> "nunca deveria rodar");
                } catch (InterruptedException e) {
                    interrupted.set(true);
                } catch (Exception e) {
                    // outra exceção: interrupted fica false
                }
            });
            waiter.start();
            long deadline = System.currentTimeMillis() + 2_000;
            while (waiter.getState() != Thread.State.WAITING && waiter.getState() != Thread.State.TIMED_WAITING
                    && System.currentTimeMillis() < deadline) {
                Thread.sleep(5);
            }
            waiter.interrupt();
            waiter.join(2_000);

            assertThat(interrupted).as("execute lançou InterruptedException").isTrue();

            release.countDown();
            holder.join(2_000);
            assertThat(limiter.available()).isEqualTo(1);
        }
    }
}
