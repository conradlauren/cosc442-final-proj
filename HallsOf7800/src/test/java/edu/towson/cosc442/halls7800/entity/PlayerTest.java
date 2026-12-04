package edu.towson.cosc442.halls7800.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.item.Armor;
import edu.towson.cosc442.halls7800.item.Weapon;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class PlayerTest {

    //Lauren
    //Mutating supplied items, inventory snapshots, or equipment snapshots cannot alter Player state.
    @Test
    void externalItemAndEquipmentSnapshotsCannotMutatePlayerState() {
        Player player = new Player("Ada", new Position(1, 1));
        Weapon weapon = new Weapon(Weapon.Kind.SHORT_SWORD, 0, false);
        Armor armor = new Armor(Armor.Kind.LEATHER, 0, false);

        int weaponSlot = player.addItemToPack(weapon);
        int armorSlot = player.addItemToPack(armor);
        weapon.addUpgrade(3);
        armor.addUpgrade(3);
        ((Weapon) player.inventory().get(weaponSlot)).addUpgrade(2);
        ((Armor) player.inventory().get(armorSlot)).addUpgrade(2);
        player.equipWeaponAt(weaponSlot);
        player.equipArmorAt(armorSlot);
        player.weapon().addUpgrade(4);
        player.wornArmor().addUpgrade(4);

        assertEquals(0, player.weapon().upgrade());
        assertEquals(0, player.wornArmor().upgrade());
        assertEquals(2, player.inventory().size());
        assertThrows(UnsupportedOperationException.class, () -> player.inventory().items().clear());
    }

    //Lauren
    //Equipment methods reject slots that do not contain the requested item type.
    @Test
    void equipmentCanOnlyBeSelectedFromOwnedSlotsOfTheCorrectType() {
        Player player = new Player("Ada", new Position(1, 1));
        int slot = player.addItemToPack(new Weapon(Weapon.Kind.SHORT_SWORD, 0, false));

        player.equipWeaponAt(slot);

        assertTrue(player.isWieldingAt(slot));
        assertThrows(IllegalArgumentException.class, () -> player.equipArmorAt(slot));
        assertThrows(IllegalArgumentException.class, () -> player.equipWeaponAt(5));
    }
}
