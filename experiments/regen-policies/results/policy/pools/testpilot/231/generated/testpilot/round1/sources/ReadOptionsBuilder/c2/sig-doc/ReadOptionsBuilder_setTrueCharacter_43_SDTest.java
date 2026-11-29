package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link ReadOptionsBuilder#setTrueCharacter(Character)}.
 */
public class ReadOptionsBuilder_setTrueCharacter_43_SDTest {

    @Test
    public void testSetTrueCharacter() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Character expected = 'X';

        // Act
        ReadOptionsBuilder returned = builder.setTrueCharacter(expected);
        // Verify fluent API returns the same builder instance
        assertSame("setTrueCharacter should return the same builder for chaining", builder, returned);

        // Build the ReadOptions instance
        Object readOptions = builder.build(); // the concrete type is com.cedarsoftware.io.ReadOptions

        // Use reflection to obtain the internal true‑character field.
        // The field name in the library is "trueChar". If it changes, fall back to "trueCharacter".
        Field trueCharField;
        try {
            trueCharField = readOptions.getClass().getDeclaredField("trueChar");
        } catch (NoSuchFieldException e) {
            trueCharField = readOptions.getClass().getDeclaredField("trueCharacter");
        }
        trueCharField.setAccessible(true);
        Object actual = trueCharField.get(readOptions);

        // Assert that the true‑character was set correctly.
        // The field may be a primitive char or a Character wrapper.
        if (actual instanceof Character) {
            assertEquals("The true character should match the value set via the builder", expected, actual);
        } else if (actual instanceof java.lang.Character) {
            assertEquals("The true character should match the value set via the builder", expected, actual);
        } else if (actual instanceof java.lang.Byte || actual instanceof java.lang.Short || actual instanceof java.lang.Integer) {
            // In case the field is a primitive char stored as its numeric value
            assertEquals("The true character should match the value set via the builder",
                    (int) expected.charValue(), ((Number) actual).intValue());
        } else {
            fail("Unexpected type for true character field: " + actual);
        }
    }
}
