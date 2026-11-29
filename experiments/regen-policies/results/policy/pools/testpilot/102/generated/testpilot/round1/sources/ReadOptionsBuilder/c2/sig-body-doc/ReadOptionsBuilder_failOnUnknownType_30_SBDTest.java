package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link ReadOptionsBuilder#failOnUnknownType(boolean)}.
 */
public class ReadOptionsBuilder_failOnUnknownType_30_SBDTest {

    @Test
    public void testFailOnUnknownType() throws Exception {
        // Create a new builder instance
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Set the flag to true and verify the internal state
        builder.failOnUnknownType(true);
        boolean flagTrue = getFailOnUnknownTypeFlag(builder);
        assertTrue("failOnUnknownType should be true after calling failOnUnknownType(true)", flagTrue);

        // Set the flag to false and verify the internal state
        builder.failOnUnknownType(false);
        boolean flagFalse = getFailOnUnknownTypeFlag(builder);
        assertFalse("failOnUnknownType should be false after calling failOnUnknownType(false)", flagFalse);
    }

    /**
     * Uses reflection to extract the private {@code failOnUnknownType} flag from the builder's
     * internal {@code options} object.
     *
     * @param builder the ReadOptionsBuilder instance
     * @return the value of the {@code failOnUnknownType} flag
     * @throws Exception if reflection fails
     */
    private static boolean getFailOnUnknownTypeFlag(ReadOptionsBuilder builder) throws Exception {
        // The builder holds a private field named "options"
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The options object has a private boolean field named "failOnUnknownType"
        Field flagField = options.getClass().getDeclaredField("failOnUnknownType");
        flagField.setAccessible(true);
        return flagField.getBoolean(options);
    }
}
