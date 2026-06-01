package org.dev;

import java.io.*;
import java.util.*;

public class TokenScanner implements Iterator<String> {

    private List<String> tokens;
    private int index;

    public TokenScanner(Reader r) throws IOException {
        if (r == null) {
            throw new IllegalArgumentException();
        }

        tokens = new ArrayList<>();
        index = 0;

        BufferedReader br = new BufferedReader(r);
        StringBuilder word = new StringBuilder();

        int ch;
        while ((ch = br.read()) != -1) {

            char c = (char) ch;

            // WORD: letters or apostrophe
            if (Character.isLetter(c) || c == '\'') {
                word.append(c);
            } else {
                // flush word if exists
                if (word.length() > 0) {
                    tokens.add(word.toString());
                    word.setLength(0);
                }
                // add non-word token (punctuation, space, etc.)
                tokens.add(String.valueOf(c));
            }
        }

        // last word
        if (word.length() > 0) {
            tokens.add(word.toString());
        }
    }

    public boolean hasNext() {
        return index < tokens.size();
    }

    public String next() {
        return tokens.get(index++);
    }

    public static boolean isWord(String s) {
        if (s == null || s.isEmpty()) return false;

        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (!Character.isLetter(c) && c != '\'') {
                return false;
            }
        }
        return true;
    }
}