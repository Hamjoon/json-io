package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class ReadOptionsBuilder_setTrueCharacter_43_SBTest {

    @Test
    public void testSetTrueCharacter() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: set the true character and capture the returned builder (fluent API)
        ReadOptionsBuilder returned = builder.setTrueCharacter('Y');

        // Assert: the method returns the same builder instance (fluent)
        assertSame("setTrueCharacter should return the same builder instance", builder, returned);

        // Use reflection to inspect the internal state that the builder mutated
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field converterOptionsField = options.getClass().getDeclaredField("converterOptions");
        converterOptionsField.setAccessible(true);
        Object converterOptions = converterOptionsField.get(options);

        Field trueCharField = converterOptions.getClass().getDeclaredField("trueChar");
        trueCharField.setAccessible(true);
        Object trueChar = trueCharField.get(converterOptions);

        // Verify that the true character was correctly stored
        assertEquals("True character should be set to 'Y'", Character.valueOf('Y'), trueChar);
    }
}
