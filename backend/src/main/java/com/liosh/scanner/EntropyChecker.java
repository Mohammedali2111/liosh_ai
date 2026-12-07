package com.liosh.scanner;

import java.util.HashMap;
import java.util.Map;

public class EntropyChecker {

    public static double entropy(String s) {
        Map<Character, Integer> freq = new HashMap<>();
        for (char c : s.toCharArray()) {
            freq.merge(c, 1, Integer::sum);
        }
        double h = 0;
        for (int n : freq.values()) {
            double p = (double) n / s.length();
            h -= p * (Math.log(p) / Math.log(2));
        }
        return h;
    }
}