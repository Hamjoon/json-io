package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_setFalseCharacter_43_SBDTest {

    @Test
    public void testSetFalseCharacter() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Character expected = 'X';

        // Act
        builder.setFalseCharacter(expected);
        // Build the ReadOptions instance that the builder creates
        Object readOptions = builder.build();

        // Use reflection to reach the private fields:
        // ReadOptions -> converterOptions -> falseChar
        Field converterOptionsField = readOptions.getClass().getDeclaredField("converterOptions");
        converterOptionsField.setAccessible(true);
        Object converterOptions = converterOptionsField.get(readOptions);

        Field falseCharField = converterOptions.getClass().getDeclaredField("falseChar");
        falseCharField.setAccessible(true);
        Object actual = falseCharField.get(converterOptions);

        // Assert that the character we set is stored correctly
        assertEquals("The false character should be stored unchanged", expected, actual);

        // Also verify that setting a null value works (no NPE, field becomes null)
        builder.setFalseCharacter(null);
        readOptions = builder.build();
        converterOptions = converterOptionsField.get(readOptions);
        actual = falseCharField.get(converterOptions);
        assertNull("The false character should be null after setting null", actual);
    }
}
