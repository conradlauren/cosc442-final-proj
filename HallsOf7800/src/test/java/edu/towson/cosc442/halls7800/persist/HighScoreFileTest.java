package edu.towson.cosc442.halls7800.persist;

import static org.junit.jupiter.api.Assertions.*;

import edu.towson.cosc442.halls7800.engine.Difficulty;
import edu.towson.cosc442.halls7800.engine.GamePhase;
import org.junit.jupiter.api.Test;

//Zaynab
//Task 5: tests for how the high score table is written to and read from scores.txt
public class HighScoreFileTest {

    private HighScoreTable.Entry entry(String name, int score) {
        return new HighScoreTable.Entry(score, name, 2, GamePhase.DEAD, Difficulty.UNDERGRADUATE, 300, 9L, "2026-12-06");
    }

    //Zaynab
    //One entry turned into a line and back is the same entry
    @Test
    void toLineThenFromLine_SameEntry() {

        HighScoreTable.Entry e = entry("Zaynab", 500);

        assertEquals(e, HighScoreTable.Entry.fromLine(e.toLine()));
    }

    //Zaynab
    //A | in the name would split the line wrong, so it gets swapped out
    @Test
    void toLine_NameWithPipe() {

        HighScoreTable.Entry e = entry("a|b", 500);

        assertEquals("a/b", HighScoreTable.Entry.fromLine(e.toLine()).name());
    }

    //Zaynab
    //Broken lines get skipped and the good ones still load
    @Test
    void parse_SkipsBrokenLines() {

        String text = entry("Good", 100).toLine() + "\n" + "only|three|fields\n" + "x|y|z|DEAD|FRESHMAN|1|1|d\n\n";

        HighScoreTable table = HighScoreTable.parse(text);

        assertEquals(1, table.entries().size());
        assertEquals("Good", table.entries().get(0).name());
    }

    //Zaynab
    //The table never keeps more than 10 runs, even when loading a longer file
    @Test
    void parse_KeepsTopTen() {

        StringBuilder text = new StringBuilder();
        for (int i = 1; i <= 15; i++) {
            text.append(entry("Run" + i, i * 10).toLine()).append("\n");
        }

        HighScoreTable table = HighScoreTable.parse(text.toString());

        assertEquals(HighScoreTable.CAPACITY, table.entries().size());
        assertEquals(150, table.entries().get(0).score());
        assertEquals(60, table.entries().get(9).score());
    }

    //Zaynab
    //The list you get back cant be edited from outside
    @Test
    void entries_CantBeChanged() {

        HighScoreTable table = new HighScoreTable();
        table.add(entry("a", 1));

        assertThrows(UnsupportedOperationException.class, () -> table.entries().clear());
    }
}
