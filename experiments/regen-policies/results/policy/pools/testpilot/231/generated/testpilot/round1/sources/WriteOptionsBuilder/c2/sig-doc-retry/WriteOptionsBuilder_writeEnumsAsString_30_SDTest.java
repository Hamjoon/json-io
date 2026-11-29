package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.assertTrue;

/**
 * Tests the {@code writeEnumsAsString()} option on {@link WriteOptionsBuilder}.
 */
public class WriteOptionsBuilder_writeEnumsAsString_30_SDTest {

    @Test
    public void testWriteEnumsAsString() throws Exception {
        // Build a WriteOptions instance with the enum‑as‑string option explicitly enabled
        WriteOptionsBuilder builder = new WriteOptionsBuilder(); // use constructor instead of a missing builder() method
        builder.writeEnumsAsString();               // the method under test
        Object writeOptions = builder.build();      // the resulting immutable options object

        // Verify that the resulting options indicate that enums will be written as strings.
        // The WriteOptions class does not expose a public accessor for this flag, so we
        // use reflection to read either a getter method or the backing field.
        boolean enumAsString = readEnumAsStringFlag(writeOptions);
        assertTrue("writeEnumsAsString() should cause enums to be written as strings", enumAsString);
    }

    /**
     * Reads the internal flag that indicates whether enums are written as strings.
     * Tries a public getter first; if none exists, falls back to a private field.
     *
     * @param writeOptions the WriteOptions instance produced by the builder
     * @return true if enums are configured to be written as strings
     * @throws Exception if reflection fails
     */
    private static boolean readEnumAsStringFlag(Object writeOptions) throws Exception {
        // Preferred: a public getter named isWriteEnumsAsString()
        try {
            Method getter = writeOptions.getClass().getMethod("isWriteEnumsAsString");
            return (Boolean) getter.invoke(writeOptions);
        } catch (NoSuchMethodException ignored) {
            // No public getter – look for a private field (commonly named enumAsString)
        }

        // Fallback: a private boolean field (most likely called enumAsString)
        Field field = writeOptions.getClass().getDeclaredField("enumAsString");
        field.setAccessible(true);
        return (Boolean) field.get(writeOptions);
    }
}
