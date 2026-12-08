package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Trap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TrapsTest {

    private GameSession game;

    @BeforeEach
    void setUp() {
        FixedFloorSource source = new FixedFloorSource()
                .add("Guardian Floor",
                        "#######",
                        "#@...>#",
                        "#######")
                .add("Middle",
                        "#######",
                        "#<...>#",
                        "#######")
                .add("Bottom",
                        "#####",
                        "#<..#",
                        "#####");
        game = new GameSession(1L, source, "Tester");
    }

    //Lauren
    //A trapdoor on a guardian floor must not drop the player past a living guardian.
    @Test
    void trapdoorIsJammedWhileGuardianLives() {
        game.addMonster(new Monster(MonsterType.SPAGHETTI_HYDRA, new Position(4, 1), true));
        int hpBefore = game.player().hp();

        Traps.trigger(game, new Trap(Trap.Type.TRAPDOOR, true));

        assertEquals(0, game.depth());
        assertEquals(hpBefore - 3, game.player().hp());
        assertTrue(game.messages().lastText().contains("jammed"));
    }

    //Lauren
    //Once the guardian is defeated, the trapdoor drops the player to the next floor again.
    @Test
    void trapdoorDropsPlayerAfterGuardianIsDefeated() {
        Monster hydra = new Monster(MonsterType.SPAGHETTI_HYDRA, new Position(4, 1), true);
        game.addMonster(hydra);
        hydra.takeDamage(hydra.hp());

        Traps.trigger(game, new Trap(Trap.Type.TRAPDOOR, true));

        assertEquals(1, game.depth());
    }

    //Lauren
    //A trapdoor on a floor with no guardian still drops the player to the next floor.
    @Test
    void trapdoorDropsPlayerOnFloorWithoutGuardian() {
        Traps.trigger(game, new Trap(Trap.Type.TRAPDOOR, true));

        assertEquals(1, game.depth());
    }
}
