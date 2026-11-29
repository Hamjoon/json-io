package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNamedMethodFilter_10_STest {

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
        assertEquals("Filter name must match", filterName, namedFilter.getName());
        assertEquals("Target class must match", targetClass, namedFilter.getClazz());
        assertEquals("Method name must match", methodName, namedFilter.getMethodName());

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
                .anyMatch(f -> f instanceof NamedMethodFilter &&
                        ((NamedMethodFilter) f).getName().equals(filterName) &&
                        ((NamedMethodFilter) f).getClazz().equals(targetClass) &&
                        ((NamedMethodFilter) f).getMethodName().equals(methodName));

        assertTrue("The permanent named method filter must be present in the built WriteOptions", found);
    }
}
