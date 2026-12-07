package edu.towson.cosc442.halls7800.gen;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

import org.junit.jupiter.api.Test;

class FixedLayoutsTest {

    //Lauren
    //Mutating the returned Atrium or other layout must not alter shared templates for later floors.
    @Test
    void returnedLayoutsCannotChangeTheSharedTemplates() {
        String[] atrium = FixedLayouts.atrium();
        String[] sanctum = FixedLayouts.sanctum();
        String[] orientation = FixedLayouts.orientation();
        String[] originalAtrium = atrium.clone();
        String[] originalSanctum = sanctum.clone();
        String[] originalOrientation = orientation.clone();

        atrium[0] = "changed";
        sanctum[0] = "changed";
        orientation[0] = "changed";

        assertArrayEquals(originalAtrium, FixedLayouts.atrium());
        assertArrayEquals(originalSanctum, FixedLayouts.sanctum());
        assertArrayEquals(originalOrientation, FixedLayouts.orientation());
    }
}
