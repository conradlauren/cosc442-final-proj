package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.*;

import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.world.Direction;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

public class CompanionRegressionTest {

    //Zaynab
    //Swapping with Doc should put Doc on the players old tile
    @Test
    void swapWithDoc_DocMovesToOldTile() {

        GameSession game = new GameSession(1L, new FixedFloorSource().add("Hub", "#######", "#@....#", "#######"), "Tester");
        game.recruitCompanion();

        game.submit(new MoveCommand(Direction.EAST));

        assertEquals(new Position(2, 1), game.player().position());
        assertEquals(new Position(1, 1), game.companion().position());
    }

    //Zaynab
    //Doc standing in fire should lose hp like everyone else
    @Test
    void docInFire_TakesDamage() {

        GameSession game = new GameSession(1L, new FixedFloorSource().add("Hub", "#######", "#@\"...#", "#######"), "Tester");
        game.recruitCompanion();
        int startHp = game.companion().hp();
        game.contents().addFire(new Position(2, 1), 4);

        game.submit(new WaitCommand());
        game.submit(new WaitCommand());
        game.submit(new WaitCommand());

        assertTrue(game.companion().hp() < startHp);
    }
}
