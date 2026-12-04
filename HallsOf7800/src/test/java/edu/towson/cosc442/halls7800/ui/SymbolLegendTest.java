package edu.towson.cosc442.halls7800.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class SymbolLegendTest {

    //Lauren
    //Verifies that legend entries advance to whole columns and receive correct fractional positions.
    @Test
    void columnPositionsUseTheColumnIndexWithTheFullWidth() {
        assertEquals(40.0, SymbolLegend.columnX(0, 10, 273.5), 0.0001);
        assertEquals(313.5, SymbolLegend.columnX(10, 10, 273.5), 0.0001);
        assertEquals(587.0, SymbolLegend.columnX(20, 10, 273.5), 0.0001);
    }
}
