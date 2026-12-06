package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_setFalseCharacter_44_SBDTest {

    @Test
    public void testSetFalseCharacter() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Character expectedChar = 'X';

        // Act
        builder.setFalseCharacter(expectedChar);

        // Use reflection to reach the private fields that store the false character
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field converterOptionsField = options.getClass().getDeclaredField("converterOptions");
        converterOptionsField.setAccessible(true);
        Object converterOptions = converterOptionsField.get(options);

        Field falseCharField = converterOptions.getClass().getDeclaredField("falseChar");
        falseCharField.setAccessible(true);
        Object actualChar = falseCharField.get(converterOptions);

        // Assert that the false character was correctly stored
        assertEquals("The false character should be set to the value provided", expectedChar, actualChar);

        // Also verify that setting a null character clears the value
        builder.setFalseCharacter(null);
        Object clearedChar = falseCharField.get(converterOptions);
        assertNull("Setting a null character should result in a null falseChar", clearedChar);
    }
}
