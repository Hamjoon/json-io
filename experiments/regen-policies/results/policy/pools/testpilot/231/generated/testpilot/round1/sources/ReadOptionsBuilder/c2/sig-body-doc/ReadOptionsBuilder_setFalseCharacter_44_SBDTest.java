package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link ReadOptionsBuilder#setFalseCharacter(Character)}.
 */
public class ReadOptionsBuilder_setFalseCharacter_44_SBDTest {

    @Test
    public void testSetFalseCharacter() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Character expected = 'X';

        // Act
        ReadOptionsBuilder returned = builder.setFalseCharacter(expected);
        ReadOptions options = builder.build();   // obtain the built options

        // Assert – the builder should be returned for chaining
        assertSame("setFalseCharacter should return the same builder instance", builder, returned);

        // Use reflection to reach the private ConverterOptions.falseChar field
        Field converterOptionsField = ReadOptions.class.getDeclaredField("converterOptions");
        converterOptionsField.setAccessible(true);
        Object converterOptions = converterOptionsField.get(options);

        Field falseCharField = converterOptions.getClass().getDeclaredField("falseChar");
        falseCharField.setAccessible(true);
        Character actual = (Character) falseCharField.get(converterOptions);

        assertEquals("The false character should be stored correctly", expected, actual);
    }
}
