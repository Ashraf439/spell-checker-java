# Java Spell Checker

A console-based spell checker written in Java that processes input text files, detects misspelled words against a dictionary, and suggests corrections interactively — while preserving all punctuation, spacing, and original formatting.

---

## Features

| Feature | Description |
|---|---|
| Dictionary Validation | Case-insensitive lookup against a custom word list |
| Pluggable Correctors | Swap-based, file-based, and edit-distance strategies |
| Correction Memory | Auto-reuses previously chosen fixes within a session |
| Format Preservation | Punctuation, spacing, and newlines survive untouched |
| Interactive CLI | User-driven correction flow with per-token prompts |

---

## Project Structure

```
src/org/dev/
├── Dictionary.java          # Word storage and lookup (case-insensitive)
├── TokenScanner.java        # Tokenizer — splits input into words, spaces, punctuation
├── Corrector.java           # Abstract base class for correction strategies
├── SwapCorrector.java       # Fixes adjacent letter transpositions (e.g. liek → like)
├── FileCorrector.java       # Loads predefined correction pairs from file
├── Levenshtein.java         # Edit-distance-based suggestion engine (optional)
├── SpellChecker.java        # Core controller — orchestrates the full pipeline
└── SpellCheckerRunner.java  # Entry point — handles file I/O and program wiring
```

---

## Architecture

```
Input File
    │
    ▼
TokenScanner          ← splits text into words / spaces / punctuation
    │
    ▼
Dictionary Lookup     ← identifies misspelled tokens
    │
    ├── Correct? ─────────────────────────────────► Write token as-is
    │
    └── Misspelled?
            │
            ▼
        Corrector (Strategy)
        ├── SwapCorrector
        ├── FileCorrector
        └── Levenshtein
            │
            ▼
        User selects correction
            │
            ▼
        Stored in memory map (reused on repeat occurrences)
            │
            ▼
        Output File (corrected + formatted)
```

### Component Responsibilities

**`TokenScanner`**  
Splits input character-by-character into typed tokens: `WORD`, `SPACE`, `PUNCTUATION`. Ensures the output file is a byte-perfect reproduction of the original — except for corrected words.

**`Dictionary`**  
Backed by a `HashSet<String>` with case normalization on insert and lookup. O(1) average lookup per token.

**`Corrector` (Abstract)**  
Defines the contract: given a misspelled word, return a `Set<String>` of candidate corrections. Concrete strategies extend this class independently.

- `SwapCorrector` — generates all single adjacent-swap variants and filters against the dictionary  
- `FileCorrector` — reads a `corrections.txt` map and returns the mapped value if present  
- `Levenshtein` — computes edit distance against the full dictionary; returns candidates within threshold

**`SpellChecker`**  
Iterates tokens, skips non-words, queries the dictionary, invokes the corrector chain, prompts the user, and maintains a `Map<String, String>` correction memory.

**`SpellCheckerRunner`**  
Bootstraps the application: parses CLI arguments, wires file readers/writers, instantiates the corrector chain, and hands off to `SpellChecker`.

---

## Design Patterns

**Strategy Pattern**  
`Corrector` is an abstract class. `SwapCorrector`, `FileCorrector`, and `Levenshtein` are interchangeable strategies. New correction algorithms can be added without touching `SpellChecker`.

**Separation of Concerns**  
Tokenization, validation, suggestion, user interaction, and I/O are handled by distinct classes with no cross-dependency.

**State via Memory Map**  
A `HashMap<String, String>` inside `SpellChecker` caches user decisions. When the same misspelling recurs, the stored fix is applied automatically — no re-prompting.

---

## Requirements

- Java 8+
- No external dependencies

---

## Build & Run

**Compile**
```bash
javac -d bin src/org/dev/*.java
```

**Run**
```bash
java -cp bin org.dev.SpellCheckerRunner input.txt output.txt dict.txt corrections.txt
```

| Argument | Description |
|---|---|
| `input.txt` | Text file to spell-check |
| `output.txt` | Destination for corrected output |
| `dict.txt` | One valid word per line |
| `corrections.txt` | Comma-separated correction pairs (see below) |

---

## Input File Formats

**`dict.txt`** — one word per line
```
hello
world
like
the
```

**`corrections.txt`** — `misspelling,correction` pairs
```
helo,hello
wrld,world
liek,like
```

---

## Example

**Input (`input.txt`)**
```
helo wrld, I liek Java.
```

**Output (`output.txt`)**
```
hello world, I like Java.
```

---

## Data Structures Used

| Structure | Where | Purpose |
|---|---|---|
| `HashSet<String>` | `Dictionary` | O(1) word lookup |
| `HashMap<String, String>` | `SpellChecker` | Correction memory |
| `List<Token>` | `TokenScanner` | Ordered token stream |
| `Set<String>` | `Corrector` | Candidate suggestion set |

---

## Potential Improvements

- **Auto-correct mode** — skip interactive prompts, apply best suggestion automatically  
- **Persistent memory** — serialize correction map to disk, reload across sessions  
- **Ranked suggestions** — score candidates by frequency or contextual fit  
- **GUI frontend** — Swing or JavaFX interface with inline highlighting  
- **Multi-language support** — parameterize dictionary and correction files per locale

---

## Acknowledgements

Core assignment structure adapted from:  
> University of Pennsylvania — CIS 120 (Spring 2016), HW08  
> https://www.seas.upenn.edu/~cis120/archive/16sp/hw/hw08/

Extensions beyond the original assignment:
- Correction memory system
- Levenshtein-based suggestion engine
- Modular corrector chain architecture

