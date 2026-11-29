package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#writeLongsAsStrings(boolean)}.
 */
public class WriteOptionsBuilder_writeLongsAsStrings_23_SBTest {

    @Test
    public void testWriteLongsAsStrings() throws Exception {
        // Create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Verify default (should be false – the default in WriteOptions)
        Boolean defaultValue = (Boolean) getOptionField(builder, "writeLongsAsStrings");
        assertNotNull("Default value should not be null", defaultValue);
        assertFalse("Default writeLongsAsStrings should be false", defaultValue);

        // Set to true and verify the internal option is updated
        WriteOptionsBuilder returned = builder.writeLongsAsStrings(true);
        assertSame("Method should return the same builder instance", builder, returned);
        Boolean afterTrue = (Boolean) getOptionField(builder, "writeLongsAsStrings");
        assertTrue("writeLongsAsStrings should be true after setting true", afterTrue);

        // Set back to false and verify again
        builder.writeLongsAsStrings(false);
        Boolean afterFalse = (Boolean) getOptionField(builder, "writeLongsAsStrings");
        assertFalse("writeLongsAsStrings should be false after setting false", afterFalse);
    }

    /**
     * Uses reflection to obtain the value of the private {@code writeLongsAsStrings}
     * field inside the {@code WriteOptions} instance held by the builder.
     *
     * @param builder the WriteOptionsBuilder instance
     * @param fieldName the name of the field inside WriteOptions to read
     * @return the value of the requested field
     * @throws Exception if reflection fails
     */
    private Object getOptionField(WriteOptionsBuilder builder, String fieldName) throws Exception {
        // The builder holds a private field named "options" of type WriteOptions
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Now read the requested field from the WriteOptions instance
        Field targetField = options.getClass().getDeclaredField(fieldName);
        targetField.setAccessible(true);
        return targetField.get(options);
    }
}
