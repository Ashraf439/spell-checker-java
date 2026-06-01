package org.dev;

import java.util.HashSet;
import java.util.Set;

public class SwapCorrector extends Corrector {
	private Dictionary dict;

	public SwapCorrector(Dictionary dict) {
		if (dict == null)
			throw new IllegalArgumentException();
		this.dict = dict;
	}

	@Override
	public Set<String> getCorrections(String wrong) {
		// TODO Auto-generated method stub
		if (!isValidWord(wrong)) {
			throw new IllegalArgumentException();
		}

		Set<String> correction = new HashSet<>();
		if (dict.isWord(wrong)) {
			return correction;
		}
		String lower = wrong.toLowerCase();

		char[] arr = lower.toCharArray();

		for (int i = 0; i < arr.length - 1; i++) {
			char temp = arr[i];
			arr[i] = arr[i + 1];
			arr[i + 1] = temp;

			String swapped = new String(arr);

			if (dict.isWord(swapped)) {
				correction.add(swapped);
			}

			temp = arr[i];
			arr[i] = arr[i + 1];
			arr[i + 1] = temp;

		}
		return matchCase(wrong, correction);
	}

	private boolean isValidWord(String word) {
		if (word == null || word.isEmpty()) {
			return false;
		}
		word = word.trim();
		if (word.isEmpty()) {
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
