package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class ReadOptionsBuilder_failOnUnknownType_30_SBTest {

    @Test
    public void testFailOnUnknownType() {
        try {
            // Create a new builder instance
            ReadOptionsBuilder builder = new ReadOptionsBuilder();

            // Set the flag to true and verify internal state
            builder.failOnUnknownType(true);
            // Access the private 'options' field inside the builder
            Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
            optionsField.setAccessible(true);
            Object options = optionsField.get(builder);
            // Access the private 'failOnUnknownType' field inside the options object
            Field flagField = options.getClass().getDeclaredField("failOnUnknownType");
            flagField.setAccessible(true);
            boolean flagValue = (boolean) flagField.get(options);
            assertTrue("failOnUnknownType should be true after setting true", flagValue);

            // Set the flag to false and verify internal state again
            builder.failOnUnknownType(false);
            flagValue = (boolean) flagField.get(options);
            assertFalse("failOnUnknownType should be false after setting false", flagValue);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed: " + e.getMessage());
        }
    }
}
