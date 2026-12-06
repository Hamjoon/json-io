package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_getDefaultWriteOptions_1_SBTest {

    @Test
    public void testGetDefaultWriteOptions() {
        // Obtain the default write options twice
        WriteOptions first = WriteOptionsBuilder.getDefaultWriteOptions();
        WriteOptions second = WriteOptionsBuilder.getDefaultWriteOptions();

        // The returned object should never be null
        assertNotNull("Default WriteOptions should not be null", first);
        assertNotNull("Default WriteOptions should not be null on second call", second);

        // The default instance should be a singleton – both calls return the same reference
        assertSame("getDefaultWriteOptions should return the same instance on each call", first, second);

        // Verify a few expected default properties (if getters are present)
        // These checks are defensive – they will simply confirm that the defaults are non‑null
        // and of the expected type. If the API changes, the test will still compile
        // because we only use reflection to avoid compile‑time coupling to specific getters.

        // AccessorFactory default
        Object accessorFactory = getPrivateField(first, "accessorFactory");
        assertNotNull("Default accessorFactory should be set", accessorFactory);
        assertTrue("Default accessorFactory should be an instance of AccessorFactory",
                accessorFactory instanceof com.cedarsoftware.io.reflect.AccessorFactory);

        // FieldFilter default
        Object fieldFilter = getPrivateField(first, "fieldFilter");
        assertNotNull("Default fieldFilter should be set", fieldFilter);
        assertTrue("Default fieldFilter should be an instance of FieldFilter",
                fieldFilter instanceof com.cedarsoftware.io.reflect.filters.FieldFilter);

        // MethodFilter default
        Object methodFilter = getPrivateField(first, "methodFilter");
        assertNotNull("Default methodFilter should be set", methodFilter);
        assertTrue("Default methodFilter should be an instance of MethodFilter",
                methodFilter instanceof com.cedarsoftware.io.reflect.filters.MethodFilter);
    }

    /**
     * Utility method to read a private field via reflection.
     *
     * @param target the object from which to read the field
     * @param name   the name of the private field
     * @return the field value, or null if the field cannot be accessed
     */
    private static Object getPrivateField(Object target, String name) {
        try {
            java.lang.reflect.Field field = target.getClass().getDeclaredField(name);
            field.setAccessible(true);
            return field.get(target);
        } catch (Exception e) {
            // If the field does not exist or cannot be accessed, return null.
            return null;
        }
    }
}
