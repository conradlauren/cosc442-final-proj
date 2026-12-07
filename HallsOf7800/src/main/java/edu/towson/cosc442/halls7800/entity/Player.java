package edu.towson.cosc442.halls7800.entity;

import edu.towson.cosc442.halls7800.combat.AttackProfile;
import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.item.Armor;
import edu.towson.cosc442.halls7800.item.Inventory;
import edu.towson.cosc442.halls7800.item.InventoryView;
import edu.towson.cosc442.halls7800.item.Identification;
import edu.towson.cosc442.halls7800.item.Item;
import edu.towson.cosc442.halls7800.item.EquippableItem;
import edu.towson.cosc442.halls7800.item.QuestItem;
import edu.towson.cosc442.halls7800.item.Wand;
import edu.towson.cosc442.halls7800.item.Weapon;
import edu.towson.cosc442.halls7800.progression.Experience;
import edu.towson.cosc442.halls7800.progression.Perk;
import edu.towson.cosc442.halls7800.util.Rng;
import edu.towson.cosc442.halls7800.world.Position;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * The adventurer controlled by the user. The player's actions come from commands submitted to
 * the {@link GameSession}, never from the scheduler.
 *
 * <p>Beyond the common creature statistics, the player has a pack, a wielded weapon and worn
 * armor (both of which stay in the pack), a purse of gold, and a hunger clock.
 */
public class Player extends Creature {

    /** Starting and base maximum HP. */
    public static final int STARTING_HP = 30;
    /** Base accuracy. */
    public static final int BASE_ACCURACY = 6;
    /** Base evasion. */
    public static final int BASE_EVASION = 3;
    /** Unarmed damage range. */
    public static final int UNARMED_MIN = 1;
    /** Unarmed damage range. */
    public static final int UNARMED_MAX = 4;
    /** Turns between natural regeneration of 1 HP. */
    public static final int REGEN_INTERVAL = 6;

    /** Most satiety the player can store. */
    public static final int MAX_SATIETY = 2000;
    /** Satiety at the start of a run. */
    public static final int STARTING_SATIETY = 1500;
    /** At or below this satiety the player is hungry. */
    public static final int HUNGRY_AT = 300;
    /** At or below this satiety the player is weak (accuracy penalty). */
    public static final int WEAK_AT = 100;
    /** Turns between 1 HP of starvation damage. */
    public static final int STARVE_INTERVAL = 5;

    /** How well fed the player is. */
    public enum Hunger {
        /** Plenty of food in the belly. */
        FED,
        /** Getting hungry; no penalty yet. */
        HUNGRY,
        /** Weak from hunger: accuracy suffers. */
        WEAK,
        /** Starving: losing HP. */
        STARVING
    }

    private final Inventory inventory = new Inventory();
    private Weapon weapon;
    private Armor armor;
    private int gold;
    private int satiety = STARTING_SATIETY;
    private int starvingTurns;
    private int experience;
    private int level = 1;
    private final Set<Perk> perks = EnumSet.noneOf(Perk.class);
    private final List<Perk> perkChoices = new ArrayList<>();
    private int pendingPerks;
    private int kills;
    private int turnsSinceRegen;
    private int hungerTicks;

    /**
     * @param name the adventurer's name
     * @param position starting position
     */
    public Player(String name, Position position) {
        super(name, position, STARTING_HP);
        setBaseAccuracy(BASE_ACCURACY);
        setBaseEvasion(BASE_EVASION);
        setBaseArmor(0);
    }

    @Override
    public boolean isPlayer() {
        return true;
    }

    // ----- combat -----

    @Override
    public int accuracy() {
        int total = super.accuracy();
        if (weapon != null) {
            total += weapon.accuracyBonus();
        }
        if (hunger() == Hunger.WEAK || hunger() == Hunger.STARVING) {
            total -= 2;
        }
        total += level - 1;
        if (perks.contains(Perk.PRECISION)) {
            total += 2;
        }
        return total;
    }

    @Override
    public int evasion() {
        if (isHelpless()) {
            return 0;
        }
        int penalty = armor == null ? 0 : armor.evasionPenalty();
        int bonus = level / 2 + (perks.contains(Perk.FOOTWORK) ? 2 : 0);
        return Math.max(0, super.evasion() + bonus - penalty);
    }

    @Override
    public int armor() {
        return super.armor() + (armor == null ? 0 : armor.armorValue());
    }

