package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setTrueCharacter_43_SBDTest {

    @Test
    public void testSetTrueCharacter() {
        // Create a new builder and set a true‑character
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.setTrueCharacter('Y');

        // The builder should return itself for fluent chaining
        assertSame("setTrueCharacter should return the same builder instance", builder, returned);

        // Build the ReadOptions and verify the trueChar is stored correctly
        ReadOptions options = builder.build();
        assertNotNull("ReadOptions must not be null", options);
        assertNotNull("ConverterOptions must be present", options.converterOptions);
        assertEquals("trueChar should be the character supplied", Character.valueOf('Y'), options.converterOptions.trueChar);

        // Setting the true character to null should clear the value
        builder.setTrueCharacter(null);
        ReadOptions optionsAfterNull = builder.build();
        assertNull("trueChar should be null after setting null", optionsAfterNull.converterOptions.trueChar);
    }
}
