package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.UUID;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNamedMethodFilter_12_SBTest {

    @Test
    public void testAddPermanentNamedMethodFilter() throws Exception {
        // -----------------------------------------------------------------
        // Obtain the internal BASE_METHOD_FILTERS map via reflection.
        // -----------------------------------------------------------------
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_METHOD_FILTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> baseMethodFilters = (Map<String, MethodFilter>) mapField.get(null);

        // -----------------------------------------------------------------
        // Use a unique key to avoid colliding with any existing entries.
        // -----------------------------------------------------------------
        String uniqueKey = "testFilter-" + UUID.randomUUID();

        // Ensure the key is not present before the call.
        assertFalse("Pre‑condition failed: map already contains the test key", baseMethodFilters.containsKey(uniqueKey));

        // -----------------------------------------------------------------
        // Invoke the method under test.
        // -----------------------------------------------------------------
        WriteOptionsBuilder.addPermanentNamedMethodFilter(uniqueKey, Integer.class, "intValue");

        // -----------------------------------------------------------------
        // Verify that the filter was added correctly.
        // -----------------------------------------------------------------
        assertTrue("Filter was not added to BASE_METHOD_FILTERS", baseMethodFilters.containsKey(uniqueKey));

        MethodFilter filter = baseMethodFilters.get(uniqueKey);
        assertNotNull("Retrieved filter is null", filter);
        assertTrue("Filter is not an instance of NamedMethodFilter", filter instanceof NamedMethodFilter);

        // -----------------------------------------------------------------
        // Inspect the NamedMethodFilter's internal state.
        // -----------------------------------------------------------------
        NamedMethodFilter namedFilter = (NamedMethodFilter) filter;

        // The fields in NamedMethodFilter are private; use reflection to read them.
        Field clazzField = NamedMethodFilter.class.getDeclaredField("clazz");
        clazzField.setAccessible(true);
        Class<?> storedClass = (Class<?>) clazzField.get(namedFilter);
        assertEquals("Stored class does not match", Integer.class, storedClass);

        Field methodNameField = NamedMethodFilter.class.getDeclaredField("methodName");
        methodNameField.setAccessible(true);
        String storedMethodName = (String) methodNameField.get(namedFilter);
        assertEquals("Stored method name does not match", "intValue", storedMethodName);

        // -----------------------------------------------------------------
        // Clean up: remove the test entry so it does not affect other tests.
        // -----------------------------------------------------------------
        baseMethodFilters.remove(uniqueKey);
    }
}
