package com.ashgrove.escape.content;

import com.ashgrove.escape.model.Difficulty;
import com.ashgrove.escape.puzzle.AttemptResult;
import com.ashgrove.escape.puzzle.CipherPuzzle;
import com.ashgrove.escape.puzzle.NumberLockPuzzle;
import com.ashgrove.escape.puzzle.PatternSequencePuzzle;
import com.ashgrove.escape.puzzle.RiddlePuzzle;
import com.ashgrove.escape.puzzle.WiringPuzzle;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Derives each answer from the text a player actually reads in the game, then feeds it to the
 * puzzle. Editing a clue so that it no longer leads to the solution fails these tests.
 */
class SolvableFromCluesTest {
    private final GameContent content = GameContent.create(Difficulty.MEDIUM, 11);

    private String clue(String id) {
        return content.clue(id).orElseThrow().text();
    }

    private static int roman(String s) {
        Map<Character, Integer> v = Map.of('I', 1, 'V', 5, 'X', 10);
        int total = 0;
        for (int i = 0; i < s.length(); i++) {
            int cur = v.get(s.charAt(i));
            int next = i + 1 < s.length() ? v.get(s.charAt(i + 1)) : 0;
            total += cur < next ? -cur : cur;
        }
        return total;
    }

    @Test
    void studySafeFromRedBookSpines() {
        assertTrue(clue("study_note").contains("red volumes"));
        Matcher m = Pattern.compile("\\b([IVX]+)\\b").matcher(clue("study_books").split("\n\n")[1]);
        StringBuilder code = new StringBuilder();
        while (m.find()) code.append(roman(m.group(1)));
        NumberLockPuzzle safe = (NumberLockPuzzle) content.puzzle("study_safe").orElseThrow();
        assertEquals(AttemptResult.CORRECT, safe.attempt(code.toString()), "derived " + code);
    }

    @Test
    void studyCipherFromLetterAndDisk() {
        Matcher letter = Pattern.compile("\\n\\s+([A-Z ]+)\\n").matcher(clue("study_letter"));
        assertTrue(letter.find());
        Matcher disk = Pattern.compile("outer A against the inner ([A-Z])").matcher(clue("study_disk"));
        assertTrue(disk.find());
        int shift = disk.group(1).charAt(0) - 'A';
        String plain = CipherPuzzle.decode(letter.group(1).trim(), shift);
        String[] words = plain.trim().split("\\s+");
        CipherPuzzle p = (CipherPuzzle) content.puzzle("study_cipher").orElseThrow();
        assertEquals(p.ciphertext(), letter.group(1).trim().replaceAll("\\s+", " "));
        assertEquals(AttemptResult.CORRECT, p.attempt(words[words.length - 1]), "decoded: " + plain);
    }

    @Test
    void studySpiralFromDiaryRule() {
        assertTrue(clue("study_diary").contains("sum of the two before"));
        PatternSequencePuzzle p = (PatternSequencePuzzle) content.puzzle("study_spiral").orElseThrow();
        List<Integer> seq = new ArrayList<>(p.shown().stream().map(Integer::parseInt).toList());
        List<String> answer = new ArrayList<>();
        for (int i = 0; i < p.blanks(); i++) {
            int next = seq.get(seq.size() - 1) + seq.get(seq.size() - 2);
            seq.add(next);
            answer.add(Integer.toString(next));
        }
        assertEquals(AttemptResult.CORRECT, p.attempt(answer));
    }

    @Test
    void labWiringDeducedFromSchematicRules() {
        WiringPuzzle w = (WiringPuzzle) content.puzzle("lab_wiring").orElseThrow();
        String rules = clue("lab_schematic");
        List<String> terms = w.terminals();
        Map<String, String> found = null;
        int solutions = 0;
        for (List<String> perm : permutations(terms)) {
            Map<String, String> m = new HashMap<>();
            for (int i = 0; i < w.wires().size(); i++) m.put(w.wires().get(i), perm.get(i));
            boolean a = rules.contains("RED runs to terminal III") && m.get("RED").equals("III");
            boolean b = rules.contains("BLUE sits directly above RED")
                    && terms.indexOf(m.get("BLUE")) == terms.indexOf(m.get("RED")) - 1;
            boolean c = rules.contains("GREEN is never on terminal I.") && !m.get("GREEN").equals("I");
            if (a && b && c) {
                solutions++;
                found = m;
            }
        }
        assertEquals(1, solutions, "the schematic rules admit exactly one wiring");
        found.forEach(w::connect);
        assertEquals(AttemptResult.CORRECT, w.verify());
    }

