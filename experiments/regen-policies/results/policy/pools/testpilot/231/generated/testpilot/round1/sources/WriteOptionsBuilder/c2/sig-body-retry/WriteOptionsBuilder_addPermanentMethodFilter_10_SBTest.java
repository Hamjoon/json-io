package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentMethodFilter_10_SBTest {

    @Test
    public void testAddPermanentMethodFilter() throws Exception {
        // Arrange – create a simple MethodFilter that only accepts the "toString" method.
        // The MethodFilter interface in json‑io expects two parameters: the Method and the
        // target instance (or null when the target is not relevant).  We ignore the target
        // because the filter decision is based solely on the method name.
        MethodFilter filter = (method, target) -> "toString".equals(method.getName());

        // Act – add the filter permanently.
        WriteOptionsBuilder.addPermanentMethodFilter("myTestFilter", filter);

        // Use reflection to obtain the private static BASE_METHOD_FILTERS map.
        java.lang.reflect.Field field = WriteOptionsBuilder.class.getDeclaredField("BASE_METHOD_FILTERS");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> baseMethodFilters = (Map<String, MethodFilter>) field.get(null);

        // Assert – the map now contains the entry we added.
        assertTrue("BASE_METHOD_FILTERS should contain the new key", baseMethodFilters.containsKey("myTestFilter"));
        assertSame("The stored filter should be the same instance that was added",
                filter, baseMethodFilters.get("myTestFilter"));

        // Further assert – the filter behaves as expected.
        Method toStringMethod = Object.class.getMethod("toString");
        Method hashCodeMethod = Object.class.getMethod("hashCode");

        MethodFilter retrieved = baseMethodFilters.get("myTestFilter");
        assertTrue("Filter should accept toString method", retrieved.accept(toStringMethod, null));
        assertFalse("Filter should reject hashCode method", retrieved.accept(hashCodeMethod, null));

        // Clean‑up – remove the test entry so it does not affect other tests.
        baseMethodFilters.remove("myTestFilter");
    }
}
