package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class CommandCodecTest {

    //Lauren
    //A null token is reported as malformed input rather than leaking a NullPointerException.
    @Test
    void nullTokenIsRejectedAsMalformedInput() {
        assertThrows(IllegalArgumentException.class, () -> CommandCodec.decode(null));
    }

    //Lauren
    //Tokens that require arguments reject absent or invalid arguments explicitly.
    @Test
    void requiredTokenArgumentsAreValidated() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> CommandCodec.decode("M")),
                () -> assertThrows(IllegalArgumentException.class, () -> CommandCodec.decode("S")),
                () -> assertThrows(IllegalArgumentException.class, () -> CommandCodec.decode("S:DOWN")),
                () -> assertThrows(IllegalArgumentException.class, () -> CommandCodec.decode("R")),
                () -> assertThrows(IllegalArgumentException.class, () -> CommandCodec.decode("BUY")),
                () -> assertThrows(IllegalArgumentException.class, () -> CommandCodec.decode("PERK")),
                () -> assertThrows(IllegalArgumentException.class, () -> CommandCodec.decode("SHOP")));
    }
}
