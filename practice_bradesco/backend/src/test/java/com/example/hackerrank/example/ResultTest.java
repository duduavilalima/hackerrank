package com.example.hackerrank.example;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class ResultTest {

    static Stream<Arguments> casos() {
        return Stream.of(
                // remoção em sequência de caracteres repetidos
                Arguments.of("abdgggda", "abdggda", List.of(3, 4, 5)),
                // remoção no início
                Arguments.of("xabc", "abc", List.of(0)),
                // remoção no fim
                Arguments.of("abcx", "abc", List.of(3)),
                // remoção no meio
                Arguments.of("abxc", "abc", List.of(2)),
                // string toda com o mesmo caractere: qualquer índice serve
                Arguments.of("aaaa", "aaa", List.of(0, 1, 2, 3)),
                // str1 com um caractere e str2 vazia
                Arguments.of("a", "", List.of(0)),
                // duas diferenças: nenhuma remoção única resolve
                Arguments.of("axbyc", "abc_", List.of(-1)),
                Arguments.of("abcd", "xyz", List.of(-1)),
                Arguments.of("abcd", "ab_", List.of(-1)),
                // caracteres que não batem após a remoção
                Arguments.of("abcde", "abde", List.of(2)),
                Arguments.of("abcde", "abdf", List.of(-1))
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\" -> \"{1}\" = {2}")
    @MethodSource("casos")
    @DisplayName("Retorna os índices removíveis esperados")
    void retornaIndicesEsperados(String str1, String str2, List<Integer> esperado) {
        assertThat(Result.getRemovableIndices(str1, str2)).isEqualTo(esperado);
    }

    @Test
    @DisplayName("Retorna -1 quando str1 não tem exatamente um caractere a mais")
    void tamanhosIncompativeis() {
        assertThat(Result.getRemovableIndices("abc", "abc")).containsExactly(-1);
        assertThat(Result.getRemovableIndices("ab", "abc")).containsExactly(-1);
        assertThat(Result.getRemovableIndices("abcde", "abc")).containsExactly(-1);
        assertThat(Result.getRemovableIndices("", "")).containsExactly(-1);
    }

    @Test
    @DisplayName("Concorda com a força bruta em entradas aleatórias")
    void concordaComForcaBruta() {
        Random random = new Random(42);
        for (int i = 0; i < 5_000; i++) {
            int m = random.nextInt(8);
            String str2 = aleatoria(random, m);
            String str1 = random.nextBoolean()
                    ? inserirAleatorio(random, str2)
                    : aleatoria(random, m + 1);

            assertThat(Result.getRemovableIndices(str1, str2))
                    .as("str1=%s, str2=%s", str1, str2)
                    .isEqualTo(forcaBruta(str1, str2));
        }
    }

    @Test
    @DisplayName("Processa strings grandes em tempo linear")
    void stringsGrandes() {
        String str2 = "a".repeat(100_000);
        String str1 = str2 + "a";

        List<Integer> result = Result.getRemovableIndices(str1, str2);

        assertThat(result).hasSize(100_001);
        assertThat(result.get(0)).isZero();
        assertThat(result.get(result.size() - 1)).isEqualTo(100_000);
    }

    private static List<Integer> forcaBruta(String str1, String str2) {
        List<Integer> result = new ArrayList<>();
        for (int k = 0; k < str1.length(); k++) {
            String removida = str1.substring(0, k) + str1.substring(k + 1);
            if (removida.equals(str2)) {
                result.add(k);
            }
        }
        if (result.isEmpty()) {
            result.add(-1);
        }
        return result;
    }

    private static String aleatoria(Random random, int tamanho) {
        StringBuilder sb = new StringBuilder(tamanho);
        for (int i = 0; i < tamanho; i++) {
            sb.append((char) ('a' + random.nextInt(2)));
        }
        return sb.toString();
    }

    private static String inserirAleatorio(Random random, String s) {
        int pos = random.nextInt(s.length() + 1);
        char c = (char) ('a' + random.nextInt(2));
        return s.substring(0, pos) + c + s.substring(pos);
    }
}
