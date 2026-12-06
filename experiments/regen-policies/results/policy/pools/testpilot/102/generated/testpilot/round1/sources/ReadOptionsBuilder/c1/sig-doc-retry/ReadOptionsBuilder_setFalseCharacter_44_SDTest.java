package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setFalseCharacter_44_SDTest {

    @Test
    public void testSetFalseCharacter() {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Character expectedChar = 'Z';

        // Act
        ReadOptionsBuilder returnedBuilder = builder.setFalseCharacter(expectedChar);
        // Verify that the builder returns itself for fluent chaining
        assertSame("setFalseCharacter should return the same builder instance", builder, returnedBuilder);

        // Build the ReadOptions instance
        ReadOptions readOptions = builder.build();

        // Assert that the false character was stored correctly via the public accessor
        assertEquals("The false character should be stored in the ReadOptions",
                     expectedChar.charValue(),
                     readOptions.getFalseChar());
    }
}
