package com.example.hackerrank.example;

import java.util.ArrayList;
import java.util.List;

public class Result {
    /*
     * Complete the 'getRemovableIndices' function below.
     *
     * The function is expected to return an INTEGER_ARRAY.
     * The function accepts following parameters:
     *  1. STRING str1
     *  2. STRING str2
     */

    public static List<Integer> getRemovableIndices(String str1, String str2) {
        List<Integer> result = new ArrayList<>();

        int n = str1.length();
        int m = str2.length();

        // str1 precisa ter exatamente um caractere a mais que str2
        if (n != m + 1) {
            result.add(-1);
            return result;
        }

        // Prefixo comum: maior p tal que str1[0..p-1] == str2[0..p-1]
        int p = 0;
        while (p < m && str1.charAt(p) == str2.charAt(p)) {
            p++;
        }

        // Sufixo comum (deslocado em 1): menor s tal que str1[s+1..] == str2[s..]
        int s = m;
        while (s > 0 && str1.charAt(s) == str2.charAt(s - 1)) {
            s--;
        }

        for (int k = s; k <= p; k++) {
            result.add(k);
        }

        if (result.isEmpty()) {
            result.add(-1);
        }

        return result;
    }
}
