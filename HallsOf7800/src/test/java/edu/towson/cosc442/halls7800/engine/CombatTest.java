package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.combat.AttackProfile;
import edu.towson.cosc442.halls7800.combat.AttackResult;
import edu.towson.cosc442.halls7800.combat.Combat;
import edu.towson.cosc442.halls7800.combat.DamageType;
import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.entity.Player;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.world.Position;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link Combat}. This lives in the engine package because it needs the live
 * {@link Player}, which {@link GameSession} only exposes to engine code.
 *
 * <p>Outcomes are made predictable without a scripted RNG: a stunned defender is always hit, a
 * sleeping one is always critically hit, fixed damage ranges give a known roll, and arcane damage
 * ignores armor.
 */
class CombatTest {

    private static final Position NEXT_TO_PLAYER = new Position(2, 1);
    private static final Position OUT_OF_SIGHT_A = new Position(7, 1);
    private static final Position OUT_OF_SIGHT_B = new Position(8, 1);

    private GameSession game;
    private Player player;
    private final List<GameEvent.Type> events = new ArrayList<>();

    @BeforeEach
    void setUp() {
        FixedFloorSource source = new FixedFloorSource()
                .add("Arena",
                        "###########",
                        "#@....#...#",
                        "#.....#...#",
                        "###########");
        game = new GameSession(1L, source, "Tester");
        player = game.player();
        game.events().subscribe(event -> events.add(event.type()));
    }

    /** A fixed-damage arcane attack with no crit chance and no on-hit effect. */
    private static AttackProfile zap(int damage) {
        return new AttackProfile(0, damage, damage, DamageType.ARCANE, 0, null, 0, 0, 0, "zap");
    }

    private Monster stunnedGoblinAt(Position p) {
        Monster goblin = new Monster(MonsterType.OFF_BY_ONE_GOBLIN, p, false);
        game.addMonster(goblin);
        goblin.applyEffect(EffectType.STUNNED, 5, 0);
        return goblin;
    }

    private String lastMessage() {
        return game.messages().lastText();
    }

    private boolean logged(String text) {
        return game.messages().all().stream().anyMatch(e -> e.text().equals(text));
    }

    //Lauren
    //A normal player hit reports the damage, records it, and wakes the monster to hunt the player.
    @Test
    void playerHitReportsDamageRecordsItAndAlertsMonster() {
        Monster goblin = stunnedGoblinAt(NEXT_TO_PLAYER);

        AttackResult result = Combat.attackWith(game, player, goblin, zap(2), false);

        assertTrue(result.hit());
        assertEquals(2, result.damage());
        assertEquals("You zap the off-by-one goblin for 2.", lastMessage());
        assertEquals(2, game.stats().damageDealt());
        assertEquals(0, game.stats().damageTaken());
        assertEquals(Monster.State.HUNTING, goblin.state());
        assertEquals(player.position(), goblin.lastKnownPlayerPosition());
        assertTrue(events.contains(GameEvent.Type.ATTACK_HIT));
    }

    //Lauren
    //A critical hit on a sleeping monster deals 1.5x damage, uses the critical wording, and wakes it.
    @Test
    void criticalHitOnSleepingMonsterUsesCriticalWording() {
        Monster goblin = new Monster(MonsterType.OFF_BY_ONE_GOBLIN, NEXT_TO_PLAYER, true);
        game.addMonster(goblin);

        AttackResult result = Combat.attackWith(game, player, goblin, zap(2), false);

        assertTrue(result.critical());
        assertEquals(3, result.damage());
        assertEquals("Critical! You zap the off-by-one goblin for 3!", lastMessage());
        assertFalse(goblin.isAsleep());
    }

    //Lauren
    //An immune defender is reported as unharmed rather than taking 0 damage.
    @Test
    void immuneDefenderIsReportedUnharmed() {
        Monster ooze = new Monster(MonsterType.MEMORY_LEAK_OOZE, NEXT_TO_PLAYER, false);
        game.addMonster(ooze);
        ooze.applyEffect(EffectType.STUNNED, 5, 0);
        AttackProfile venom = new AttackProfile(0, 3, 3, DamageType.POISON, 0, null, 0, 0, 0, "zap");

        AttackResult result = Combat.attackWith(game, player, ooze, venom, false);

        assertTrue(result.immune());
        assertEquals(MonsterType.MEMORY_LEAK_OOZE.maxHp(), ooze.hp());
        assertEquals("You zap the memory-leak ooze, but the memory-leak ooze is unharmed.", lastMessage());
    }

    //Lauren
    //A hit that rolls zero damage with nothing absorbed says it does no damage.
    @Test
    void zeroDamageHitSaysItDoesNoDamage() {
        Monster goblin = stunnedGoblinAt(NEXT_TO_PLAYER);

        Combat.attackWith(game, player, goblin, zap(0), false);

        assertEquals("You zap the off-by-one goblin, but it does no damage.", lastMessage());
    }