    @Override
    public AttackProfile meleeAttack() {
        AttackProfile base = weapon == null
                ? AttackProfile.basic(accuracy(), UNARMED_MIN, UNARMED_MAX, 5, "punch")
                : weapon.profile(accuracy());
        int crit = base.critPercent() + (perks.contains(Perk.PRECISION) ? 5 : 0);
        int min = base.minDamage();
        int max = base.maxDamage();
        if (perks.contains(Perk.BERSERKER) && hp() * 100 < maxHp() * 40) {
            min = min * 3 / 2;
            max = max * 3 / 2;
        }
        return new AttackProfile(base.accuracy(), min, max, base.damageType(), crit, base.onHitEffect(),
                base.onHitPercent(), base.effectDuration(), base.effectMagnitude(), base.verb());
    }

    /** @return extra damage added to thrown weapons */
    public int thrownDamageBonus() {
        return perks.contains(Perk.SHARPSHOOTER) ? 2 : 0;
    }

    /** @return ticks a melee attack takes with the current weapon, including haste and slow */
    public int attackCost() {
        int base = weapon == null ? baseActionCost() : weapon.attackCost();
        return effects().modifyActionCost(base);
    }

    // ----- equipment -----

    /** @return the pack */
    //Lauren
    //Returns a read-only snapshot so callers cannot change the player's owned pack directly.
    public InventoryView inventory() {
        return new InventoryView(inventory);
    }

    /** @return the wielded weapon, or {@code null} */
    //Lauren
    //Returns a weapon copy so callers cannot mutate the player's equipped weapon.
    public Weapon weapon() {
        return weapon == null ? null : (Weapon) weapon.copy();
    }

    /** @return the worn armor, or {@code null} */
    //Lauren
    //Returns an armor copy so callers cannot mutate the player's equipped armor.
    public Armor wornArmor() {
        return armor == null ? null : (Armor) armor.copy();
    }

    //Lauren
    //Adds items through Player so callers cannot mutate the owned Inventory instance.
    public boolean addItem(Item item) {
        return addItemToPack(item) >= 0;
    }

    //Lauren
    //Stores an item copy and returns its slot so callers cannot retain a mutable owned-item reference.
    public int addItemToPack(Item item) {
        if (!inventory.canAdd(item)) {
            return -1;
        }
        int stackSlot = -1;
        for (int slot = 0; slot < inventory.size(); slot++) {
            if (inventory.get(slot).canStackWith(item)) {
                stackSlot = slot;
                break;
            }
        }
        if (!inventory.add(item.copy())) {
            return -1;
        }
        return stackSlot >= 0 ? stackSlot : inventory.size() - 1;
    }

    //Lauren
    //Removes items by slot through Player so equipment and pack state stay coordinated.
    public Item removeItemAt(int slot, int count) {
        Item item = inventory.get(slot);
        if (item == null) {
            throw new IllegalArgumentException("No item in pack slot " + slot);
        }
        return inventory.remove(item, count);
    }

    //Lauren
    //Removes one item from a selected slot without exposing the mutable Inventory.
    public Item removeOneItemAt(int slot) {
        return removeItemAt(slot, 1);
    }

    //Lauren
    //Equips only a weapon already owned in the requested pack slot.
    public void equipWeaponAt(int slot) {
        Item item = inventory.get(slot);
        if (!(item instanceof Weapon ownedWeapon)) {
            throw new IllegalArgumentException("Pack slot does not contain a weapon");
        }
        weapon = ownedWeapon;
        weapon.reveal();
    }

    //Lauren
    //Unequips the weapon through Player rather than accepting an external mutable reference.
    public void unequipWeapon() {
        weapon = null;
    }

    //Lauren
    //Equips only armor already owned in the requested pack slot.
    public void equipArmorAt(int slot) {
        Item item = inventory.get(slot);
        if (!(item instanceof Armor ownedArmor)) {
            throw new IllegalArgumentException("Pack slot does not contain armor");
        }
        armor = ownedArmor;
        armor.reveal();
    }

    //Lauren
    //Unequips armor through Player rather than accepting an external mutable reference.
    public void unequipArmor() {
        armor = null;
    }

    public boolean isWieldingAt(int slot) {
        return inventory.get(slot) == weapon;
    }

