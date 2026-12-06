package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the {@code skipNullFields(boolean)} method of {@link WriteOptionsBuilder}.
 * The test verifies that the internal {@code WriteOptions} instance receives the
 * correct value for its {@code skipNullFields} flag.
 */
public class WriteOptionsBuilder_skipNullFields_25_SBTest {

    @Test
    public void testSkipNullFields() throws Exception {
        // Create a builder instance (the default constructor is package‑private,
        // but the test class resides in the same package, so it is accessible).
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // ---- Test setting the flag to true ----
        builder.skipNullFields(true);

        // Access the private 'options' field inside the builder.
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object optionsInstance = optionsField.get(builder);
        assertNotNull("WriteOptions instance should not be null after calling skipNullFields(true)", optionsInstance);

        // Verify that the 'skipNullFields' flag inside WriteOptions is true.
        Field skipFlag = optionsInstance.getClass().getDeclaredField("skipNullFields");
        skipFlag.setAccessible(true);
        boolean flagValue = (boolean) skipFlag.get(optionsInstance);
        assertTrue("skipNullFields flag should be true after calling skipNullFields(true)", flagValue);

        // ---- Test setting the flag to false ----
        builder.skipNullFields(false);
        // Re‑use the same reflected fields; just read the flag again.
        boolean flagValueAfterFalse = (boolean) skipFlag.get(optionsInstance);
        assertFalse("skipNullFields flag should be false after calling skipNullFields(false)", flagValueAfterFalse);
    }
}
