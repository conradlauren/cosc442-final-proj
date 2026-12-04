package edu.towson.cosc442.halls7800.quest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.entity.Player;
import edu.towson.cosc442.halls7800.item.Identification;
import edu.towson.cosc442.halls7800.item.Item;
import edu.towson.cosc442.halls7800.item.ItemGenerator;
import edu.towson.cosc442.halls7800.item.QuestItem;
import edu.towson.cosc442.halls7800.util.SplitMixRng;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class ShopTest {

    //Lauren
    //A failed purchase with a full pack must preserve both gold and shop stock.
    @Test
    void buyingWithAFullInventoryDoesNotChargeOrRemoveStock() {
        Player player = new Player("Tester", new Position(1, 1));
        for (int i = 0; i < player.inventory().capacity(); i++) {
            //Lauren
            //Uses Player's controlled inventory API to fill the pack for the purchase regression test.
            assertTrue(player.addItem(new QuestItem(QuestItem.Kind.DIPLOMA, 1)));
        }
        player.addGold(1_000);

        Shop shop = new Shop(new ItemGenerator(), new SplitMixRng(1));
        Identification identification = new Identification(new SplitMixRng(2));
        Item stockedItem = shop.stock().get(0);
        int goldBeforePurchase = player.gold();
        int stockBeforePurchase = shop.stock().size();

        String message = shop.buy(0, player, identification);

        assertTrue(message.contains("pack's full"));
        assertEquals(goldBeforePurchase, player.gold());
        assertEquals(stockBeforePurchase, shop.stock().size());
        assertSame(stockedItem, shop.stock().get(0));
    }
}
