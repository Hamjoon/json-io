package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setFalseCharacter_43_SDTest {

    @Test
    public void testSetFalseCharacter() {
        // Arrange: create a builder and a test character
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Character testChar = 'X';

        // Act: set the false character and build the options
        builder.setFalseCharacter(testChar);
        ReadOptions options = builder.build();

        // Assert: the built options should return the same character
        assertEquals("The false character should be the one that was set",
                     testChar, options.getFalseChar());

        // Additional check: setting the false character to null should be reflected as null
        builder.setFalseCharacter(null);
        ReadOptions optionsWithNull = builder.build();
        assertNull("The false character should be null after setting null",
                   optionsWithNull.getFalseChar());
    }
}
