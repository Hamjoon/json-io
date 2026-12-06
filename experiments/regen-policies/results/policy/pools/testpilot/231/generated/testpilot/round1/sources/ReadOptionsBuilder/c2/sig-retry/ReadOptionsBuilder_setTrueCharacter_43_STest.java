package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setTrueCharacter_43_STest {

    @Test
    public void testSetTrueCharacter() {
        // Create a builder and set a custom true character
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Character customTrueChar = 'Y';

        // Verify fluent API returns the same builder instance
        assertSame("setTrueCharacter should return the same builder for chaining",
                builder, builder.setTrueCharacter(customTrueChar));

        // Build the options and verify the true character was stored correctly
        ReadOptions options = builder.build();
        assertEquals("The true character should be the one that was set",
                customTrueChar.charValue(), options.getTrueChar());

        // Now set the true character to null and verify the field reverts to the default
        builder.setTrueCharacter(null);
        ReadOptions optionsWithNull = builder.build();
        // The default true character used by json‑io is 't'
        assertEquals("Setting the true character to null should revert to the default",
                't', optionsWithNull.getTrueChar());
    }
}
