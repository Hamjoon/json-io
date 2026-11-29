package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setFalseCharacter_43_SDTest {

    @Test
    public void testSetFalseCharacter() {
        // Create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Verify that the method returns the same builder instance (fluent API)
        ReadOptionsBuilder returned = builder.setFalseCharacter('X');
        assertSame("setFalseCharacter should return the same builder for chaining", builder, returned);

        // Build the options and verify the false character is stored correctly
        ReadOptions options = builder.build();
        assertEquals("The false character should be set to the supplied value",
                Character.valueOf('X'), options.getFalseCharacter());

        // Change the false character to a different value and verify the update
        builder.setFalseCharacter('Z');
        options = builder.build();
        assertEquals("The false character should reflect the most recent value",
                Character.valueOf('Z'), options.getFalseCharacter());

        // Setting the false character to null should result in a null value in the options
        builder.setFalseCharacter(null);
        options = builder.build();
        assertNull("A null false character should be reflected as null in the built options",
                options.getFalseCharacter());
    }
}
