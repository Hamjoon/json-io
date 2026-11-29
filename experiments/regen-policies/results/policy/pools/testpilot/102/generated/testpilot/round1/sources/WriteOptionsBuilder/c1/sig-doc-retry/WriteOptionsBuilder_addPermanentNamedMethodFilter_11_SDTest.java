package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNamedMethodFilter_11_SDTest {

    /**
     * Simple class used for the filter test.
     */
    public static class Dummy {
        public String secret() { return "secret"; }
        public String visible() { return "visible"; }
    }

    @Test
    public void testAddPermanentNamedMethodFilter() throws Exception {
        // -----------------------------------------------------------------
        // 1. Clean any previously registered permanent filters (test isolation)
        // -----------------------------------------------------------------
        try {
            Field permMapField = WriteOptionsBuilder.class.getDeclaredField("permanentMethodFilters");
            permMapField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, MethodFilter> permMap = (Map<String, MethodFilter>) permMapField.get(null);
            permMap.clear();
        } catch (NoSuchFieldException ignored) {
            // If the implementation changes and the field disappears, the test will still
            // verify the functional contract – the static method should still add the filter.
        }

        // -----------------------------------------------------------------
        // 2. Add a permanent named method filter
        // -----------------------------------------------------------------
        WriteOptionsBuilder.addPermanentNamedMethodFilter("testFilter", Dummy.class, "secret");

        // -----------------------------------------------------------------
        // 3. Build a fresh WriteOptions instance and inspect its method filters
        // -----------------------------------------------------------------
        // In newer versions the builder() factory method was removed; a static build()
        // method is provided instead.
        Object writeOptions = WriteOptionsBuilder.build(); // WriteOptions instance

        // The WriteOptions class holds its method filters in a private List<MethodFilter> field.
        Field filtersField = writeOptions.getClass().getDeclaredField("methodFilters");
        filtersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<MethodFilter> filters = (List<MethodFilter>) filtersField.get(writeOptions);

        assertNotNull("Method filter list should not be null", filters);
        assertFalse("Method filter list should contain at least one filter", filters.isEmpty());

        // -----------------------------------------------------------------
        // 4. Locate the NamedMethodFilter we added and verify its contents
        // -----------------------------------------------------------------
        NamedMethodFilter found = null;
        for (MethodFilter filter : filters) {
            if (filter instanceof NamedMethodFilter) {
                // Use reflection to read the private fields of NamedMethodFilter
                Field nameField = filter.getClass().getDeclaredField("name");
                Field clazzField = filter.getClass().getDeclaredField("clazz");
                Field methodNameField = filter.getClass().getDeclaredField("methodName");
                nameField.setAccessible(true);
                clazzField.setAccessible(true);
                methodNameField.setAccessible(true);

                String name = (String) nameField.get(filter);
                Class<?> clazz = (Class<?>) clazzField.get(filter);
                String methodName = (String) methodNameField.get(filter);

                if ("testFilter".equals(name) && Dummy.class.equals(clazz) && "secret".equals(methodName)) {
                    found = (NamedMethodFilter) filter;
                    break;
                }
            }
        }

        assertNotNull("NamedMethodFilter with the expected name, class and method should be present", found);

        // -----------------------------------------------------------------
        // 5. Verify that the filter actually rejects the specified method
        // -----------------------------------------------------------------
        // The accept method signature may have changed across versions; invoke it via reflection.
        Method acceptMethod = found.getClass().getMethod("accept", Method.class);

        boolean rejectsSecret = (Boolean) acceptMethod.invoke(found, Dummy.class.getMethod("secret"));
        boolean acceptsVisible = (Boolean) acceptMethod.invoke(found, Dummy.class.getMethod("visible"));

        assertFalse("Filter should reject the 'secret' method", rejectsSecret);
        assertTrue("Filter should accept other methods", acceptsVisible);

        // -----------------------------------------------------------------
        // 6. Clean up – remove the permanent filter so other tests are not affected
        // -----------------------------------------------------------------
        try {
            Field permMapField = WriteOptionsBuilder.class.getDeclaredField("permanentMethodFilters");
            permMapField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, MethodFilter> permMap = (Map<String, MethodFilter>) permMapField.get(null);
            permMap.remove("testFilter");
        } catch (NoSuchFieldException ignored) {
            // No cleanup needed if the field does not exist.
        }
    }
}
