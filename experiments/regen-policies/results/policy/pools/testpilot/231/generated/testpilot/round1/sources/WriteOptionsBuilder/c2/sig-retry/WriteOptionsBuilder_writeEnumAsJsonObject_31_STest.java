package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;

/**
 * Tests for the {@link WriteOptionsBuilder#writeEnumAsJsonObject(boolean)} fluent API.
 * The test does not rely on a specific getter name in {@link WriteOptions};
 * it uses reflection to obtain the flag value, trying common accessor names.
 */
public class WriteOptionsBuilder_writeEnumAsJsonObject_31_STest {

    /**
     * Retrieves the value of the {@code writeEnumAsJsonObject} flag from a {@link WriteOptions}
     * instance using reflection. It first tries an {@code isXxx()} method, then a {@code getXxx()}
     * method, and finally falls back to direct field access.
     *
     * @param opts the {@link WriteOptions} instance
     * @return the flag value
     */
    private static boolean getWriteEnumAsJsonObjectFlag(WriteOptions opts) {
        // Try "isWriteEnumAsJsonObject"
        try {
            Method m = opts.getClass().getMethod("isWriteEnumAsJsonObject");
            return (Boolean) m.invoke(opts);
        } catch (NoSuchMethodException ignored) {
            // continue
        } catch (Exception e) {
            throw new AssertionError("Failed to invoke isWriteEnumAsJsonObject()", e);
        }

        // Try "getWriteEnumAsJsonObject"
        try {
            Method m = opts.getClass().getMethod("getWriteEnumAsJsonObject");
            return (Boolean) m.invoke(opts);
        } catch (NoSuchMethodException ignored) {
            // continue
        } catch (Exception e) {
            throw new AssertionError("Failed to invoke getWriteEnumAsJsonObject()", e);
        }

        // Direct field access as a last resort
        try {
            java.lang.reflect.Field f = opts.getClass().getDeclaredField("writeEnumAsJsonObject");
            f.setAccessible(true);
            return f.getBoolean(opts);
        } catch (Exception e) {
            throw new AssertionError("Unable to read writeEnumAsJsonObject flag from WriteOptions", e);
        }
    }

    @Test
    public void testWriteEnumAsJsonObject() {
        // --- true case -------------------------------------------------------
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // Verify fluent API returns the same builder instance
        WriteOptionsBuilder returned = builder.writeEnumAsJsonObject(true);
        assertSame("writeEnumAsJsonObject should return the same builder for chaining", builder, returned);

        WriteOptions optsTrue = builder.build();
        boolean flagTrue = getWriteEnumAsJsonObjectFlag(optsTrue);
        assertTrue("writeEnumAsJsonObject(true) should result in flag true", flagTrue);

        // --- false case ------------------------------------------------------
        WriteOptionsBuilder builder2 = new WriteOptionsBuilder();
        builder2.writeEnumAsJsonObject(false);
        WriteOptions optsFalse = builder2.build();

        boolean flagFalse = getWriteEnumAsJsonObjectFlag(optsFalse);
        assertFalse("writeEnumAsJsonObject(false) should result in flag false", flagFalse);
    }
}
