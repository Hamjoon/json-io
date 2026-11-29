package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import com.cedarsoftware.io.reflect.filters.field.FieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import com.cedarsoftware.io.reflect.filters.method.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_build_57_SUTest {

    @Test
    public void testBuild() throws Exception {
        // -----------------------------------------------------------------
        // 1. Build a default WriteOptions instance and verify basic defaults
        // -----------------------------------------------------------------
        WriteOptions defaultOptions = new WriteOptionsBuilder().build();
        assertNotNull("WriteOptions should never be null", defaultOptions);

        // The default AccessorFactory must be present and be of the expected type
        AccessorFactory defaultFactory = (AccessorFactory) getPrivateField(defaultOptions, "accessorFactory");
        assertNotNull("Default AccessorFactory must be non‑null", defaultFactory);
        // The default factory should contain a GetMethodAccessorFactory (the most common default)
        boolean hasGetMethodFactory = false;
        for (Object a : (List<?>) getPrivateField(defaultFactory, "accessors")) {
            if (a instanceof GetMethodAccessorFactory) {
                hasGetMethodFactory = true;
                break;
            }
        }
        assertTrue("Default AccessorFactory should contain a GetMethodAccessorFactory", hasGetMethodFactory);

        // -----------------------------------------------------------------
        // 2. Build a WriteOptions with custom field and method filters
        // -----------------------------------------------------------------
        StaticFieldFilter staticFieldFilter = new StaticFieldFilter();
        DefaultMethodFilter defaultMethodFilter = new DefaultMethodFilter();

        WriteOptions customOptions = new WriteOptionsBuilder()
                .addFieldFilter("static", staticFieldFilter)   // <-- name added
                .addMethodFilter("default", defaultMethodFilter) // <-- name added
                .build();

        assertNotNull("Custom WriteOptions must not be null", customOptions);

        // Verify that the custom field filter is present
        @SuppressWarnings("unchecked")
        List<FieldFilter> fieldFilters = (List<FieldFilter>) getPrivateField(customOptions, "fieldFilters");
        assertNotNull("Field filter list must be non‑null", fieldFilters);
        assertTrue("Custom field filter must be present",
                fieldFilters.stream().anyMatch(f -> f == staticFieldFilter));

        // Verify that the custom method filter is present
        @SuppressWarnings("unchecked")
        List<MethodFilter> methodFilters = (List<MethodFilter>) getPrivateField(customOptions, "methodFilters");
        assertNotNull("Method filter list must be non‑null", methodFilters);
        assertTrue("Custom method filter must be present",
                methodFilters.stream().anyMatch(m -> m == defaultMethodFilter));

        // -----------------------------------------------------------------
        // 3. Ensure that two successive builds produce distinct objects
        // -----------------------------------------------------------------
        WriteOptions first = new WriteOptionsBuilder().build();
        WriteOptions second = new WriteOptionsBuilder().build();
        assertNotSame("Two builds should produce distinct WriteOptions instances", first, second);
    }

    /**
     * Utility that uses reflection to obtain a private field value.
     *
     * @param target    the object from which to read the field
     * @param fieldName the name of the private field
     * @return the field value
     * @throws Exception if reflection fails
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
