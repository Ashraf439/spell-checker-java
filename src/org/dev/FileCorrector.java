package org.dev;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class FileCorrector extends Corrector {
	private Map<String, Set<String>> corrections;

	public static class FormatException extends Exception {
		public FormatException() {
			super();
		}
	}

	public FileCorrector(Reader reader) throws IOException, FormatException {
		if (reader == null)
			throw new IllegalArgumentException();

		corrections = new HashMap<>();

		BufferedReader br = new BufferedReader(reader);

		String line;

		while ((line = br.readLine()) != null) {
			String[] parts = line.split(",", -1);

			if (parts.length != 2) {
				throw new FormatException();
			}

			String wrong = parts[0].trim();
			String correct = parts[1].trim();

			if (wrong.isEmpty() || correct.isEmpty()) {
				throw new FormatException();
			}

			wrong = wrong.toLowerCase();
			correct = correct.toLowerCase();

			corrections.putIfAbsent(wrong, new HashSet<>());

			corrections.get(wrong).add(correct);
		}
	}

	public static FileCorrector make(String filename) throws IOException, FormatException {
		Reader r = new FileReader(filename);

		return new FileCorrector(r);
	}

	@Override
	public Set<String> getCorrections(String wrong) {
		// TODO Auto-generated method stub

		if (!isValidWord(wrong)) {
			throw new IllegalArgumentException();
		}

		Set<String> result = new HashSet<>();

		String lower = wrong.toLowerCase();

		if (corrections.containsKey(lower)) {
			result.addAll(corrections.get(lower));
		}

		return matchCase(wrong, result);

	}

	private boolean isValidWord(String word) {

		if (word == null || word.isEmpty()) {
			return false;
		}

		for (int i = 0; i < word.length(); i++) {

			char c = word.charAt(i);

			if (!Character.isLetter(c) && c != '\'') {
				return false;
			}
		}

		return true;
	}
}
