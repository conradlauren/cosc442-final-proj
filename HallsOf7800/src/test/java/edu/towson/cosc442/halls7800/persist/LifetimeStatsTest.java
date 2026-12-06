package edu.towson.cosc442.halls7800.persist;

import static org.junit.jupiter.api.Assertions.*;

import edu.towson.cosc442.halls7800.engine.Difficulty;
import edu.towson.cosc442.halls7800.engine.GamePhase;
import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.gen.GameFactory;
import org.junit.jupiter.api.Test;

//Zaynab
//Task 5: tests for the stats that carry over between runs
public class LifetimeStatsTest {

    private GameSession finishedRun(long seed, Difficulty difficulty, GamePhase outcome) {

        GameSession game = GameFactory.newGame(seed, "a", difficulty);
        game.endGame(outcome, "Run over.");
        return game;
    }

    //Zaynab
    //No runs yet means 0 instead of dividing by zero
    @Test
    void noRuns_ZeroAndNoCause() {

        LifetimeStats stats = new LifetimeStats();

        assertEquals(0, stats.winPercent());
        assertEquals(0, stats.averageTurns());
        assertNull(stats.mostCommonCause());
    }

    //Zaynab
    //Wins and deaths get counted separately and the win percent uses both
    @Test
    void record_WinsAndDeaths() {

        LifetimeStats stats = new LifetimeStats();

        stats.record(finishedRun(1L, Difficulty.FRESHMAN, GamePhase.VICTORY), 900);
        stats.record(finishedRun(2L, Difficulty.GRADUATE, GamePhase.DEAD), 100);
        stats.record(finishedRun(3L, Difficulty.GRADUATE, GamePhase.DEAD), 50);

        assertEquals(3, stats.runs());
        assertEquals(1, stats.wins());
        assertEquals(2, stats.deaths());
        assertEquals(33, stats.winPercent());
        assertEquals(900, stats.bestScore());
        assertEquals(2, (int) stats.runsByDifficulty().get(Difficulty.GRADUATE));
    }

    //Zaynab
    //A death without a recorded cause still shows up as a cause
    @Test
    void record_DeathWithNoCause() {

        LifetimeStats stats = new LifetimeStats();

        stats.record(finishedRun(1L, Difficulty.FRESHMAN, GamePhase.DEAD), 0);

        assertEquals("unknown causes", stats.mostCommonCause());
    }

    //Zaynab
    //Writing stats out and reading them back gives the same stats
    @Test
    void toTextThenParse_SameStats() {

        LifetimeStats stats = new LifetimeStats();
        stats.record(finishedRun(1L, Difficulty.FRESHMAN, GamePhase.VICTORY), 400);
        stats.record(finishedRun(2L, Difficulty.UNDERGRADUATE, GamePhase.DEAD), 10);

        LifetimeStats loaded = LifetimeStats.parse(stats.toText());

        assertEquals(stats.toText(), loaded.toText());
        assertEquals(stats.winPercent(), loaded.winPercent());
    }

    //Zaynab
    //Junk lines in the file get skipped instead of crashing or wiping the stats
    @Test
    void parse_SkipsJunkLines() {

        String text = "runs=4\nwins=abc\n=5\nnot a stat line\ndifficulty:IMPOSSIBLE=3\ncause:a trap=2\n";

        LifetimeStats loaded = LifetimeStats.parse(text);

        assertEquals(4, loaded.runs());
        assertEquals(0, loaded.wins());
        assertEquals(2, (int) loaded.causesOfDeath().get("a trap"));
        assertTrue(loaded.runsByDifficulty().isEmpty());
    }
}
