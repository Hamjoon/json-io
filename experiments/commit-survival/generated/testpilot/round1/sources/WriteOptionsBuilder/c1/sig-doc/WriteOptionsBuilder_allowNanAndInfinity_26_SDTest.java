package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@link WriteOptionsBuilder#allowNanAndInfinity(boolean)} method.
 */
public class WriteOptionsBuilder_allowNanAndInfinity_26_SDTest {

    @Test
    public void testAllowNanAndInfinity() throws Exception {
        // ----- test that enabling the flag stores the value correctly -----
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        WriteOptions optionsTrue = builderTrue.allowNanAndInfinity(true).build();

        // Try the public accessor first (if it exists)
        try {
            assertTrue("allowNanAndInfinity should be true", optionsTrue.isAllowNanAndInfinity());
        } catch (NoSuchMethodError | NoSuchMethodException ignored) {
            // Fall back to reflection if the accessor is not present
            assertEquals("allowNanAndInfinity should be true (reflected)",
                    Boolean.TRUE, getPrivateField(optionsTrue, "allowNanAndInfinity"));
        }

        // ----- test that disabling the flag stores the value correctly -----
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        WriteOptions optionsFalse = builderFalse.allowNanAndInfinity(false).build();

        try {
            assertFalse("allowNanAndInfinity should be false", optionsFalse.isAllowNanAndInfinity());
        } catch (NoSuchMethodError | NoSuchMethodException ignored) {
            assertEquals("allowNanAndInfinity should be false (reflected)",
                    Boolean.FALSE, getPrivateField(optionsFalse, "allowNanAndInfinity"));
        }
    }

    /**
     * Utility to read a private field via reflection.
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
