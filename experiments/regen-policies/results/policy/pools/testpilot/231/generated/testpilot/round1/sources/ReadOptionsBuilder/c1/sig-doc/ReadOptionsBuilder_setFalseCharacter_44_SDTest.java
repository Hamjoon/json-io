package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setFalseCharacter_44_SDTest {

    @Test
    public void testSetFalseCharacter() {
        // Create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // By default the false character should be null
        assertNull("Default false character must be null", builder.build().getFalseCharacter());

        // Set a specific character and verify the builder returns itself (fluent API)
        Character expected = 'F';
        ReadOptionsBuilder returned = builder.setFalseCharacter(expected);
        assertSame("setFalseCharacter should return the same builder instance for chaining", builder, returned);

        // Build the options and verify the character was stored correctly
        ReadOptions options = builder.build();
        assertEquals("The false character should match the value set via the builder", expected, options.getFalseCharacter());

        // Setting the false character to null should clear the value
        builder.setFalseCharacter(null);
        assertNull("After setting null, the false character must be cleared", builder.build().getFalseCharacter());
    }
}
