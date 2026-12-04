package edu.towson.cosc442.halls7800.entity;

import edu.towson.cosc442.halls7800.combat.AttackProfile;
import edu.towson.cosc442.halls7800.effect.StatusEffect;
import edu.towson.cosc442.halls7800.item.Armor;
import edu.towson.cosc442.halls7800.item.InventoryView;
import edu.towson.cosc442.halls7800.item.Weapon;
import edu.towson.cosc442.halls7800.progression.Perk;
import edu.towson.cosc442.halls7800.world.Position;
import java.util.List;
import java.util.Set;

//Lauren
//Captures player state for consumers that need to inspect but must not mutate the active run.
public final class PlayerView {

    private final String name;
    private final Position position;
    private final int hp;
    private final int maxHp;
    private final int gold;
    private final int level;
    private final int experience;
    private final int kills;
    private final int accuracy;
    private final int evasion;
    private final int armor;
    private final int actionCost;
    private final AttackProfile meleeAttack;
    private final boolean alive;
    private final boolean helpless;
    private final Player.Hunger hunger;
    private final List<StatusEffect> activeEffects;
    private final InventoryView inventory;
    private final Weapon weapon;
    private final Armor wornArmor;
    private final int wieldedSlot;
    private final int wornSlot;
    private final List<Perk> perkChoices;
    private final Set<Perk> perks;

    public PlayerView(Player player) {
        name = player.name();
        position = player.position();
        hp = player.hp();
        maxHp = player.maxHp();
        gold = player.gold();
        level = player.level();
        experience = player.experience();
        kills = player.kills();
        accuracy = player.accuracy();
        evasion = player.evasion();
        armor = player.armor();
        actionCost = player.actionCost();
        meleeAttack = player.meleeAttack();
        alive = player.isAlive();
        helpless = player.isHelpless();
        hunger = player.hunger();
        activeEffects = List.copyOf(player.effects().active());
        inventory = player.inventory();
        weapon = player.weapon();
        wornArmor = player.wornArmor();
        int wielded = -1;
        int worn = -1;
        for (int slot = 0; slot < inventory.size(); slot++) {
            if (player.isWieldingAt(slot)) {
                wielded = slot;
            }
            if (player.isWearingAt(slot)) {
                worn = slot;
            }
        }
        wieldedSlot = wielded;
        wornSlot = worn;
        perkChoices = List.copyOf(player.perkChoices());
        perks = Set.copyOf(player.perks());
    }

    public String name() { return name; }
    public Position position() { return position; }
    public int hp() { return hp; }
    public int maxHp() { return maxHp; }
    public int gold() { return gold; }
    public int level() { return level; }
    public int experience() { return experience; }
    public int kills() { return kills; }
    public int accuracy() { return accuracy; }
    public int evasion() { return evasion; }
    public int armor() { return armor; }
    public int actionCost() { return actionCost; }
    public boolean isAlive() { return alive; }
    public boolean isHelpless() { return helpless; }
    public Player.Hunger hunger() { return hunger; }
    public List<StatusEffect> activeEffects() { return activeEffects; }
    public InventoryView inventory() { return inventory; }
    public Weapon weapon() { return weapon == null ? null : (Weapon) weapon.copy(); }
    public Armor wornArmor() { return wornArmor == null ? null : (Armor) wornArmor.copy(); }
    public boolean isWieldingAt(int slot) { return slot == wieldedSlot; }
    public boolean isWearingAt(int slot) { return slot == wornSlot; }
    public List<Perk> perkChoices() { return perkChoices; }
    public Set<Perk> perks() { return perks; }
    public boolean hasPerk(Perk perk) { return perks.contains(perk); }
    public boolean isPlayer() { return true; }
    public AttackProfile meleeAttack() { return meleeAttack; }
}
