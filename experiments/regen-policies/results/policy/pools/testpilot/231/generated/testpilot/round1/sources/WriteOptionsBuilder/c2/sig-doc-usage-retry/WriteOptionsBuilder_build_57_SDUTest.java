package com.cedarsoftware.io;

import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_build_57_SDUTest {

    @Test
    public void testBuild() throws Exception {
        // Create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // The builder should not be sealed before build()
        // Use the public API (isSealed) if available; otherwise fall back to reflection.
        boolean sealedBefore;
        try {
            // Prefer the public accessor if it exists
            sealedBefore = builder.isSealed();
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            // No public accessor – inspect the private field via reflection
            java.lang.reflect.Field sealedField = findSealedField(builder);
            sealedField.setAccessible(true);
            sealedBefore = (Boolean) sealedField.get(builder);
        }

        assertFalse("Builder must be unsealed before build()", sealedBefore);

        // Build the WriteOptions instance
        Object writeOptions = builder.build();

        // Verify that a non‑null WriteOptions object is returned
        assertNotNull("build() must return a non‑null WriteOptions instance", writeOptions);

        // After build() the builder must be sealed – further configuration attempts should fail
        boolean sealedAfter;
        try {
            sealedAfter = builder.isSealed();
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            java.lang.reflect.Field sealedField = findSealedField(builder);
            sealedField.setAccessible(true);
            sealedAfter = (Boolean) sealedField.get(builder);
        }

        assertTrue("Builder must be sealed after build()", sealedAfter);
    }

    /**
     * Helper that locates the boolean field that represents the sealed state.
     * It searches for a field of type boolean (or Boolean) whose name contains "sealed".
     */
    private static java.lang.reflect.Field findSealedField(WriteOptionsBuilder builder) throws NoSuchFieldException {
        Class<?> cls = builder.getClass();
        while (cls != null) {
            for (java.lang.reflect.Field f : cls.getDeclaredFields()) {
                if ((f.getType() == boolean.class || f.getType() == Boolean.class) &&
                    f.getName().toLowerCase().contains("sealed")) {
                    return f;
                }
            }
            cls = cls.getSuperclass();
        }
        throw new NoSuchFieldException("No sealed field found in WriteOptionsBuilder hierarchy");
    }
}
