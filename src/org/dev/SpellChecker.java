package org.dev;

import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.io.Writer;
import java.util.*;

public class SpellChecker {

    private Corrector corrector;
    private Dictionary dictionary;
    private Map<String,String> memory = new HashMap<>();

    public SpellChecker(Corrector c, Dictionary d) {
        if (c == null || d == null) {
            throw new IllegalArgumentException();
        }

        this.corrector = c;
        this.dictionary = d;
    }

    public void checkDocument(
        Reader in,
        InputStream input,
        Writer out) throws IOException {

        TokenScanner ts = new TokenScanner(in);
        Scanner scanner = new Scanner(input);

        while (ts.hasNext()) {

            String token = ts.next();
            token = token.toLowerCase();

            if(memory.containsKey(token)) {
                out.write(memory.get(token));
                continue;
            }

            if(!TokenScanner.isWord(token)) {
                out.write(token);
                continue;
            }

            // If correct → write as is
            if (dictionary.isWord(token)) {
                out.write(token);
                continue;
            }

            // Get suggestions
            Set<String> corrections =
                    corrector.getCorrections(token);

            // If no suggestions → keep original
            if (corrections.isEmpty()) {
                out.write(token + " ");
                continue;
            }

            // Show user options
            System.out.println("\nMisspelled word: " + token);

            List<String> list = new ArrayList<>(corrections);
            Collections.sort(list);

            for (int i = 0; i < list.size(); i++) {
                System.out.println((i + 1) + ") " + list.get(i));
            }

            System.out.println("0) keep original");
            System.out.print("Choice: ");

            int choice;

            while (true) {
                if (scanner.hasNextInt()) {
                    choice = scanner.nextInt();
                    if (choice >= 0 && choice <= list.size()) {
                        break;
                    }
                } else {
                    scanner.next();
                }
                System.out.print("Invalid choice. Try again: ");
            }

            if (choice == 0) {
                out.write(token);
            } else {
                out.write(list.get(choice - 1) + " ");
            }

            String chosen;
            if(choice == 0){
                chosen = token;
            }else{
                chosen = list.get(choice-1);
            }
            memory.put(token,chosen);
        }
        scanner.close();
        out.flush();
    }
}