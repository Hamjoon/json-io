package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.util.reflect.filters.DefaultMethodFilter;
import com.cedarsoftware.util.reflect.filters.NamedMethodFilter;
import com.cedarsoftware.util.reflect.filters.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentMethodFilter_10_SBTest {

    @Test
    public void testAddPermanentMethodFilter() throws Exception {
        // Obtain the private static map that stores the permanent method filters
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_METHOD_FILTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> baseMethodFilters = (Map<String, MethodFilter>) mapField.get(null);

        // Ensure a clean state for the test
        baseMethodFilters.clear();

        // First filter – use a simple DefaultMethodFilter instance
        MethodFilter firstFilter = new DefaultMethodFilter();
        WriteOptionsBuilder.addPermanentMethodFilter("myFilter", firstFilter);

        // Verify that the map now contains exactly one entry with the correct key/value
        assertEquals("Map should contain exactly one entry after first addition", 1, baseMethodFilters.size());
        assertTrue("Map should contain the key 'myFilter'", baseMethodFilters.containsKey("myFilter"));
        assertSame("Stored filter should be the same instance as the one added", firstFilter,
                baseMethodFilters.get("myFilter"));

        // Second filter – use a different implementation to test replacement semantics
        // NamedMethodFilter requires the target class and a pattern; Object.class works for the test
        MethodFilter secondFilter = new NamedMethodFilter(Object.class, "get*");
        WriteOptionsBuilder.addPermanentMethodFilter("myFilter", secondFilter);

        // The map size must remain 1 (the entry is replaced, not duplicated)
        assertEquals("Map should still contain exactly one entry after replacement", 1, baseMethodFilters.size());
        assertSame("Stored filter should now be the second instance", secondFilter,
                baseMethodFilters.get("myFilter"));
    }
}
