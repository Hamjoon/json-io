package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setTrueCharacter_42_SDTest {

    @Test
    public void testSetTrueCharacter() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: set the true character to a specific value
        Character expected = 'Y';
        ReadOptionsBuilder returned = builder.setTrueCharacter(expected);

        // Assert: the method returns the same builder (fluent API)
        assertSame("setTrueCharacter should return the same builder instance", builder, returned);

        // Build the options and verify the true character was stored correctly
        ReadOptions options = builder.build();
        assertEquals("The true character should be set to the supplied value",
                     expected, options.getTrueCharacter());
    }
}
