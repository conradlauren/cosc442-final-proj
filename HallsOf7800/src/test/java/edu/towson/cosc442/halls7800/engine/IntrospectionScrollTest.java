package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.*;

import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Item;
import edu.towson.cosc442.halls7800.item.Scroll;
import edu.towson.cosc442.halls7800.item.Weapon;
import org.junit.jupiter.api.Test;

public class IntrospectionScrollTest {

    //Zaynab
    //The scroll should identify the real mace in the pack, not a copy of it
    @Test
    void readIntrospection_IdentifiesMace() {

        GameSession game = new GameSession(1L, new FixedFloorSource().add("Room", "#####", "#@..#", "#####"), "Tester");
        game.player().addItemToPack(new Weapon(Weapon.Kind.MACE, 2, false));
        int scroll = game.player().addItemToPack(new Scroll(Scroll.Kind.INTROSPECTION, 1));

        game.submit(new UseItemCommand(scroll));

        Weapon mace = null;
        for (Item item : game.player().inventory().items()) {
            if (item instanceof Weapon) {
                mace = (Weapon) item;
            }
        }
        assertTrue(mace.isKnown());
    }
}
