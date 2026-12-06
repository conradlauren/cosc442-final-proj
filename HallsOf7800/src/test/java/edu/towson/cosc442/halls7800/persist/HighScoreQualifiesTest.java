package edu.towson.cosc442.halls7800.persist;

import static org.junit.jupiter.api.Assertions.*;

import edu.towson.cosc442.halls7800.engine.Difficulty;
import edu.towson.cosc442.halls7800.engine.GamePhase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class HighScoreQualifiesTest {

    private HighScoreTable table;

    private HighScoreTable.Entry run(int score, int depth) {
        return new HighScoreTable.Entry(score, "Run", depth, GamePhase.DEAD, Difficulty.UNDERGRADUATE, 500, 1L, "2026-12-06");
    }

    @BeforeEach
    public void setUp() {

        table = new HighScoreTable();
        for (int i = 0; i < 10; i++) {
            table.add(run(100, 1));
        }
    }

    //Zaynab
    //Same score but deeper ranks higher, so qualifies() should say yes like add() does
    @Test
    void qualifies_TiedScoreDeeper() {

        HighScoreTable.Entry deeper = run(100, 5);

        assertTrue(table.qualifies(deeper));
        assertEquals(1, table.add(deeper));
    }

    //Zaynab
    //An exact tie with last place doesnt make the table, so it shouldnt get a rank either
    @Test
    void qualifies_ExactTie() {

        HighScoreTable.Entry same = run(100, 1);

        assertFalse(table.qualifies(same));
        assertEquals(0, table.add(same));
    }
}
