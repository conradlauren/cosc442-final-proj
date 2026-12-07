package edu.towson.cosc442.halls7800.effect;

import java.util.Objects;

/**
 * One active status effect on a creature: its type, turns remaining, and strength.
 */
public class StatusEffect {

    private final EffectType type;
    private int remaining;
    private int magnitude;

    /**
     * @param type the effect
     * @param remaining turns left (at least 1)
     * @param magnitude strength, meaning depends on the type (damage per turn, shield points, ...)
     */
    //Lauren
    //Validates StatusEffect constructor inputs before initializing an instance.
    public StatusEffect(EffectType type, int remaining, int magnitude) {
        this(validateType(type), validateDuration(remaining), magnitude, true);
    }

    private StatusEffect(EffectType type, int remaining, int magnitude, boolean validated) {
        this.type = type;
        this.remaining = Math.min(remaining, EffectType.MAX_DURATION);
        this.magnitude = magnitude;
    }

    private static EffectType validateType(EffectType type) {
        return Objects.requireNonNull(type, "type");
    }

    private static int validateDuration(int remaining) {
        if (remaining < 1) {
            throw new IllegalArgumentException("duration must be at least 1");
        }
        return remaining;
    }

    /** @return the effect type */
    public EffectType type() {
        return type;
    }

    /** @return turns left */
    public int remaining() {
        return remaining;
    }

    /** @return the effect's strength */
    public int magnitude() {
        return magnitude;
    }

    void setRemaining(int remaining) {
        this.remaining = Math.max(0, Math.min(remaining, EffectType.MAX_DURATION));
    }

    void setMagnitude(int magnitude) {
        this.magnitude = magnitude;
    }

    /**
     * Counts down one turn.
     *
     * @return {@code true} if the effect has now expired
     */
    boolean countDown() {
        remaining--;
        return remaining <= 0;
    }

    @Override
    public String toString() {
        return type.displayName() + "(" + remaining + (magnitude != 0 ? ", " + magnitude : "") + ")";
    }
}
