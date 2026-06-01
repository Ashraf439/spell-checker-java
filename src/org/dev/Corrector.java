package org.dev;

import java.util.HashSet;
import java.util.Set;

public abstract class Corrector {
	public Corrector() {

	}

	public Set<String> matchCase(String incorrectWord, Set<String> corrections) {
		Set<String> result = new HashSet<>();
		if (incorrectWord.equals(incorrectWord.toUpperCase())) {
			for (String word : corrections) {
				word = word.toUpperCase();
				result.add(word);
			}
		} else if (Character.isUpperCase(incorrectWord.charAt(0))) {
			for (String word : corrections) {
				String corrected = Character.toUpperCase(word.charAt(0)) + word.substring(1).toLowerCase();
				result.add(corrected);
			}
		} else {
			for (String word : corrections) {
				word = word.toLowerCase();
				result.add(word);
			}
		}
		return result;
	}

	public abstract Set<String> getCorrections(String wrong);
}
