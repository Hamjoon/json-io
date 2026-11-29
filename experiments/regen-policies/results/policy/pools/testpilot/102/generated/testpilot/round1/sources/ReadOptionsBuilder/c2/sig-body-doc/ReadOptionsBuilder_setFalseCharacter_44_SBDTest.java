package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setFalseCharacter_44_SBDTest {

    @Test
    public void testSetFalseCharacter() {
        // Arrange
        char expectedChar = 'F';
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act
        builder.setFalseCharacter(expectedChar);
        ReadOptions options = builder.build();

        // Assert
        assertNotNull("ReadOptions should not be null", options);
        assertNotNull("ConverterOptions inside ReadOptions should not be null", options.converterOptions);
        assertEquals("False character should be set to the provided value",
                Character.valueOf(expectedChar), options.converterOptions.falseChar);
    }
}
