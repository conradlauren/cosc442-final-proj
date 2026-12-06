package edu.towson.cosc442.halls7800.persist;

import static org.junit.jupiter.api.Assertions.*;

import edu.towson.cosc442.halls7800.engine.Difficulty;
import edu.towson.cosc442.halls7800.engine.GamePhase;
import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.engine.MoveCommand;
import edu.towson.cosc442.halls7800.engine.WaitCommand;
import edu.towson.cosc442.halls7800.gen.GameFactory;
import edu.towson.cosc442.halls7800.progression.Achievement;
import edu.towson.cosc442.halls7800.world.Direction;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

//Zaynab
//Task 5: tests for saving and loading files, using a temp folder so it never touches a real save
public class SaveStoreTest {

    private Path folder;
    private SaveStore store;

    @BeforeEach
    public void setUp() throws IOException {

        folder = Files.createTempDirectory("halls7800-test");
        store = new SaveStore(folder.resolve("saves"));
    }

    //Zaynab
    //A brand new folder has no save and gives empty defaults instead of crashing
    @Test
    void emptyFolder_NoSaveAndDefaults() {

        assertFalse(store.hasSavedRun());
        assertTrue(store.loadRun().isEmpty());
        assertTrue(store.loadLastRun().isEmpty());
        assertTrue(store.loadScores().entries().isEmpty());
        assertEquals(0, store.loadLifetimeStats().runs());
        assertTrue(store.loadAchievements().isEmpty());
    }

    //Zaynab
    //Save a real game, load it, and replay it. This is the whole Continue feature end to end.
    @Test
    void saveThenContinue_SameGame() {

        GameSession game = GameFactory.newGame(77L, "Zaynab", Difficulty.UNDERGRADUATE);
        game.submit(new MoveCommand(Direction.EAST));
        game.submit(new WaitCommand());
        game.submit(new MoveCommand(Direction.SOUTH));

        store.saveRun(RunRecord.of(game));
        GameSession restored = ReplayRunner.replay(store.loadRun().get());

        assertTrue(store.hasSavedRun());
        assertEquals(game.turn(), restored.turn());
        assertEquals(game.render(), restored.render());
    }

    //Zaynab
    //Deleting the run means Continue isnt offered anymore
    @Test
    void deleteRun_NoMoreSave() {

        store.saveRun(new RunRecord(1L, Difficulty.FRESHMAN, "a", List.of("W")));

        store.deleteRun();

        assertFalse(store.hasSavedRun());
        assertTrue(store.loadRun().isEmpty());
    }

    //Zaynab
    //Last run is kept separate from the current run
    @Test
    void saveLastRun_LoadsBack() {

        RunRecord last = new RunRecord(5L, Difficulty.GRADUATE, "b", List.of("W", "W"));

        store.saveLastRun(last);

        assertEquals(last, store.loadLastRun().get());
        assertFalse(store.hasSavedRun());
    }

    //Zaynab
    //High scores survive a save and load in the same order
    @Test
    void saveScores_LoadsBackInOrder() {

        HighScoreTable table = new HighScoreTable();
        table.add(new HighScoreTable.Entry(300, "A", 3, GamePhase.DEAD, Difficulty.FRESHMAN, 100, 1L, "2026-12-06"));
        table.add(new HighScoreTable.Entry(900, "B", 7, GamePhase.VICTORY, Difficulty.GRADUATE, 900, 2L, "2026-12-06"));

        store.saveScores(table);

        assertEquals(table.entries(), store.loadScores().entries());
    }

    //Zaynab
    //Lifetime stats survive a save and load
    @Test
    void saveLifetimeStats_LoadsBack() {

        GameSession game = GameFactory.newGame(3L, "a");
        game.endGame(GamePhase.DEAD, "You died.");
        LifetimeStats stats = new LifetimeStats();
        stats.record(game, 250);

        store.saveLifetimeStats(stats);
        LifetimeStats loaded = store.loadLifetimeStats();

        assertEquals(stats.toText(), loaded.toText());
    }

    //Zaynab
    //Recording achievements only returns the new ones, and old ones stay saved
    @Test
    void recordAchievements_OnlyNewOnesReturned() {

        Set<Achievement> first = store.recordAchievements(EnumSet.of(Achievement.HELLO_WORLD));
        Set<Achievement> second = store.recordAchievements(EnumSet.of(Achievement.HELLO_WORLD, Achievement.UNTANGLED));

        assertEquals(EnumSet.of(Achievement.HELLO_WORLD), first);
        assertEquals(EnumSet.of(Achievement.UNTANGLED), second);
        assertEquals(EnumSet.of(Achievement.HELLO_WORLD, Achievement.UNTANGLED), store.loadAchievements());
    }

    //Zaynab
    //An achievement name from some other version of the game gets skipped instead of crashing
    @Test
    void loadAchievements_SkipsUnknownNames() throws IOException {

        Files.createDirectories(store.directory());
        Files.writeString(store.directory().resolve(SaveStore.ACHIEVEMENTS), "HELLO_WORLD\nNOT_A_REAL_ONE\n\n");

        assertEquals(EnumSet.of(Achievement.HELLO_WORLD), store.loadAchievements());
    }

    //Zaynab
    //Saving doesnt leave the temp file behind
    @Test
    void save_NoTempFileLeftBehind() {

        store.saveRun(new RunRecord(1L, Difficulty.FRESHMAN, "a", List.of()));

        assertFalse(Files.exists(store.directory().resolve(SaveStore.CURRENT_RUN + ".tmp")));
    }
}
