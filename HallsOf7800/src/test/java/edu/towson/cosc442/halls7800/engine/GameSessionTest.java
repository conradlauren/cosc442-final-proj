package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.entity.PlayerView;
import edu.towson.cosc442.halls7800.world.Direction;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import edu.towson.cosc442.halls7800.world.FloorView;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GameSessionTest {

    private GameSession game;

    @BeforeEach
    void setUp() {
        FixedFloorSource source = new FixedFloorSource()
                .add("Hub",
                        "#######",
                        "#@.+.>#",
                        "#######")
                .add("Below",
                        "#####",
                        "#<..#",
                        "#####");
        game = new GameSession(1L, source, "Tester");
    }

    @Test
    void movingIntoOpenFloorTakesATurn() {
        CommandResult result = game.submit(new MoveCommand(Direction.EAST));

        assertTrue(result.performed());
        assertEquals(new Position(2, 1), game.player().position());
        assertEquals(1, game.turn());
    }

    @Test
    void walkingIntoAClosedDoorOpensIt() {
        game.submit(new MoveCommand(Direction.EAST));
        game.submit(new MoveCommand(Direction.EAST));

        assertEquals(Terrain.DOOR_OPEN, game.floor().terrainAt(new Position(3, 1)));
        assertEquals(new Position(2, 1), game.player().position());
    }

    //Lauren
    //Verifies that previously returned floor and stats views cannot change with the live session.
    @Test
    void exposedFloorAndStatsAreDetachedSnapshots() {
        FloorView floorSnapshot = game.currentFloor();
        RunStats statsSnapshot = game.stats();

        statsSnapshot.recordTrap();
        game.submit(new MoveCommand(Direction.EAST));
        game.submit(new MoveCommand(Direction.EAST));

        assertEquals(Terrain.DOOR_CLOSED, floorSnapshot.terrainAt(new Position(3, 1)));
        assertEquals(Terrain.DOOR_OPEN, game.currentFloor().terrainAt(new Position(3, 1)));
        assertEquals(0, game.stats().trapsTriggered());
    }

    //Lauren
    //Verifies equipment copies returned by the player snapshot cannot mutate session-owned gear.
    @Test
    void exposedPlayerEquipmentIsDetachedSnapshot() {
        PlayerView playerSnapshot = game.playerView();
        int originalUpgrade = game.playerView().weapon().upgrade();

        playerSnapshot.weapon().addUpgrade(5);

        assertEquals(originalUpgrade, game.playerView().weapon().upgrade());
    }

    //Lauren
    //Verifies mutating a returned companion snapshot cannot mutate Doc in the active session.
    @Test
    void exposedCompanionIsDetachedSnapshot() {
        game.recruitCompanion();
        int originalHp = game.companion().hp();

        game.companion().takeDamage(1);

        assertEquals(originalHp, game.companion().hp());
    }

    //Lauren
    //A command consumed by stun must still appear in the run recording.
    @Test
    void stunnedTurnsAreIncludedInRunRecording() {
        game.player().applyEffect(EffectType.STUNNED, 2, 0);

        game.submit(new WaitCommand());

        assertEquals(List.of("W"), game.recording());
    }
}
