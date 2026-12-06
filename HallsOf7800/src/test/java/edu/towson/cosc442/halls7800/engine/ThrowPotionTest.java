package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.*;

import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Item;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.ThrownWeapon;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

//Zaynab
//Tests for Task 7 (Option A: Throwable Potions). Each test lines up with an acceptance criterion in FEATURES.md.
public class ThrowPotionTest {

    private GameSession game;
    private Monster monster;
    private final Position spot = new Position(4, 1);

    private void setUp(String row, MonsterType type) {

        game = new GameSession(1L, new FixedFloorSource().add("Room", "#########", row, "#########"), "Tester");
        monster = new Monster(type, spot, true);
        game.addMonster(monster);
    }

    private int giveCount(Potion.Kind kind, int count) {
        return game.player().addItemToPack(new Potion(kind, count));
    }

    private int potionCount(Potion.Kind kind) {

        int total = 0;
        for (Item item : game.player().inventory().items()) {
            if (item instanceof Potion && ((Potion) item).kind() == kind) {
                total += item.quantity();
            }
        }
        return total;
    }

    //Zaynab
    //Criteria 1 and 3: throwing poison takes a turn, uses exactly one potion, and poisons the monster
    @Test
    void throwPoison_PoisonsMonster() {

        setUp("#@......#", MonsterType.GIANT_RAT);
        int slot = giveCount(Potion.Kind.POISON, 2);

        CommandResult result = game.submit(new ThrowCommand(slot));

        assertTrue(result.performed());
        assertEquals(1, potionCount(Potion.Kind.POISON));
        assertTrue(monster.effects().has(EffectType.POISONED));
    }

    //Zaynab
    //Criterion 3: confusion and blindness go on the monster too
    @Test
    void throwConfusionAndBlindness_AffectMonster() {

        setUp("#@......#", MonsterType.GIANT_RAT);

        game.submit(new ThrowCommand(giveCount(Potion.Kind.CONFUSION, 1)));
        game.submit(new ThrowCommand(giveCount(Potion.Kind.BLINDNESS, 1)));

        assertTrue(monster.effects().has(EffectType.CONFUSED));
        assertTrue(monster.effects().has(EffectType.BLINDED));
    }

    //Zaynab
    //Criteria 3, 6 and 7: a beneficial potion is wasted, isnt identified, but still wakes the monster up
    @Test
    void throwRegeneration_Wasted() {

        setUp("#@......#", MonsterType.GIANT_RAT);
        int slot = giveCount(Potion.Kind.REGENERATION, 1);

        CommandResult result = game.submit(new ThrowCommand(slot));

        assertTrue(result.message().contains("wasted"));
        assertFalse(game.identification().isKnown(Potion.Kind.REGENERATION));
        assertNotEquals(Monster.State.SLEEPING, monster.state());
    }

    //Zaynab
    //Criterion 6: a harmful potion that works on the monster gets identified
    @Test
    void throwPoison_IdentifiesPotion() {

        setUp("#@......#", MonsterType.GIANT_RAT);
        int slot = giveCount(Potion.Kind.POISON, 1);

        game.submit(new ThrowCommand(slot));

        assertTrue(game.identification().isKnown(Potion.Kind.POISON));
    }

    //Zaynab
    //Criteria 4 and 6: a poison immune monster isnt poisoned, so the potion doesnt get identified
    @Test
    void throwPoison_ImmuneMonster() {

        setUp("#@......#", MonsterType.TRAINING_DUMMY);
        int slot = giveCount(Potion.Kind.POISON, 1);

        game.submit(new ThrowCommand(slot));

        assertFalse(monster.effects().has(EffectType.POISONED));
        assertFalse(game.identification().isKnown(Potion.Kind.POISON));
    }

    //Zaynab
    //Criterion 4: a wet monster cant be set on fire
    @Test
    void throwLiquidFire_WetMonster() {

        setUp("#@......#", MonsterType.GIANT_RAT);
        monster.applyEffect(EffectType.WET, 10, 0);
        int slot = giveCount(Potion.Kind.LIQUID_FIRE, 1);

        game.submit(new ThrowCommand(slot));

        assertFalse(monster.effects().has(EffectType.BURNING));
    }

    //Zaynab
    //Criteria 3 and 5: liquid fire burns the monster and lights the tall grass it shatters on
    @Test
    void throwLiquidFire_IgnitesGrass() {

        setUp("#@..\"...#", MonsterType.GIANT_RAT);
        int slot = giveCount(Potion.Kind.LIQUID_FIRE, 1);

        game.submit(new ThrowCommand(slot));

        assertTrue(monster.effects().has(EffectType.BURNING));
        assertTrue(game.contents().fireAt(spot) > 0);
    }

    //Zaynab
    //Criterion 2: the potion shatters, so nothing is left on the floor
    @Test
    void throwPotion_NotLeftOnFloor() {

        setUp("#@......#", MonsterType.GIANT_RAT);
        int slot = giveCount(Potion.Kind.POISON, 1);

        game.submit(new ThrowCommand(slot));

        assertTrue(game.contents().itemsAt(spot).isEmpty());
    }

    //Zaynab
    //Criterion 1: refused when nothing is in range, and the potion stays in the pack
    @Test
    void throwPotion_NothingInRange() {

        game = new GameSession(1L, new FixedFloorSource().add("Room", "#####", "#@..#", "#####"), "Tester");
        int slot = game.player().addItemToPack(new Potion(Potion.Kind.POISON, 1));

        CommandResult result = game.submit(new ThrowCommand(slot));

        assertFalse(result.performed());
        assertEquals(1, potionCount(Potion.Kind.POISON));
    }

    //Zaynab
    //Criterion 8: darts still work like before and land under the target
    @Test
    void throwDart_StillLandsUnderTarget() {

        setUp("#@......#", MonsterType.GIANT_RAT);
        int slot = game.player().addItemToPack(new ThrownWeapon(ThrownWeapon.Kind.DART, 1));

        CommandResult result = game.submit(new ThrowCommand(slot));

        assertTrue(result.performed());
        assertFalse(game.contents().itemsAt(spot).isEmpty());
    }
}
