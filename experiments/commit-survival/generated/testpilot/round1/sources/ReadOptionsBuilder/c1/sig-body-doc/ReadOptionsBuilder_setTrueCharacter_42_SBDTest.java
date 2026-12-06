package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link ReadOptionsBuilder#setTrueCharacter(Character)}.
 */
public class ReadOptionsBuilder_setTrueCharacter_42_SBDTest {

    @Test
    public void testSetTrueCharacter() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Character expected = 'Y';

        // Act
        builder.setTrueCharacter(expected);
        // The builder creates a ReadOptions (or Options) instance via build()
        Object readOptions = builder.build();

        // Use reflection to reach the private fields where the value is stored
        Field converterOptionsField = readOptions.getClass().getDeclaredField("converterOptions");
        converterOptionsField.setAccessible(true);
        Object converterOptions = converterOptionsField.get(readOptions);

        Field trueCharField = converterOptions.getClass().getDeclaredField("trueChar");
        trueCharField.setAccessible(true);
        Object actual = trueCharField.get(converterOptions);

        // Assert that the true character was stored correctly
        assertEquals("The true character should be set to the value supplied to the builder",
                     expected, actual);

        // Also verify that setting a null value clears the character
        builder.setTrueCharacter(null);
        readOptions = builder.build();
        converterOptions = converterOptionsField.get(readOptions);
        actual = trueCharField.get(converterOptions);
        assertNull("Setting a null true character should result in a null value", actual);
    }
}
