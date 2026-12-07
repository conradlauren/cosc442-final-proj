package edu.towson.cosc442.halls7800.quest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.item.Inventory;
import edu.towson.cosc442.halls7800.item.InventoryView;
import edu.towson.cosc442.halls7800.item.QuestItem;
import org.junit.jupiter.api.Test;

class QuestLogTest {

    //Lauren
    //A stack of three requirements pages must count as three quest items.
    @Test
    void countsEveryPageInAStack() {
        Inventory pack = new Inventory();
        assertTrue(pack.add(new QuestItem(QuestItem.Kind.REQUIREMENTS_PAGE, 3)));

        //Lauren
        //Counts quest items through the read-only inventory view used by Player.
        assertEquals(3, QuestLog.countQuestItems(new InventoryView(pack), QuestItem.Kind.REQUIREMENTS_PAGE));
    }
}