    //Lauren
    //A shielded hit reports both the damage dealt and the amount the shield absorbed.
    @Test
    void shieldedHitReportsAbsorbedAmount() {
        Monster goblin = stunnedGoblinAt(NEXT_TO_PLAYER);
        goblin.applyEffect(EffectType.SHIELDED, 5, 5);

        AttackResult result = Combat.attackWith(game, player, goblin, zap(2), false);

        assertEquals(0, result.damage());
        assertEquals(2, result.absorbed());
        assertEquals("You zap the off-by-one goblin for 0 (2 absorbed).", lastMessage());
        assertEquals(MonsterType.OFF_BY_ONE_GOBLIN.maxHp(), goblin.hp());
    }

    //Lauren
    //When an on-hit effect takes hold, a second message names the effect on the defender.
    @Test
    void inflictedEffectIsReportedAfterTheHit() {
        Monster goblin = stunnedGoblinAt(NEXT_TO_PLAYER);
        AttackProfile poisonZap = new AttackProfile(0, 2, 2, DamageType.ARCANE, 0,
                EffectType.POISONED, 100, 3, 1, "zap");

        AttackResult result = Combat.attackWith(game, player, goblin, poisonZap, false);

        assertEquals(EffectType.POISONED, result.inflicted());
        assertTrue(logged("You zap the off-by-one goblin for 2."));
        assertEquals("The off-by-one goblin is poisoned.", lastMessage());
    }

    //Lauren
    //A melee miss uses the "miss" wording and signals a missed attack.
    @Test
    void meleeMissIsReportedAndSignalled() {
        Monster goblin = new Monster(MonsterType.OFF_BY_ONE_GOBLIN, NEXT_TO_PLAYER, false);
        game.addMonster(goblin);
        // Hit chance floors at 5%, so with a fixed seed this misses within a few tries.
        AttackProfile wild = new AttackProfile(-100, 1, 1, DamageType.ARCANE, 0, null, 0, 0, 0, "zap");
        AttackResult result = Combat.attackWith(game, player, goblin, wild, false);
        for (int i = 0; i < 50 && result.hit(); i++) {
            result = Combat.attackWith(game, player, goblin, wild, false);
        }

        assertFalse(result.hit());
        assertEquals("You miss the off-by-one goblin.", lastMessage());
        assertTrue(events.contains(GameEvent.Type.ATTACK_MISSED));
    }

    //Lauren
    //A ranged miss uses the attack's verb followed by "but misses".
    @Test
    void rangedMissUsesAttackVerb() {
        Monster goblin = new Monster(MonsterType.OFF_BY_ONE_GOBLIN, NEXT_TO_PLAYER, false);
        game.addMonster(goblin);
        AttackProfile wildShot = new AttackProfile(-100, 1, 1, DamageType.ARCANE, 0, null, 0, 0, 0, "shoot at");
        AttackResult result = Combat.attackWith(game, goblin, player, wildShot, true);
        for (int i = 0; i < 50 && result.hit(); i++) {
            result = Combat.attackWith(game, goblin, player, wildShot, true);
        }

        assertFalse(result.hit());
        assertEquals("The off-by-one goblin shoots at you, but misses.", lastMessage());
    }

    //Lauren
    //A player's ranged miss conjugates "miss" for the player instead of saying "but misses".
    @Test
    void playerRangedMissSaysButMiss() {
        Monster goblin = new Monster(MonsterType.OFF_BY_ONE_GOBLIN, NEXT_TO_PLAYER, false);
        game.addMonster(goblin);
        AttackProfile wildShot = new AttackProfile(-100, 1, 1, DamageType.ARCANE, 0, null, 0, 0, 0, "shoot at");
        AttackResult result = Combat.attackWith(game, player, goblin, wildShot, true);
        for (int i = 0; i < 50 && result.hit(); i++) {
            result = Combat.attackWith(game, player, goblin, wildShot, true);
        }

        assertFalse(result.hit());
        assertEquals("You shoot at the off-by-one goblin, but miss.", lastMessage());
    }

    //Lauren
    //A monster hitting the player records damage taken and signals that the player was hurt.
    @Test
    void monsterHittingPlayerRecordsDamageTaken() {
        Monster goblin = new Monster(MonsterType.OFF_BY_ONE_GOBLIN, NEXT_TO_PLAYER, false);
        game.addMonster(goblin);
        player.applyEffect(EffectType.STUNNED, 5, 0);
        int hpBefore = player.hp();

        Combat.attackWith(game, goblin, player, zap(2), false);

        assertEquals(hpBefore - 2, player.hp());
        assertEquals(2, game.stats().damageTaken());
        assertEquals(0, game.stats().damageDealt());
        assertEquals("The off-by-one goblin zaps you for 2.", lastMessage());
        assertTrue(events.contains(GameEvent.Type.PLAYER_HURT));
        assertFalse(events.contains(GameEvent.Type.ATTACK_HIT));
    }

    //Lauren
    //A monster's killing blow ends the run and names the monster as the cause of death.
    @Test
    void monsterKillingPlayerEndsTheRun() {
        Monster goblin = new Monster(MonsterType.OFF_BY_ONE_GOBLIN, NEXT_TO_PLAYER, false);
        game.addMonster(goblin);
        player.applyEffect(EffectType.STUNNED, 5, 0);
        player.takeDamage(player.hp() - 1);

        AttackResult result = Combat.attackWith(game, goblin, player, zap(2), false);

        assertTrue(result.killed());
        assertEquals(GamePhase.DEAD, game.phase());
        assertEquals("slain by the off-by-one goblin", game.stats().causeOfDeath());
    }

