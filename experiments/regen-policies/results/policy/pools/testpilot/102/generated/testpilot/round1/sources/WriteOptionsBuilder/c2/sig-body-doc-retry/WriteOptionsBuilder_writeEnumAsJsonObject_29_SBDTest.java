package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeEnumAsJsonObject_29_SBDTest {

    /**
     * Helper to retrieve a private field value via reflection.
     */
    private static <T> T getPrivateField(Object target, String name, Class<T> type) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return type.cast(f.get(target));
    }

    /**
     * Helper to retrieve a static private field value via reflection.
     */
    private static <T> T getStaticPrivateField(Class<?> clazz, String name, Class<T> type) throws Exception {
        Field f = clazz.getDeclaredField(name);
        f.setAccessible(true);
        return type.cast(f.get(null));
    }

    @Test
    public void testWriteEnumAsJsonObject() throws Exception {
        // Create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // -----------------------------------------------------------------
        // First call with true
        // -----------------------------------------------------------------
        builder.writeEnumAsJsonObject(true);

        // Access the private WriteOptions instance held by the builder
        WriteOptions optsTrue = getPrivateField(builder, "options", WriteOptions.class);

        // Access the private fields inside WriteOptions
        Object enumWriterTrue = getPrivateField(optsTrue, "enumWriter", Object.class);
        boolean enumPublicFieldsOnlyTrue = getPrivateField(optsTrue, "enumPublicFieldsOnly", boolean.class);

        // The library uses DefaultWriteOptions.nullWriter as a sentinel.
        // If that field exists we compare against it; otherwise we expect null.
        Object expectedNullWriter;
        try {
            expectedNullWriter = getStaticPrivateField(DefaultWriteOptions.class, "nullWriter", Object.class);
        } catch (NoSuchFieldException e) {
            // Fallback – the sentinel is simply null
            expectedNullWriter = null;
        }

        assertSame("enumWriter should be set to DefaultWriteOptions.nullWriter (or null)",
                expectedNullWriter, enumWriterTrue);
        assertTrue("enumPublicFieldsOnly should be true after writeEnumAsJsonObject(true)",
                enumPublicFieldsOnlyTrue);

        // -----------------------------------------------------------------
        // Second call with false
        // -----------------------------------------------------------------
        builder.writeEnumAsJsonObject(false);
        WriteOptions optsFalse = getPrivateField(builder, "options", WriteOptions.class);

        Object enumWriterFalse = getPrivateField(optsFalse, "enumWriter", Object.class);
        boolean enumPublicFieldsOnlyFalse = getPrivateField(optsFalse, "enumPublicFieldsOnly", boolean.class);

        assertSame("enumWriter should still be DefaultWriteOptions.nullWriter (or null) after false call",
                expectedNullWriter, enumWriterFalse);
        assertFalse("enumPublicFieldsOnly should be false after writeEnumAsJsonObject(false)",
                enumPublicFieldsOnlyFalse);
    }
}
