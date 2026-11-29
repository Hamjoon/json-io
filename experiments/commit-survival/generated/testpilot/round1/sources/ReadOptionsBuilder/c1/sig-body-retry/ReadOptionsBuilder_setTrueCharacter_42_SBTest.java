package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link ReadOptionsBuilder#setTrueCharacter(Character)}.
 */
public class ReadOptionsBuilder_setTrueCharacter_42_SBTest {

    @Test
    public void testSetTrueCharacter() throws Exception {
        // Create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // -----------------------------------------------------------------
        // 1) Verify that a non‑null character is stored correctly
        // -----------------------------------------------------------------
        builder.setTrueCharacter('Y');
        Object options = builder.build();               // Build the ReadOptions instance

        // The true character lives inside options.converterOptions.trueChar.
        // Use reflection to reach the private fields.
        Field convField = options.getClass().getDeclaredField("converterOptions");
        convField.setAccessible(true);
        Object convOptions = convField.get(options);

        Field trueCharField = convOptions.getClass().getDeclaredField("trueChar");
        trueCharField.setAccessible(true);
        Character trueChar = (Character) trueCharField.get(convOptions);

        assertEquals("The true character should be the one that was set",
                     Character.valueOf('Y'), trueChar);

        // -----------------------------------------------------------------
        // 2) Verify that a null value clears the setting
        // -----------------------------------------------------------------
        builder.setTrueCharacter(null);
        options = builder.build();

        convField = options.getClass().getDeclaredField("converterOptions");
        convField.setAccessible(true);
        convOptions = convField.get(options);

        trueCharField = convOptions.getClass().getDeclaredField("trueChar");
        trueCharField.setAccessible(true);
        trueChar = (Character) trueCharField.get(convOptions);

        assertNull("Setting a null true character should result in a null value in the options",
                   trueChar);
    }
}
