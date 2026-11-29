package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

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
        Object readOptions = builder.build(); // the concrete type is com.cedarsoftware.io.ReadOptions

        // Assert that the false character was stored correctly
        try {
            Field falseCharField = readOptions.getClass().getDeclaredField("falseChar");
            falseCharField.setAccessible(true);
            Object actualChar = falseCharField.get(readOptions);
            assertEquals("The false character should be stored in the ReadOptions", expectedChar, actualChar);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access falseChar field on ReadOptions: " + e);
        }
    }
}
