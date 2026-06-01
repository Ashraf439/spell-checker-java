package org.dev;

import java.util.HashSet;
import java.util.Set;

public class Levenshtein extends Corrector {

    private Dictionary dict;

    public Levenshtein(Dictionary dict) {
        if (dict == null) {
            throw new IllegalArgumentException();
        }

        this.dict = dict;
    }

    public Set<String> getSubstitutions(String s) {
        Set<String> result = new HashSet<>();

        for (int i = 0; i < s.length(); i++) {
            for (char c = 'a'; c <= 'z'; c++) {

                if (c == s.charAt(i)) {
                    continue;
                }

                String word =
                        s.substring(0, i)
                                + c
                                + s.substring(i + 1);

                result.add(word);
            }
        }

        return result;
    }

    public Set<String> getInsertions(String s) {
        Set<String> result = new HashSet<>();

        for (int i = 0; i <= s.length(); i++) {
            for (char c = 'a'; c <= 'z'; c++) {

                String word =
                        s.substring(0, i)
                                + c
                                + s.substring(i);

                result.add(word);
            }
        }

        return result;
    }

    private Set<String> getDeletions(String s) {
        Set<String> result = new HashSet<>();

        for (int i = 0; i < s.length(); i++) {
            result.add(
                    s.substring(0, i)
                            + s.substring(i + 1));
        }

        return result;
    }

    @Override
    public Set<String> getCorrections(String wrong) {

        if (!TokenScanner.isWord(wrong)) {
            throw new IllegalArgumentException();
        }

        String lower = wrong.toLowerCase();

        Set<String> candidates = new HashSet<>();

        candidates.addAll(getSubstitutions(lower));
        candidates.addAll(getInsertions(lower));
        candidates.addAll(getDeletions(lower));

        Set<String> corrections = new HashSet<>();

        for (String candidate : candidates) {
            if (dict.isWord(candidate)) {
                corrections.add(candidate);
            }
        }

        return matchCase(wrong, corrections);
    }
}