package org.dev;

import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.util.HashSet;
import java.util.Set;

public class Dictionary {

	private Set<String> words;

	public Dictionary(TokenScanner ts) throws IOException {
		if (ts == null) {
			throw new IllegalArgumentException();
		}

		words = new HashSet<>();

		while (ts.hasNext()) {

			String token = ts.next();

			if (isValidWord(token)) {
				token = token.toLowerCase();
				words.add(token);
			}
		}
	}

	private boolean isValidWord(String word) {
		for (int i = 0; i < word.length(); i++) {
			char c = word.charAt(i);
			if (!Character.isLetter(c) && c != '\'') {
				return false;
			}
		}
		return true;
	}

	public static Dictionary make(String filename) throws IOException {
		Reader r = new FileReader(filename);
		TokenScanner ts = new TokenScanner(r);
		return new Dictionary(ts);
	}

	public int getNumWords() {
		return words.size();
	}

	public boolean isWord(String word) {
		if (word == null || word.isEmpty()) {
			return false;
		}
		word = word.trim();
		if (word.isEmpty()) {
			return false;
		}
		return words.contains(word.toLowerCase());
	}
}