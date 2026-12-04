package edu.towson.cosc442.halls7800.gen;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class RoomDecoratorTest {

    //Lauren
    //Odd coordinates remain odd even when relative coordinates are negative.
    @Test
    void negativeOddCoordinatesAreDetectedAsOdd() {
        assertTrue(RoomDecorator.isOdd(-3));
        assertTrue(RoomDecorator.isOdd(-1));
        assertFalse(RoomDecorator.isOdd(-2));
        assertFalse(RoomDecorator.isOdd(-4));
    }
}
