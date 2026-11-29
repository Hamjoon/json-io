package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link ReadOptionsBuilder#setTrueCharacter(Character)}.
 */
public class ReadOptionsBuilder_setTrueCharacter_43_SBTest {

    @Test
    public void testSetTrueCharacter() throws Exception {
        // Create a new builder and set a non‑null true character.
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.setTrueCharacter('Y');

        // The method must return the same builder instance (fluent API).
        assertSame("setTrueCharacter should return the same builder", builder, returned);

        // Verify that the internal trueChar field was set correctly.
        assertEquals("trueChar should be set to 'Y'", Character.valueOf('Y'), getTrueCharFromBuilder(builder));

        // Now set the true character to null and verify that the field is cleared.
        builder.setTrueCharacter(null);
        assertNull("trueChar should be null after setting null", getTrueCharFromBuilder(builder));
    }

    /**
     * Uses reflection to extract the {@code trueChar} value from the builder's internal state.
     *
     * @param builder the ReadOptionsBuilder instance
     * @return the Character stored as trueChar (may be null)
     * @throws Exception if reflection fails
     */
    private static Character getTrueCharFromBuilder(ReadOptionsBuilder builder) throws Exception {
        // ReadOptionsBuilder has a private field named "options"
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The options object has a private field named "converterOptions"
        Field converterField = options.getClass().getDeclaredField("converterOptions");
        converterField.setAccessible(true);
        Object converterOptions = converterField.get(options);

        // The converterOptions object has a private field named "trueChar"
        Field trueCharField = converterOptions.getClass().getDeclaredField("trueChar");
        trueCharField.setAccessible(true);
        return (Character) trueCharField.get(converterOptions);
    }
}
