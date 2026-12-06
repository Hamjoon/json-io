package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_build_57_SBDUTest {

    @Test
    public void testBuild() throws Exception {
        // Arrange – create a builder and add mutable collections
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // add a field filter so the internal map is populated
        FieldFilter enumFieldFilter = new EnumFieldFilter();
        builder.fieldFilter(String.class, enumFieldFilter);

        // add a method filter
        MethodFilter defaultMethodFilter = new DefaultMethodFilter();
        builder.methodFilter(String.class, defaultMethodFilter);

        // add an accessor factory
        AccessorFactory accessorFactory = new GetMethodAccessorFactory();
        builder.accessorFactory(accessorFactory);

        // Act – build the immutable WriteOptions instance
        WriteOptions options = builder.build();

        // Assert – the internal collections must be unmodifiable.
        // Use reflection to obtain the private fields because WriteOptions does not expose them publicly.

        // fieldFilters
        Map<?, ?> fieldFilters = (Map<?, ?>) getPrivateField(options, "fieldFilters");
        assertNotNull("fieldFilters should not be null", fieldFilters);
        assertFalse("fieldFilters should contain the entry we added", fieldFilters.isEmpty());
        try {
            fieldFilters.put(Integer.class, enumFieldFilter);
            fail("fieldFilters map should be unmodifiable and throw UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // methodFilters
        Map<?, ?> methodFilters = (Map<?, ?>) getPrivateField(options, "methodFilters");
        assertNotNull("methodFilters should not be null", methodFilters);
        assertFalse("methodFilters should contain the entry we added", methodFilters.isEmpty());
        try {
            methodFilters.put(Integer.class, defaultMethodFilter);
            fail("methodFilters map should be unmodifiable and throw UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // accessorFactories
        Map<?, ?> accessorFactories = (Map<?, ?>) getPrivateField(options, "accessorFactories");
        assertNotNull("accessorFactories should not be null", accessorFactories);
        assertFalse("accessorFactories should contain the entry we added", accessorFactories.isEmpty());
        try {
            accessorFactories.put(Integer.class, accessorFactory);
            fail("accessorFactories map should be unmodifiable and throw UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // Verify that caches have been cleared (the builder clears caches during build)
        // The WriteOptions class has a method clearCaches() that is called; we can only verify that
        // invoking it again does not throw.
        options.clearCaches(); // should be a no‑op after build
    }

    /**
     * Utility method to read a private field via reflection.
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
