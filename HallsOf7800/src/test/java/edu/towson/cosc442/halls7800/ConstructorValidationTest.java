package edu.towson.cosc442.halls7800;

import static org.junit.jupiter.api.Assertions.assertThrows;

import edu.towson.cosc442.halls7800.combat.AttackProfile;
import edu.towson.cosc442.halls7800.effect.EffectManager;
import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.effect.StatusEffect;
import edu.towson.cosc442.halls7800.engine.FloorSource;
import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.engine.MessageLog;
import edu.towson.cosc442.halls7800.entity.Creature;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.Npc;
import edu.towson.cosc442.halls7800.item.Armor;
import edu.towson.cosc442.halls7800.item.Food;
import edu.towson.cosc442.halls7800.item.Inventory;
import edu.towson.cosc442.halls7800.item.Item;
import edu.towson.cosc442.halls7800.item.ItemCategory;
import edu.towson.cosc442.halls7800.item.Identification;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.QuestItem;
import edu.towson.cosc442.halls7800.item.Scroll;
import edu.towson.cosc442.halls7800.item.ThrownWeapon;
import edu.towson.cosc442.halls7800.item.Wand;
import edu.towson.cosc442.halls7800.item.Weapon;
import edu.towson.cosc442.halls7800.quest.Quest;
import edu.towson.cosc442.halls7800.world.Floor;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Room;
import edu.towson.cosc442.halls7800.world.Trap;
import org.junit.jupiter.api.Test;

class ConstructorValidationTest {

    //Lauren
    //Verifies effect, quest, and trap constructor validation is preserved.
    @Test
    void rejectsInvalidEffectQuestAndTrapArguments() {
        assertThrows(NullPointerException.class, () -> new EffectManager(null));
        assertThrows(NullPointerException.class, () -> new StatusEffect(null, 1, 0));
        assertThrows(IllegalArgumentException.class,
                () -> new StatusEffect(EffectType.BURNING, 0, 0));
        assertThrows(NullPointerException.class, () -> new Quest(null));
        assertThrows(NullPointerException.class, () -> new Trap(null, false));
    }

    //Lauren
    //Verifies base and derived creature constructors still reject invalid state.
    @Test
    void rejectsInvalidCreatureArguments() {
        Position position = new Position(1, 1);
        assertThrows(NullPointerException.class, () -> new TestCreature(null, position, 1));
        assertThrows(NullPointerException.class, () -> new TestCreature("test", null, 1));
        assertThrows(IllegalArgumentException.class, () -> new TestCreature("test", position, 0));
        assertThrows(NullPointerException.class, () -> new Monster(null, position, false));
        assertThrows(NullPointerException.class, () -> new Npc(null, position));
        assertThrows(NullPointerException.class, () -> new Npc(null, position, "text"));
    }

    //Lauren
    //Verifies item constructors reject invalid quantities and kind values.
    @Test
    void rejectsInvalidItemArguments() {
        assertThrows(IllegalArgumentException.class, () -> new TestItem(0));
        assertThrows(NullPointerException.class, () -> new Armor(null, 0, false));
        assertThrows(NullPointerException.class, () -> new Food(null, 1));
        assertThrows(IllegalArgumentException.class, () -> new Food(Food.Kind.values()[0], 0));
        assertThrows(NullPointerException.class, () -> new Potion(null, 1));
        assertThrows(IllegalArgumentException.class, () -> new Potion(Potion.Kind.values()[0], 0));
        assertThrows(NullPointerException.class, () -> new QuestItem(null, 1));
        assertThrows(IllegalArgumentException.class,
                () -> new QuestItem(QuestItem.Kind.values()[0], 0));
        assertThrows(NullPointerException.class, () -> new Scroll(null, 1));
        assertThrows(IllegalArgumentException.class, () -> new Scroll(Scroll.Kind.values()[0], 0));
        assertThrows(NullPointerException.class, () -> new ThrownWeapon(null, 1));
        assertThrows(IllegalArgumentException.class,
                () -> new ThrownWeapon(ThrownWeapon.Kind.values()[0], 0));
        assertThrows(NullPointerException.class, () -> new Wand(null, 1));
        assertThrows(IllegalArgumentException.class, () -> new Wand(Wand.Kind.values()[0], 0));
        assertThrows(NullPointerException.class, () -> new Weapon(null, 0, false));
    }

    //Lauren
    //Verifies bounded storage, floor, room, and session constructors reject invalid inputs.
    @Test
    void rejectsInvalidBoundsAndSessionSetup() {
        assertThrows(IllegalArgumentException.class, () -> new Inventory(0));
        assertThrows(IllegalArgumentException.class, () -> new Inventory(27));
        assertThrows(IllegalArgumentException.class, () -> new MessageLog(0));
        assertThrows(IllegalArgumentException.class, () -> new Floor(2, 3, 0, "test"));
        assertThrows(IllegalArgumentException.class, () -> new Floor(3, 3, -1, "test"));
        assertThrows(NullPointerException.class, () -> new Floor(3, 3, 0, null));
        assertThrows(IllegalArgumentException.class, () -> new Room(0, 0, 0, 0, 1));
        assertThrows(IllegalArgumentException.class, () -> new Room(0, 0, 0, 1, 0));
        assertThrows(NullPointerException.class, () -> new GameSession(1L, null, "Ada"));
        assertThrows(NullPointerException.class,
                () -> new GameSession(1L, emptyFloorSource(), "Ada", null));
    }

    //Lauren
    //Provides a minimal floor source for constructor validation tests.
    private static FloorSource emptyFloorSource() {
        return new FloorSource() {
            @Override
            public Floor createFloor(int depth) {
                return new Floor(3, 3, depth, "test");
            }

            @Override
            public int deepestDepth() {
                return 0;
            }
        };
    }

    //Lauren
    //Exposes Creature's protected constructor to test its validation contract.
    private static final class TestCreature extends Creature {
        private TestCreature(String name, Position position, int maxHp) {
            super(name, position, maxHp);
        }

        @Override
        public AttackProfile meleeAttack() {
            return AttackProfile.basic(0, 1, 1, 0, "test");
        }

        //Lauren
        //Supplies the minimal action required by the abstract Actor base class.
        @Override
        protected int act(GameSession session) {
            return 1;
        }
    }

    //Lauren
    //Exposes Item's protected constructor to test stack-quantity validation.
    private static final class TestItem extends Item {
        private TestItem(int quantity) {
            super(quantity);
        }

        @Override
        public ItemCategory category() {
            return ItemCategory.FOOD;
        }

        @Override
        public String name(Identification id) {
            return "test item";
        }

        @Override
        public int value() {
            return 0;
        }

        @Override
        protected Item copyWithQuantity(int newQuantity) {
            return new TestItem(newQuantity);
        }
    }
}
