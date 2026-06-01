package org.dev;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.InputStream;
import java.io.Reader;
import java.io.Writer;

public class SpellCheckerRunner {

    public static void main(String[] args) {

        if (args.length != 4) {
            System.out.println(
                "Usage: java SpellCheckerRunner <in> <out> <dictionary> <corrector>");
            return;
        }

        try {

            String inputFile = args[0];
            String outputFile = args[1];
            String dictionaryFile = args[2];
            String correctorArg = args[3];

            // Create dictionary
            Dictionary dict = Dictionary.make(dictionaryFile);

            // Choose corrector
            Corrector corrector;

            if (correctorArg.equalsIgnoreCase("SWAP")) {
                corrector = new SwapCorrector(dict);

            } else if (correctorArg.equalsIgnoreCase("LEV")) {
                corrector = new Levenshtein(dict);

            } else {
                corrector = FileCorrector.make(correctorArg);
            }

            // Setup I/O
            Reader in = new FileReader(inputFile);
            Writer out = new FileWriter(outputFile);
            InputStream userInput = System.in;

            // Run spell checker
            SpellChecker checker =
                    new SpellChecker(corrector, dict);

            checker.checkDocument(in, userInput, out);

            // Close resources
            in.close();
            out.close();

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}