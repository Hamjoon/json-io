package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setFalseCharacter_44_STest {

    @Test
    public void testSetFalseCharacter() {
        // Create a fresh builder and capture the default false character
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Character defaultFalseChar = builder.build().getFalseChar();

        // Choose a new character that is different from the default
        char newFalseChar = (defaultFalseChar != null && defaultFalseChar == 'X') ? 'Y' : 'X';

        // Set the false character and verify the builder returns itself (fluent API)
        ReadOptionsBuilder returnedBuilder = builder.setFalseCharacter(newFalseChar);
        assertSame("setFalseCharacter should return the same builder instance for chaining",
                builder, returnedBuilder);

        // Build the options and verify the false character was correctly stored
        ReadOptions options = builder.build();
        assertEquals("The false character should be the one that was set",
                Character.valueOf(newFalseChar), options.getFalseChar());

        // Ensure that setting the character does not affect other unrelated fields
        // (e.g., true character should remain unchanged)
        assertEquals("True character should remain the default",
                builder.build().getTrueChar(),
                options.getTrueChar());
    }
}
