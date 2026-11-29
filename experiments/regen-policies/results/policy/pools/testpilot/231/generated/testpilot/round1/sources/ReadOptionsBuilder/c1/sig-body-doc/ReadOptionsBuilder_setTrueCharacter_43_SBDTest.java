package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link ReadOptionsBuilder#setTrueCharacter(Character)}.
 */
public class ReadOptionsBuilder_setTrueCharacter_43_SBDTest {

    @Test
    public void testSetTrueCharacter() throws Exception {
        // Arrange – create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act – set the true‑character and capture the returned builder for chaining verification
        ReadOptionsBuilder returned = builder.setTrueCharacter('Y');

        // Assert – the method must return the same builder instance (fluent API)
        assertSame("setTrueCharacter should return the same builder for chaining", builder, returned);

        // Build the ReadOptions instance that holds the internal configuration
        ReadOptions options = builder.build();

        // Use reflection to reach the private ConverterOptions.trueChar field
        Field converterField = ReadOptions.class.getDeclaredField("converterOptions");
        converterField.setAccessible(true);
        Object converterOptions = converterField.get(options);

        Field trueCharField = converterOptions.getClass().getDeclaredField("trueChar");
        trueCharField.setAccessible(true);
        Character trueChar = (Character) trueCharField.get(converterOptions);

        // Verify that the true character was correctly stored
        assertEquals("True character should be set to 'Y'", Character.valueOf('Y'), trueChar);
    }
}
