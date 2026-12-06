package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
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

        // Assert: the falseChar field inside the converter options must match the value we set
        assertNotNull("ReadOptions should not be null", readOptions);
        assertNotNull("ConverterOptions should not be null", readOptions.converterOptions);
        assertEquals("False character was not set correctly",
                     expectedFalseChar,
                     readOptions.converterOptions.falseChar);
    }
}
