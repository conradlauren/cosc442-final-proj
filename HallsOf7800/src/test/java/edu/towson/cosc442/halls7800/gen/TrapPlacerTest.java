package edu.towson.cosc442.halls7800.gen;

import static org.junit.jupiter.api.Assertions.assertEquals;

import edu.towson.cosc442.halls7800.world.Trap;
import org.junit.jupiter.api.Test;

class TrapPlacerTest {

    //Lauren
    //Guardian floors must not have trapdoors that allow players to bypass the guardian.
    @Test
    void trapdoorsAreExcludedFromGuardianFloors() {
        assertEquals(0, TrapPlacer.tableFor(3).weightOf(Trap.Type.TRAPDOOR));
        assertEquals(0, TrapPlacer.tableFor(6).weightOf(Trap.Type.TRAPDOOR));
    }
}
