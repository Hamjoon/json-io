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
        // First, verify that a non‑null character is stored correctly.
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.setTrueCharacter('Y');

        // Reach into the private state of the builder to obtain the trueChar value.
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field converterField = options.getClass().getDeclaredField("converterOptions");
        converterField.setAccessible(true);
        Object converter = converterField.get(options);

        Field trueCharField = converter.getClass().getDeclaredField("trueChar");
        trueCharField.setAccessible(true);
        Object trueChar = trueCharField.get(converter);

        assertEquals("The true character should be set to 'Y'", Character.valueOf('Y'), trueChar);

        // Now verify that passing null clears the trueChar field.
        builder = new ReadOptionsBuilder();
        builder.setTrueCharacter(null);

        options = optionsField.get(builder);
        converter = converterField.get(options);
        trueChar = trueCharField.get(converter);

        assertNull("The true character should be null after setting null", trueChar);
    }
}
