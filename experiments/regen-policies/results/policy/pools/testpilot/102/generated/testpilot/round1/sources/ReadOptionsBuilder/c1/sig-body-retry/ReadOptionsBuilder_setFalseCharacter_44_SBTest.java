package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setFalseCharacter_44_SBTest {

    @Test
    public void testSetFalseCharacter() {
        // Arrange: create a builder and a distinct character to use as the false marker
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Character expectedFalseChar = 'F';

        // Act: set the false character and build the ReadOptions instance
        ReadOptions readOptions = builder.setFalseCharacter(expectedFalseChar).build();

        // Assert: the false character configured in the options must match the value we set
        assertNotNull("ReadOptions should not be null", readOptions);

        // The ReadOptions class exposes the configured false character via a getter.
        // Use that getter instead of accessing a non‑public field.
        Character actualFalseChar = readOptions.getFalseChar();

        assertNotNull("False character should be set", actualFalseChar);
        assertEquals("False character was not set correctly",
                     expectedFalseChar,
                     actualFalseChar);
    }
}
