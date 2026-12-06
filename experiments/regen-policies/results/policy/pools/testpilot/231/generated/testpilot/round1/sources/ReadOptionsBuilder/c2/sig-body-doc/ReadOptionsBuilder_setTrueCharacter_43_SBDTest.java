package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link ReadOptionsBuilder#setTrueCharacter(Character)}.
 */
public class ReadOptionsBuilder_setTrueCharacter_43_SBDTest {

    @Test
    public void testSetTrueCharacter() throws Exception {
        // Arrange: create a new builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: set the true character to a non‑default value
        Character expected = 'Y';
        builder.setTrueCharacter(expected);

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The options object contains a 'converterOptions' field
        Field converterOptionsField = options.getClass().getDeclaredField("converterOptions");
        converterOptionsField.setAccessible(true);
        Object converterOptions = converterOptionsField.get(options);

        // Finally, the converterOptions object holds the 'trueChar' field we set
        Field trueCharField = converterOptions.getClass().getDeclaredField("trueChar");
        trueCharField.setAccessible(true);
        Character actual = (Character) trueCharField.get(converterOptions);

        // Assert: the true character stored in the options matches what we set
        assertEquals("The true character should be stored correctly", expected, actual);
    }
}