    //Lauren
    //The player's killing blow removes the monster, counts the kill, and awards experience.
    @Test
    void playerKillingMonsterRemovesItAndAwardsExperience() {
        Monster goblin = stunnedGoblinAt(NEXT_TO_PLAYER);
        int xpBefore = player.experience();

        AttackResult result = Combat.attackWith(game, player, goblin, zap(50), false);

        assertTrue(result.killed());
        assertFalse(game.monsters().contains(goblin));
        assertEquals(1, game.stats().totalKills());
        assertTrue(player.experience() > xpBefore);
        assertTrue(logged("You defeat the off-by-one goblin."));
        assertTrue(events.contains(GameEvent.Type.CREATURE_DIED));
    }

    //Lauren
    //Monsters fighting each other out of the player's sight produce no messages, events, or stats.
    @Test
    void unseenMonsterFightIsSilent() {
        Monster attacker = new Monster(MonsterType.OFF_BY_ONE_GOBLIN, OUT_OF_SIGHT_A, false);
        game.addMonster(attacker);
        Monster defender = stunnedGoblinAt(OUT_OF_SIGHT_B);
        int messagesBefore = game.messages().size();

        AttackResult result = Combat.attackWith(game, attacker, defender, zap(2), false);

        assertTrue(result.hit());
        assertEquals(MonsterType.OFF_BY_ONE_GOBLIN.maxHp() - 2, defender.hp());
        assertEquals(messagesBefore, game.messages().size());
        assertTrue(events.isEmpty());
        assertEquals(0, game.stats().damageDealt());
        assertEquals(0, game.stats().damageTaken());
    }

    //Lauren
    //Monsters fighting each other in the player's sight are still reported.
    @Test
    void visibleMonsterFightIsReported() {
        Monster attacker = new Monster(MonsterType.OFF_BY_ONE_GOBLIN, new Position(3, 1), false);
        game.addMonster(attacker);
        Monster defender = stunnedGoblinAt(new Position(4, 1));

        Combat.attackWith(game, attacker, defender, zap(2), false);

        assertEquals("The off-by-one goblin zaps the off-by-one goblin for 2.", lastMessage());
    }

    //Lauren
    //A melee attack through Combat.attack uses the attacker's own melee profile and returns its result.
    @Test
    void meleeAttackUsesAttackersMeleeProfile() {
        Monster goblin = stunnedGoblinAt(NEXT_TO_PLAYER);

        AttackResult result = Combat.attack(game, player, goblin, false);

        assertTrue(result.hit());
        assertEquals(MonsterType.OFF_BY_ONE_GOBLIN.maxHp() - result.damage(), goblin.hp());
        assertTrue(lastMessage().contains(player.meleeAttack().verb()));
    }

    //Lauren
    //Asking for a ranged attack from a creature without one is rejected.
    @Test
    void rangedAttackWithoutRangedProfileThrows() {
        Monster goblin = stunnedGoblinAt(NEXT_TO_PLAYER);

        assertThrows(IllegalArgumentException.class, () -> Combat.attack(game, player, goblin, true));
    }

    //Lauren
    //A thief that hits the player steals gold, which is the after-hit ability hook.
    @Test
    void thiefHittingPlayerStealsGold() {
        Monster thief = new Monster(MonsterType.SESSION_HIJACKER, NEXT_TO_PLAYER, false);
        game.addMonster(thief);
        player.applyEffect(EffectType.STUNNED, 5, 0);
        player.addGold(50);
        int goldBefore = player.gold();

        Combat.attackWith(game, thief, player, zap(1), false);

        assertEquals(goldBefore - 15, player.gold());
        assertEquals(15, thief.stolenGold());
    }

    //Lauren
    //A splitting monster that is hurt by a hit splits, which is the monster after-hit hook.
    @Test
    void splittingMonsterSplitsWhenHurt() {
        Monster ooze = new Monster(MonsterType.MEMORY_LEAK_OOZE, NEXT_TO_PLAYER, false);
        game.addMonster(ooze);
        ooze.applyEffect(EffectType.STUNNED, 5, 0);

        Combat.attackWith(game, player, ooze, zap(2), false);

        assertEquals(2, game.monsters().size());
    }

    //Lauren
    //Knocking out Doc sends Doc back to the Atrium instead of killing Doc.
    @Test
    void companionKnockedOutLeavesTheFloor() {
        game.recruitCompanion();
        Monster goblin = new Monster(MonsterType.OFF_BY_ONE_GOBLIN, new Position(3, 2), false);
        game.addMonster(goblin);

        for (int i = 0; i < 500 && game.companion() != null; i++) {
            game.attackCompanion(goblin, false);
        }

        assertNull(game.companion());
        assertTrue(lastMessage().contains("scampers back up to the Atrium"));
    }
}
