package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link ReadOptionsBuilder#failOnUnknownType(boolean)}.
 */
public class ReadOptionsBuilder_failOnUnknownType_30_SBTest {

    @Test
    public void testFailOnUnknownType() throws Exception {
        // Create a new builder instance
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Set the flag to true and verify internal state
        builder.failOnUnknownType(true);
        boolean flagTrue = getFailOnUnknownTypeFlag(builder);
        assertTrue("failOnUnknownType should be true after calling failOnUnknownType(true)", flagTrue);

        // Set the flag to false and verify internal state
        builder.failOnUnknownType(false);
        boolean flagFalse = getFailOnUnknownTypeFlag(builder);
        assertFalse("failOnUnknownType should be false after calling failOnUnknownType(false)", flagFalse);
    }

    /**
     * Uses reflection to extract the {@code failOnUnknownType} flag from the builder's internal options object.
     *
     * @param builder the {@link ReadOptionsBuilder} instance
     * @return the value of the {@code failOnUnknownType} flag
     * @throws Exception if reflection fails
     */
    private static boolean getFailOnUnknownTypeFlag(ReadOptionsBuilder builder) throws Exception {
        // The builder holds a private field named "options"
        Field optionsField = builder.getClass().getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The options object has a field named "failOnUnknownType"
        Field flagField = options.getClass().getDeclaredField("failOnUnknownType");
        flagField.setAccessible(true);
        return (boolean) flagField.get(options);
    }
}