    public boolean isWearingAt(int slot) {
        return inventory.get(slot) == armor;
    }

    public boolean isEquippedAt(int slot) {
        Item item = inventory.get(slot);
        return item != null && (item == weapon || item == armor);
    }

    //Lauren
    //Applies the Warden's reward to owned equipment and returns a safe display copy.
    public Weapon improveWieldedWeapon() {
        if (weapon == null) {
            return null;
        }
        weapon.addUpgrade(1);
        weapon.removeCurse();
        weapon.reveal();
        return (Weapon) weapon.copy();
    }

    //Lauren
    //Improves equipped gear internally so a command never mutates an exposed equipment reference.
    public EquippableItem refactorEquipment() {
        EquippableItem target = weapon != null ? weapon : armor;
        if (target == null) {
            return null;
        }
        boolean wasCursed = target.isCursed();
        target.addUpgrade(1);
        if (wasCursed) {
            target.removeCurse();
        }
        target.reveal();
        return (EquippableItem) target.copy();
    }

    //Lauren
    //Lifts curses through Player so inventory equipment is updated without mutable item access.
    public int liftInventoryCurses() {
        int fixed = 0;
        for (EquippableItem item : inventory.ofType(EquippableItem.class)) {
            if (item.isCursed()) {
                item.removeCurse();
                item.reveal();
                fixed++;
            }
        }
        return fixed;
    }

    //Lauren
    //Removes matching quest-item stacks internally without exposing inventory mutation.
    public void removeQuestItems(QuestItem.Kind kind) {
        for (Item item : new ArrayList<>(inventory.items())) {
            if (item instanceof QuestItem questItem && questItem.kind() == kind) {
                inventory.remove(item, item.quantity());
            }
        }
    }

    //Lauren
    //Identifies an owned item by slot without exposing a mutable item reference.
    public void identifyItemAt(int slot, Identification identification) {
        Item item = inventory.get(slot);
        if (item == null) {
            throw new IllegalArgumentException("No item in pack slot " + slot);
        }
        identification.identify(item);
    }

    //Lauren
    //Advances recharge on owned wands without exposing mutable inventory items to callers.
    public void tickWandRecharges() {
        for (Wand wand : inventory.ofType(Wand.class)) {
            wand.tickRecharge();
        }
    }

    //Lauren
    //Uses a charge on the wand held in the specified pack slot.
    public boolean useWandChargeAt(int slot) {
        Item item = inventory.get(slot);
        if (!(item instanceof Wand wand)) {
            throw new IllegalArgumentException("Pack slot does not contain a wand");
        }
        return wand.useCharge();
    }

    // ----- gold -----

    /** @return coins in the purse */
    public int gold() {
        return gold;
    }

