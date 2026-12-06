package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link ReadOptionsBuilder#setFalseCharacter(Character)}.
 */
public class ReadOptionsBuilder_setFalseCharacter_44_SBTest {

    @Test
    public void testSetFalseCharacter() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Character expected = '✗';

        // Act
        builder.setFalseCharacter(expected);

        // Use reflection to reach the private fields inside the builder
        // 1. Get the 'options' field from the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object optionsObj = optionsField.get(builder);

        // 2. Get the 'converterOptions' field from the options object
        Field converterOptionsField = optionsObj.getClass().getDeclaredField("converterOptions");
        converterOptionsField.setAccessible(true);
        Object converterOptionsObj = converterOptionsField.get(optionsObj);

        // 3. Get the 'falseChar' field from the converterOptions object
        Field falseCharField = converterOptionsObj.getClass().getDeclaredField("falseChar");
        falseCharField.setAccessible(true);
        Character actual = (Character) falseCharField.get(converterOptionsObj);

        // Assert
        assertEquals("The false character should be stored correctly", expected, actual);
    }
}
