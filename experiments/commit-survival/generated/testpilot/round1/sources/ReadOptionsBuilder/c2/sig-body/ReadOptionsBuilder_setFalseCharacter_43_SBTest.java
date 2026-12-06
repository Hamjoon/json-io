package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setFalseCharacter_43_SBTest {

    @Test
    public void testSetFalseCharacter() {
        // Arrange: create a new builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: set the false character to a non‑default value and capture the returned builder
        ReadOptionsBuilder returned = builder.setFalseCharacter('X');

        // Build the ReadOptions instance to inspect the internal state
        ReadOptions options = builder.build();

        // Assert: the builder returns itself (fluent API)
        assertSame("setFalseCharacter should return the same builder instance", builder, returned);

        // Assert: the false character was correctly stored in the converter options
        assertNotNull("Converter options should not be null", options.converterOptions);
        assertEquals("False character should be set to the supplied value",
                     Character.valueOf('X'), options.converterOptions.falseChar);
    }
}
