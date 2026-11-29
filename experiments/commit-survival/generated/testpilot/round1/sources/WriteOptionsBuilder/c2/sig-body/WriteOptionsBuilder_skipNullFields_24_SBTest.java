package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#skipNullFields(boolean)}.
 */
public class WriteOptionsBuilder_skipNullFields_24_SBTest {

    /**
     * Verifies that the {@code skipNullFields} flag is correctly stored in the
     * underlying {@code WriteOptions} instance when the builder method is invoked.
     */
    @Test
    public void testSkipNullFields() throws Exception {
        // --- true case -------------------------------------------------------
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        builderTrue.skipNullFields(true);

        // Access the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object writeOptionsTrue = optionsField.get(builderTrue);

        // Access the private 'skipNullFields' flag inside the WriteOptions instance
        Field skipFlagField = writeOptionsTrue.getClass().getDeclaredField("skipNullFields");
        skipFlagField.setAccessible(true);
        boolean flagTrue = (boolean) skipFlagField.get(writeOptionsTrue);

        assertTrue("skipNullFields should be true after calling skipNullFields(true)", flagTrue);

        // --- false case ------------------------------------------------------
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        builderFalse.skipNullFields(false);

        Object writeOptionsFalse = optionsField.get(builderFalse);
        boolean flagFalse = (boolean) skipFlagField.get(writeOptionsFalse);

        assertFalse("skipNullFields should be false after calling skipNullFields(false)", flagFalse);
    }
}