    @Test
    void labVaultFromInvisibleInkAndPeriodicTable() {
        Matcher order = Pattern.compile("([A-Z]+) · ([A-Z]+) · ([A-Z]+)").matcher(clue("lab_uv"));
        assertTrue(order.find());
        Map<String, String> numbers = new HashMap<>();
        Matcher el = Pattern.compile("([A-Z][a-z]+) (\\d\\d)").matcher(clue("lab_poster"));
        while (el.find()) numbers.put(el.group(1).toUpperCase(), el.group(2));
        String code = numbers.get(order.group(1)) + numbers.get(order.group(2)) + numbers.get(order.group(3));
        NumberLockPuzzle vault = (NumberLockPuzzle) content.puzzle("lab_vault").orElseThrow();
        assertEquals(AttemptResult.CORRECT, vault.attempt(code), "derived " + code);
    }

    @Test
    void tombRiddleAnswerIsInTheSatchel() {
        assertTrue(clue("tomb_hands").contains("your own hands"));
        RiddlePuzzle r = (RiddlePuzzle) content.puzzle("tomb_riddle").orElseThrow();
        String carried = ItemCatalog.get("lighthouse_map").name();
        assertEquals(AttemptResult.CORRECT, r.attempt(carried.substring(carried.lastIndexOf(' ') + 1)));
    }

    @Test
    void tombGlyphsFromMuralReadInReverse() {
        assertTrue(clue("tomb_lintel").contains("in reverse"));
        List<String> forward = new ArrayList<>();
        Matcher m = Pattern.compile("([A-Z]{4,})").matcher(clue("tomb_mural").split("\n\n")[1]);
        while (m.find()) forward.add(m.group(1));
        assertEquals(4, forward.size());
        PatternSequencePuzzle p = (PatternSequencePuzzle) content.puzzle("tomb_glyphs").orElseThrow();
        int idx = forward.indexOf(p.shown().get(0));
        List<String> walk = new ArrayList<>();
        for (int i = 0; i < p.shown().size() + p.blanks(); i++) {
            walk.add(forward.get(Math.floorMod(idx - i, 4)));
        }
        assertEquals(p.shown(), walk.subList(0, p.shown().size()), "shown glyphs follow the reversed mural");
        assertEquals(AttemptResult.CORRECT, p.attempt(walk.subList(p.shown().size(), walk.size())));
    }

    @Test
    void tombSealFromPapyrusPlaqueAndJars() {
        List<String> order = new ArrayList<>();
        Matcher m = Pattern.compile("([A-Z]{4,})").matcher(clue("tomb_papyrus").split("birth: ")[1]);
        while (m.find()) order.add(m.group(1));
        Map<String, String> animal = new LinkedHashMap<>();
        for (String line : clue("tomb_plaque").split("\n")) {
            Matcher a = Pattern.compile("^(\\w+) wears the face of a (\\w+)|^(\\w+), the (\\w+)").matcher(line);
            assertTrue(a.find(), line);
            String name = a.group(1) != null ? a.group(1) : a.group(3);
            String beast = a.group(2) != null ? a.group(2) : a.group(4);
            animal.put(name.toUpperCase(), beast.replace("man", "human").replace("baboon.", "baboon").replace(".", ""));
        }
        Map<String, Integer> words = Map.of("Two", 2, "Four", 4, "Seven", 7, "Nine", 9);
        StringBuilder code = new StringBuilder();
        for (String son : order) {
            String jarText = clue("tomb_jar_" + animal.get(son));
            Matcher n = Pattern.compile("(Two|Four|Seven|Nine) notches").matcher(jarText);
            assertTrue(n.find(), jarText);
            code.append(words.get(n.group(1)));
        }
        NumberLockPuzzle seal = (NumberLockPuzzle) content.puzzle("tomb_seal").orElseThrow();
        assertEquals(AttemptResult.CORRECT, seal.attempt(code.toString()), "derived " + code);
    }

    @Test
    void redHerringGraffitiLeadsToAWrongCode() {
        GameContent hard = GameContent.create(Difficulty.HARD, 11);
        assertTrue(hard.clue("tomb_graffiti").orElseThrow().redHerring());
        NumberLockPuzzle seal = (NumberLockPuzzle) hard.puzzle("tomb_seal").orElseThrow();
        assertEquals(AttemptResult.INCORRECT, seal.attempt("9427"), "left-to-right jars is the trap");
        NumberLockPuzzle safe = (NumberLockPuzzle) hard.puzzle("study_safe").orElseThrow();
        assertEquals(AttemptResult.INCORRECT, safe.attempt("1931"));
    }

    private static List<List<String>> permutations(List<String> items) {
        if (items.isEmpty()) return List.of(List.of());
        List<List<String>> out = new ArrayList<>();
        for (String first : items) {
            List<String> rest = new ArrayList<>(items);
            rest.remove(first);
            for (List<String> p : permutations(rest)) {
                List<String> l = new ArrayList<>();
                l.add(first);
                l.addAll(p);
                out.add(l);
            }
        }
        return out;
    }
}
