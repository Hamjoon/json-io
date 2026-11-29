package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNamedMethodFilter_10_STest {

    /** Helper to read a private field value via reflection. */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    @Test
    public void testAddPermanentNamedMethodFilter() throws Exception {
        // -----------------------------------------------------------------
        // 1. Obtain the private static map that holds the permanent named
        //    method filters.  The field name in json‑io 5.x is
        //    "namedMethodFilters".  If the implementation changes the test
        //    will fail, which is appropriate because the contract of the
        //    public API is being verified.
        // -----------------------------------------------------------------
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("namedMethodFilters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> filterMap = (Map<String, MethodFilter>) mapField.get(null);

        // Ensure a clean state – remove any filters that might have been added
        // by other tests or previous runs.
        filterMap.clear();

        // -----------------------------------------------------------------
        // 2. Call the method under test.
        // -----------------------------------------------------------------
        String filterName = "myTestFilter";
        Class<?> targetClass = String.class;
        String methodName = "length";

        WriteOptionsBuilder.addPermanentNamedMethodFilter(filterName, targetClass, methodName);

        // -----------------------------------------------------------------
        // 3. Verify that the filter was added to the internal map with the
        //    correct characteristics.
        // -----------------------------------------------------------------
        assertEquals("Exactly one filter should be present", 1, filterMap.size());

        MethodFilter storedFilter = filterMap.get(filterName);
        assertNotNull("Filter should be stored under the provided name", storedFilter);
        assertTrue("Stored filter must be a NamedMethodFilter", storedFilter instanceof NamedMethodFilter);

        NamedMethodFilter namedFilter = (NamedMethodFilter) storedFilter;

        // The NamedMethodFilter does not expose public getters for its fields,
        // so we read the private fields via reflection.
        assertEquals("Filter name must match",
                filterName, getPrivateField(namedFilter, "name"));
        assertEquals("Target class must match",
                targetClass, getPrivateField(namedFilter, "clazz"));
        assertEquals("Method name must match",
                methodName, getPrivateField(namedFilter, "methodName"));

        // -----------------------------------------------------------------
        // 4. Verify that the filter is indeed permanent – i.e. a subsequent
        //    call to WriteOptionsBuilder.build() does not remove it.
        // -----------------------------------------------------------------
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // (no additional configuration)
        WriteOptions options = builder.build();

        // The WriteOptions instance should expose its method filters; we use
        // reflection again because the accessor is package‑private.
        Field methodFiltersField = WriteOptions.class.getDeclaredField("methodFilters");
        methodFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        java.util.List<MethodFilter> methodFilters = (java.util.List<MethodFilter>) methodFiltersField.get(options);

        boolean found = methodFilters.stream()
                .filter(f -> f instanceof NamedMethodFilter)
                .anyMatch(f -> {
                    try {
                        return filterName.equals(getPrivateField(f, "name")) &&
                               targetClass.equals(getPrivateField(f, "clazz")) &&
                               methodName.equals(getPrivateField(f, "methodName"));
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                });

        assertTrue("The permanent named method filter must be present in the built WriteOptions", found);
    }
}
