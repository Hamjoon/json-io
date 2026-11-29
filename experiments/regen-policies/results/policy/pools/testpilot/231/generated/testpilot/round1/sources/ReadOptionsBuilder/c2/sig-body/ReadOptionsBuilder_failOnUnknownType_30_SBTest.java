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

        // Set the flag to true and verify the internal state
        builder.failOnUnknownType(true);
        boolean flagTrue = getFailOnUnknownTypeFlag(builder);
        assertTrue("failOnUnknownType should be true after setting true", flagTrue);

        // Set the flag to false and verify the internal state again
        builder.failOnUnknownType(false);
        boolean flagFalse = getFailOnUnknownTypeFlag(builder);
        assertFalse("failOnUnknownType should be false after setting false", flagFalse);
    }

    /**
     * Uses reflection to read the private {@code options.failOnUnknownType} field from the builder.
     *
     * @param builder the {@link ReadOptionsBuilder} instance
     * @return the value of {@code failOnUnknownType}
     * @throws Exception if reflection fails
     */
    private static boolean getFailOnUnknownTypeFlag(ReadOptionsBuilder builder) throws Exception {
        // The builder holds a private field named "options" of type ReadOptions
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside ReadOptions there is a boolean field named "failOnUnknownType"
        Field flagField = options.getClass().getDeclaredField("failOnUnknownType");
        flagField.setAccessible(true);
        return flagField.getBoolean(options);
    }
}
