package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.*;

import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.world.Direction;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class CloseDoorCommandTest {

    private GameSession game;
    private Position door;

    @BeforeEach
    public void setUp() {

        FixedFloorSource source = new FixedFloorSource().add("Hub", "#####", "#@'.#", "#####");
        game = new GameSession(1L, source, "Tester");
        door = new Position(2, 1);
    }

    //Zaynab
    //Doc gets placed in the doorway since its the only open spot, so the door shouldnt close on him
    @Test
    void closeDoor_DocInDoorway() {

        game.recruitCompanion();

        CommandResult result = game.submit(new CloseDoorCommand(Direction.EAST));

        assertEquals(door, game.companion().position());
        assertFalse(result.performed());
        assertEquals(Terrain.DOOR_OPEN, game.floor().terrainAt(door));
    }

    //Zaynab
    //Makes sure closing an empty door still works after the fix
    @Test
    void closeDoor_EmptyDoorway() {

        CommandResult result = game.submit(new CloseDoorCommand(Direction.EAST));

        assertTrue(result.performed());
        assertEquals(Terrain.DOOR_CLOSED, game.floor().terrainAt(door));
    }
}
