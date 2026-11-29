package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNamedMethodFilter_12_SDTest {

    // A simple class with a no‑arg method that we will filter out.
    public static class Dummy {
        public String getFoo() {
            return "foo";
        }
    }

    @Test
    public void testAddPermanentNamedMethodFilter() throws Exception {
        // Ensure a clean state before the test runs.
        clearPermanentMethodFilters();

        // Add a permanent named method filter for Dummy.getFoo()
        WriteOptionsBuilder.addPermanentNamedMethodFilter("testFilter", Dummy.class, "getFoo");

        // Build a WriteOptions instance – the permanent filter should be present.
        // The WriteOptionsBuilder does not have a static builder() method in this version,
        // so we instantiate it directly.
        WriteOptions options = new WriteOptionsBuilder().build();

        // Use reflection to obtain the internal list of MethodFilters from WriteOptions.
        Field filtersField = options.getClass().getDeclaredField("methodFilters");
        filtersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<MethodFilter> filters = (List<MethodFilter>) filtersField.get(options);

        // Verify that the list contains a NamedMethodFilter with the expected properties.
        boolean found = false;
        for (MethodFilter filter : filters) {
            if (filter instanceof NamedMethodFilter) {
                NamedMethodFilter named = (NamedMethodFilter) filter;
                // NamedMethodFilter stores the name, target class and method name.
                // Use reflection to read those private fields (they are not part of the public API).
                Field nameField = NamedMethodFilter.class.getDeclaredField("name");
                Field clazzField = NamedMethodFilter.class.getDeclaredField("clazz");
                Field methodNameField = NamedMethodFilter.class.getDeclaredField("methodName");
                nameField.setAccessible(true);
                clazzField.setAccessible(true);
                methodNameField.setAccessible(true);
                String name = (String) nameField.get(named);
                Class<?> clazz = (Class<?>) clazzField.get(named);
                String methodName = (String) methodNameField.get(named);
                if ("testFilter".equals(name) && Dummy.class.equals(clazz) && "getFoo".equals(methodName)) {
                    found = true;
                    break;
                }
            }
        }

        assertTrue("The permanent NamedMethodFilter should be present in the WriteOptions", found);

        // Clean up after ourselves so other tests are not affected.
        clearPermanentMethodFilters();
    }

    /**
     * Removes all permanent method filters from WriteOptionsBuilder.
     * This uses reflection because the library does not expose a public clear method.
     */
    private void clearPermanentMethodFilters() throws Exception {
        Field permanentFiltersField = WriteOptionsBuilder.class.getDeclaredField("permanentMethodFilters");
        permanentFiltersField.setAccessible(true);
        Object map = permanentFiltersField.get(null); // static field
        // The map is expected to be a java.util.Map; clear it.
        map.getClass().getMethod("clear").invoke(map);
    }
}
