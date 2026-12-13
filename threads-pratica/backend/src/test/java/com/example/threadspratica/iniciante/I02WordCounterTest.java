package com.example.threadspratica.iniciante;

import static com.example.threadspratica.support.ThreadTestSupport.assertNoLeakedThreads;
import static com.example.threadspratica.support.ThreadTestSupport.liveThreads;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** I02 — Produtor/consumidor (BlockingQueue). */
class I02WordCounterTest {

    private static final String[] VOCABULARY = {"java", "thread", "lock", "queue", "future", "latch", "pool"};

    private static List<List<String>> randomProducers(int producers, int wordsEach, long seed) {
        Random random = new Random(seed);
        List<List<String>> data = new ArrayList<>();
        for (int p = 0; p < producers; p++) {
            List<String> words = new ArrayList<>();
            for (int i = 0; i < wordsEach; i++) {
                words.add(VOCABULARY[random.nextInt(VOCABULARY.length)]);
            }
            data.add(words);
        }
        return data;
    }

    private static Map<String, Integer> expectedCounts(List<List<String>> data) {
        Map<String, Integer> counts = new HashMap<>();
        data.forEach(list -> list.forEach(w -> counts.merge(w, 1, Integer::sum)));
        return counts;
    }

    @Nested
    @Tag("visible")
    class Visible {

        @Test
        void I02_shouldCountWordsFromTwoProducers() {
            List<List<String>> data = List.of(List.of("a", "b", "a"), List.of("b", "c"));

            assertThat(I02WordCounter.countWords(data, 1))
                    .containsExactlyInAnyOrderEntriesOf(Map.of("a", 2, "b", 2, "c", 1));
        }

        @Test
        void I02_shouldCountWithSeveralConsumers() {
            List<List<String>> data = List.of(List.of("x", "y"), List.of("x"), List.of("x", "z"));

            assertThat(I02WordCounter.countWords(data, 3))
                    .containsExactlyInAnyOrderEntriesOf(Map.of("x", 3, "y", 1, "z", 1));
        }
    }

    @Nested
    @Tag("hidden")
    class Hidden {

        @Test
        void I02_noProducersReturnsEmptyMap() {
            assertThat(I02WordCounter.countWords(List.of(), 2)).isEmpty();
        }

        @Test
        void I02_emptyProducerListsReturnEmptyMap() {
            assertThat(I02WordCounter.countWords(List.of(List.of(), List.of()), 2)).isEmpty();
        }

        @Test
        void I02_nonPositiveConsumersIsRejected() {
            assertThatThrownBy(() -> I02WordCounter.countWords(List.of(List.of("a")), 0))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        void I02_poisonPillIsNotConfusedWithData() {
            List<List<String>> data = List.of(List.of("", "END", "POISON", "__POISON__", "null"), List.of("END"));

            assertThat(I02WordCounter.countWords(data, 2)).containsExactlyInAnyOrderEntriesOf(
                    Map.of("", 1, "END", 2, "POISON", 1, "__POISON__", 1, "null", 1));
        }

        @Test
        void I02_moreConsumersThanWordsDoesNotHang() {
            Map<String, Integer> counts = assertTimeoutPreemptively(Duration.ofSeconds(2),
                    () -> I02WordCounter.countWords(List.of(List.of("solo")), 16));
            assertThat(counts).containsExactlyInAnyOrderEntriesOf(Map.of("solo", 1));
        }

        @Test
        void I02_manyProducersWithSmallQueueDoNotDeadlock() {
            List<List<String>> data = randomProducers(20, 1_000, 7);

            Map<String, Integer> counts = assertTimeoutPreemptively(Duration.ofSeconds(3),
                    () -> I02WordCounter.countWords(data, 1));

            assertThat(counts).containsExactlyInAnyOrderEntriesOf(expectedCounts(data));
        }

        @Test
        void I02_highVolumeCountsAreExact() {
            List<List<String>> data = randomProducers(8, 5_000, 42);

            Map<String, Integer> counts = assertTimeoutPreemptively(Duration.ofSeconds(5),
                    () -> I02WordCounter.countWords(data, 4));

            assertThat(counts).containsExactlyInAnyOrderEntriesOf(expectedCounts(data));
        }

        @Test
        void I02_allThreadsFinishBeforeReturning() throws InterruptedException {
            Set<Thread> before = liveThreads();
            I02WordCounter.countWords(randomProducers(4, 100, 1), 3);
            assertNoLeakedThreads(before);
        }
    }
}
