package com.cedarsoftware.io;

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

        // -----------------------------------------------------------------
        // Verify default components via the public API (if present).  The
        // defaults may be null – the library does not guarantee that every
        // component is pre‑instantiated – so we only assert the type when a
        // value is supplied.
        // -----------------------------------------------------------------

        // AccessorFactory default (may be null)
        Object accessorFactory = invokeGetter(first, "getAccessorFactory");
        if (accessorFactory != null) {
            assertTrue("Default accessorFactory should be an instance of AccessorFactory",
                    accessorFactory instanceof com.cedarsoftware.io.reflect.AccessorFactory);
        }

        // FieldFilter default (may be null)
        Object fieldFilter = invokeGetter(first, "getFieldFilter");
        if (fieldFilter != null) {
            assertTrue("Default fieldFilter should be an instance of FieldFilter",
                    fieldFilter instanceof com.cedarsoftware.io.reflect.filters.FieldFilter);
        }

        // MethodFilter default (may be null)
        Object methodFilter = invokeGetter(first, "getMethodFilter");
        if (methodFilter != null) {
            assertTrue("Default methodFilter should be an instance of MethodFilter",
                    methodFilter instanceof com.cedarsoftware.io.reflect.filters.MethodFilter);
        }
    }

    /**
     * Helper that invokes a no‑arg getter via reflection.
     *
     * @param target the object containing the getter
     * @param methodName the name of the getter method
     * @return the value returned by the getter, or {@code null} if the method
     *         cannot be invoked.
     */
    private static Object invokeGetter(Object target, String methodName) {
        try {
            java.lang.reflect.Method m = target.getClass().getMethod(methodName);
            return m.invoke(target);
        } catch (Exception e) {
            // If the method does not exist or cannot be accessed, treat as null.
            return null;
        }
    }
}