    /**
     * @param amount coins to add (0 or more)
     */
    public void addGold(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("amount cannot be negative");
        }
        gold += amount;
    }

    /**
     * Pays coins if the purse holds enough.
     *
     * @param amount price
     * @return {@code true} if paid
     */
    public boolean spendGold(int amount) {
        if (amount < 0 || amount > gold) {
            return false;
        }
        gold -= amount;
        return true;
    }

    // ----- hunger -----

    /** @return current satiety */
    public int satiety() {
        return satiety;
    }

    /** @return hunger level derived from satiety */
    public Hunger hunger() {
        if (satiety <= 0) {
            return Hunger.STARVING;
        }
        if (satiety <= WEAK_AT) {
            return Hunger.WEAK;
        }
        if (satiety <= HUNGRY_AT) {
            return Hunger.HUNGRY;
        }
        return Hunger.FED;
    }

    /**
     * Restores satiety, up to {@link #MAX_SATIETY}.
     *
     * @param amount satiety to add
     */
    public void eat(int amount) {
        satiety = Math.min(MAX_SATIETY, satiety + Math.max(0, amount));
        starvingTurns = 0;
    }

    /**
     * Burns one turn's worth of food. Called once per player turn.
     *
     * @return a message if the hunger level changed (or starvation hurt), otherwise {@code null}
     */
    public String tickHunger() {
        Hunger before = hunger();
        hungerTicks++;
        if (!perks.contains(Perk.IRON_STOMACH) || hungerTicks % 2 == 0) {
            satiety = Math.max(0, satiety - 1);
        }
        Hunger after = hunger();
        if (after == Hunger.STARVING) {
            starvingTurns++;
            if (starvingTurns % STARVE_INTERVAL == 0) {
                takeDamage(1);
                return before != after ? "You are starving!" : "You are starving to death!";
            }
        }
        if (after != before) {
            return switch (after) {
                case HUNGRY -> "You are getting hungry.";
                case WEAK -> "You feel weak from hunger.";
                case STARVING -> "You are starving!";
                default -> null;
            };
        }
        return null;
    }

    // ----- progress -----

    /**
     * Regains 1 HP every {@link #REGEN_INTERVAL} turns unless starving. Called once per turn.
     *
     * @return HP regained this turn (0 or 1)
     */
    public int naturalRegeneration() {
        if (hunger() == Hunger.STARVING) {
            return 0;
        }
        turnsSinceRegen++;
        int interval = perks.contains(Perk.QUICK_RECOVERY) ? REGEN_INTERVAL / 2 : REGEN_INTERVAL;
        if (turnsSinceRegen >= interval) {
            turnsSinceRegen = 0;
            return heal(1);
        }
        return 0;
    }

    /** @return total experience earned */
    public int experience() {
        return experience;
    }

    /**
     * Adds experience without applying level-ups. Prefer {@link #gainExperience}.
     *
     * @param amount experience to add (0 or more)
     */
    public void addExperience(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("experience cannot be negative");
        }
        experience += amount;
    }

    /**
     * Adds experience and applies any level-ups it earns: more HP, accuracy and evasion, and a
     * perk choice at every third level.
     *
     * @param amount experience to add (0 or more)
     * @param rng randomness used to pick which perks are offered
     * @return messages describing level-ups (empty if none)
     */
    public List<String> gainExperience(int amount, Rng rng) {
        addExperience(amount);
        List<String> messages = new ArrayList<>();
        int target = Experience.levelFor(experience);
        while (level < target) {
            level++;
            setMaxHp(maxHp() + Experience.HP_PER_LEVEL);
            heal(Experience.HP_PER_LEVEL);
            messages.add("Welcome to level " + level + "! You feel more capable.");
            if (Experience.grantsPerk(level)) {
                pendingPerks++;
                if (perkChoices.isEmpty()) {
                    offerPerks(rng);
                }
                messages.add("You may choose a new perk.");
            }
        }
        return messages;
    }

    private void offerPerks(Rng rng) {
        List<Perk> available = new ArrayList<>();
        for (Perk p : Perk.values()) {
            if (!perks.contains(p)) {
                available.add(p);
            }
        }
        rng.shuffle(available);
        perkChoices.clear();
        perkChoices.addAll(available.subList(0, Math.min(Experience.PERK_CHOICES, available.size())));
        if (perkChoices.isEmpty()) {
            pendingPerks = 0;
        }
    }

    /**
     * Takes one of the offered perks.
     *
     * @param perk the chosen perk; must be one of {@link #perkChoices()}
     * @param rng randomness used if another perk choice is still owed
     * @return {@code true} if the perk was granted
     */
    public boolean choosePerk(Perk perk, Rng rng) {
        if (!perkChoices.contains(perk)) {
            return false;
        }
        perks.add(perk);
        if (perk == Perk.TOUGHNESS) {
            setMaxHp(maxHp() + 10);
            heal(10);
        }
        pendingPerks--;
        perkChoices.clear();
        if (pendingPerks > 0) {
            offerPerks(rng);
        }
        return true;
    }

    /** @return the perks on offer (empty when no choice is pending) */
    public List<Perk> perkChoices() {
        return Collections.unmodifiableList(perkChoices);
    }

    /**
     * @param perk a perk
     * @return {@code true} if the player has it
     */
    public boolean hasPerk(Perk perk) {
        return perks.contains(perk);
    }

    /** @return the perks the player has */
    public Set<Perk> perks() {
        return Collections.unmodifiableSet(perks);
    }

    /** @return current experience level */
    public int level() {
        return level;
    }

    /** @return number of monsters defeated */
    public int kills() {
        return kills;
    }

    /** Records one defeated monster. */
    public void recordKill() {
        kills++;
    }

    /**
     * Always throws: the scheduler must stop before the player's turn and wait for a command.
     *
     * @param session unused
     * @return never returns normally
     */
    @Override
    protected int act(GameSession session) {
        throw new IllegalStateException("Player turns are driven by commands, not the scheduler");
    }
}
