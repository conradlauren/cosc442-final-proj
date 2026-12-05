package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.world.Direction;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import org.junit.jupiter.api.Test;

class CloseDoorCommandTest {

    //Zaynab
    //The only open spot next to the player is the doorway, so Doc gets placed in it.
    private GameSession sessionWithDocInDoorway() {
        FixedFloorSource source = new FixedFloorSource()
                .add("Hub",
                        "#####",
                        "#@'.#",
                        "#####");
        GameSession game = new GameSession(1L, source, "Tester");
        assertTrue(game.recruitCompanion());
        assertEquals(new Position(2, 1), game.companion().position());
        return game;
    }

    //Zaynab
    //Closing a door on Doc should be refused, the same way it is for a monster in the doorway.
    @Test
    void cannotCloseDoorOnCompanionInDoorway() {
        GameSession game = sessionWithDocInDoorway();

        CommandResult result = game.submit(new CloseDoorCommand(Direction.EAST));

        assertFalse(result.performed());
        assertEquals(Terrain.DOOR_OPEN, game.floor().terrainAt(new Position(2, 1)));
    }

    //Zaynab
    //Closing an empty open door still works (regression check for the fix).
    @Test
    void closesEmptyOpenDoor() {
        FixedFloorSource source = new FixedFloorSource()
                .add("Hub",
                        "#####",
                        "#@'.#",
                        "#####");
        GameSession game = new GameSession(1L, source, "Tester");

        CommandResult result = game.submit(new CloseDoorCommand(Direction.EAST));

        assertTrue(result.performed());
        assertEquals(Terrain.DOOR_CLOSED, game.floor().terrainAt(new Position(2, 1)));
    }
}
