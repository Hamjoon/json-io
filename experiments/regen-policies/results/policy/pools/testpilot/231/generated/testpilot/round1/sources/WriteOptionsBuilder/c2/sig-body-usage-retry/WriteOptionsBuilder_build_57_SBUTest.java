package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_build_57_SBUTest {

    @Test
    public void testBuild() throws Exception {
        // Build a WriteOptions instance using the builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions options = builder.build();

        // -----------------------------------------------------------------
        // Verify that the internal collections are unmodifiable.
        // The WriteOptions class keeps its mutable collections in private
        // fields that are wrapped with Collections.unmodifiable*() in the
        // build() method.  We use reflection to obtain those fields and
        // attempt a modification, expecting an UnsupportedOperationException.
        // -----------------------------------------------------------------

        // fieldFilters
        Field fieldFiltersField = WriteOptions.class.getDeclaredField("fieldFilters");
        fieldFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> fieldFilters = (Map<String, FieldFilter>) fieldFiltersField.get(options);
        assertTrue("fieldFilters map should be empty after default build", fieldFilters.isEmpty());
        try {
            fieldFilters.put("any", Mockito.mock(FieldFilter.class));
            fail("fieldFilters map should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // methodFilters
        Field methodFiltersField = WriteOptions.class.getDeclaredField("methodFilters");
        methodFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) methodFiltersField.get(options);
        assertTrue("methodFilters map should be empty after default build", methodFilters.isEmpty());
        try {
            methodFilters.put("any", Mockito.mock(MethodFilter.class));
            fail("methodFilters map should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // accessorFactories – also should be unmodifiable
        Field accessorFactoriesField = WriteOptions.class.getDeclaredField("accessorFactories");
        accessorFactoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Accessor> accessorFactories = (Map<Class<?>, Accessor>) accessorFactoriesField.get(options);
        assertTrue("accessorFactories map should be empty after default build", accessorFactories.isEmpty());
        try {
            accessorFactories.put(String.class, Mockito.mock(Accessor.class));
            fail("accessorFactories map should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // Verify that the builder can still be reused after build()
        // (i.e., calling build again yields a distinct WriteOptions instance)
        WriteOptions secondOptions = builder.build();
        assertNotSame("Two builds should produce distinct WriteOptions instances", options, secondOptions);
    }
}
