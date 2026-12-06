package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.*;

import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import org.junit.jupiter.api.Test;

public class EasterEggTest {

    private boolean sawEasterEgg(GameSession game) {

        for (MessageLog.Entry entry : game.messages().all()) {
            if (entry.text().contains("7800 York Road")) {
                return true;
            }
        }
        return false;
    }

    //Zaynab
    //Naming your adventurer 7800 shows the hidden welcome
    @Test
    void name7800_ShowsWelcome() {

        GameSession game = new GameSession(1L, new FixedFloorSource().add("Hub", "#####", "#@..#", "#####"), "7800");

        assertTrue(sawEasterEgg(game));
    }

    //Zaynab
    //Any other name gets the normal start, and the egg doesnt change anything about the player
    @Test
    void otherName_NormalStart() {

        GameSession egg = new GameSession(1L, new FixedFloorSource().add("Hub", "#####", "#@..#", "#####"), "7800");
        GameSession normal = new GameSession(1L, new FixedFloorSource().add("Hub", "#####", "#@..#", "#####"), "Tester");

        assertFalse(sawEasterEgg(normal));
        assertEquals(normal.player().hp(), egg.player().hp());
        assertEquals(normal.playerView().gold(), egg.playerView().gold());
        assertEquals(normal.player().inventory().size(), egg.player().inventory().size());
    }
}
