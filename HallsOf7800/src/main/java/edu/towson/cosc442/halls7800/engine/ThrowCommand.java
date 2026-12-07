package edu.towson.cosc442.halls7800.engine;

import edu.towson.cosc442.halls7800.combat.Combat;
import edu.towson.cosc442.halls7800.effect.EffectManager;
import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.Player;
import edu.towson.cosc442.halls7800.item.Item;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.ThrownWeapon;
import edu.towson.cosc442.halls7800.world.LineOfSight;
import edu.towson.cosc442.halls7800.world.Position;
import java.util.List;

/**
 * Throws one missile from a pack slot at the nearest visible monster within range. The missile
 * lands under the target (or where its flight stopped) and can be picked up again. A thrown
 * potion always shatters instead: harmful kinds affect the monster they hit, others are wasted.
 *
 * @param slot the pack slot index (0 = 'a')
 */
public record ThrowCommand(int slot) implements Command {

    @Override
    public String encode() {
        return "T:" + slot;
    }

    @Override
    public CommandResult execute(GameSession session) {
        Player player = session.player();
        Item item = player.inventory().get(slot);
        if (item == null) {
            return CommandResult.rejected("You don't have that item.");
        }
        //Zaynab
        //Potions take their own path (Task 7: throwable potions); everything else works the same as before.
        if (item instanceof Potion) {
            return throwPotion(session, player);
        }
        //Lauren
        //Checks the copied slot value without retaining an unused mutable weapon reference.
        if (!(item instanceof ThrownWeapon)) {
            return CommandResult.rejected("That isn't made for throwing.");
        }
        Monster target = nearestTarget(session);
        if (target == null) {
            return CommandResult.rejected("There is nothing in range to throw at.");
        }
        //Lauren
        //Removes the thrown unit through Player while keeping the inventory itself private.
        ThrownWeapon one = (ThrownWeapon) player.removeOneItemAt(slot);
        List<Position> flight = LineOfSight.trajectory(session.floor(), player.position(), target.position(),
                ThrownWeapon.RANGE);
        Position landing = flight.isEmpty() ? player.position() : flight.get(flight.size() - 1);
        if (landing.equals(target.position())) {
            Combat.attackWith(session, player, target, one.profile(player.accuracy()), true);
            session.placeItem(target.position(), one);
        } else {
            session.placeItem(landing, one);
            session.message("The " + one.name(session.identification()) + " falls short.");
        }
        return CommandResult.acted(player.actionCost());
    }

    //Zaynab
    //Throws one potion at the same target a dart would pick. It never misses and always shatters (never left on the floor).
    private CommandResult throwPotion(GameSession session, Player player) {
        Monster target = nearestTarget(session);
        if (target == null) {
            return CommandResult.rejected("There is nothing in range to throw at.");
        }
        Potion potion = (Potion) player.removeOneItemAt(slot);
        Potion.Kind kind = potion.kind();
        String name = potion.name(session.identification());
        List<Position> flight = LineOfSight.trajectory(session.floor(), player.position(), target.position(),
                ThrownWeapon.RANGE);
        Position landing = flight.isEmpty() ? player.position() : flight.get(flight.size() - 1);

        if (!landing.equals(target.position())) {
            if (kind == Potion.Kind.LIQUID_FIRE) {
                Hazards.ignite(session, landing);
            }
            return CommandResult.acted(player.actionCost(), "The " + name + " falls short and shatters.");
        }

        target.alert();
        target.setLastKnownPlayerPosition(player.position());
        EffectManager.Outcome outcome = switch (kind) {
            case POISON -> target.applyEffect(EffectType.POISONED, 6, 2);
            case CONFUSION -> target.applyEffect(EffectType.CONFUSED, 8, 0);
            case BLINDNESS -> target.applyEffect(EffectType.BLINDED, 10, 0);
            case LIQUID_FIRE -> target.applyEffect(EffectType.BURNING, 4, 2);
            default -> null;
        };
        if (kind == Potion.Kind.LIQUID_FIRE) {
            Hazards.ignite(session, landing);
        }

        String text = "The " + name + " shatters on " + target.object() + "!";
        if (outcome == null) {
            return CommandResult.acted(player.actionCost(), text + " The potion is wasted.");
        }
        if (outcome == EffectManager.Outcome.RESISTED) {
            return CommandResult.acted(player.actionCost(), text + " It has no effect.");
        }
        boolean newlyKnown = session.identification().learn(kind);
        String learned = newlyKnown ? " It was a potion of " + kind.displayName() + "!" : "";
        return CommandResult.acted(player.actionCost(), text + learned);
    }

    /**
     * @param session the game
     * @return the closest visible monster within throwing range with a clear line, or {@code null}
     */
    static Monster nearestTarget(GameSession session) {
        Position from = session.player().position();
        Monster best = null;
        int bestDistance = Integer.MAX_VALUE;
        for (Monster m : session.monsters()) {
            int d = from.distanceTo(m.position());
            if (d <= ThrownWeapon.RANGE && d < bestDistance && session.currentFloor().isVisible(m.position())
                    && LineOfSight.isClear(session.floor(), from, m.position())) {
                best = m;
                bestDistance = d;
            }
        }
        return best;
    }
}
