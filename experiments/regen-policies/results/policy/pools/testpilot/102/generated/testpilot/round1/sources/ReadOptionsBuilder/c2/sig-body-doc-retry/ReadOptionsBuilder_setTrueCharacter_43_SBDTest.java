package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setTrueCharacter_43_SBDTest {

    @Test
    public void testSetTrueCharacter() {
        // Arrange: create a builder and a character to use for the true value
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Character expectedTrueChar = 'Y';

        // Act: set the true character and build the options object
        builder.setTrueCharacter(expectedTrueChar);
        ReadOptions options = builder.build();

        // Assert: the options and its converterOptions are non‑null and the trueChar is set correctly
        assertNotNull("ReadOptions should not be null", options);
        assertNotNull("ConverterOptions should not be null", options.getConverterOptions());
        assertEquals("True character should be set to the supplied value",
                     expectedTrueChar, options.getConverterOptions().trueChar);
    }
}
