package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_build_57_SBDTest {

    @Test
    public void testBuild() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create a builder and inject a mutable fieldFilters map
        // ------------------------------------------------------------
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Use reflection to replace the internal mutable map with one we control
        Field fieldFiltersField = WriteOptionsBuilder.class.getDeclaredField("fieldFilters");
        fieldFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, FieldFilter> mutableFieldFilters = new HashMap<>();
        EnumFieldFilter testFilter = new EnumFieldFilter();
        mutableFieldFilters.put(String.class, testFilter);
        fieldFiltersField.set(builder, mutableFieldFilters);

        // ------------------------------------------------------------
        // Act – build the WriteOptions instance
        // ------------------------------------------------------------
        Object writeOptions = builder.build();   // the concrete type is WriteOptions

        // ------------------------------------------------------------
        // Assert – the map inside WriteOptions contains our entry and is unmodifiable
        // ------------------------------------------------------------
        // Obtain the internal fieldFilters map from the built WriteOptions instance
        Field builtFieldFiltersField = writeOptions.getClass().getDeclaredField("fieldFilters");
        builtFieldFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, FieldFilter> builtFieldFilters =
                (Map<Class<?>, FieldFilter>) builtFieldFiltersField.get(writeOptions);

        // The map must contain the entry we added before building
        assertEquals("The built fieldFilters map should contain the entry added to the builder",
                testFilter, builtFieldFilters.get(String.class));

        // The map must be unmodifiable – any attempt to modify it should throw
        try {
            builtFieldFilters.put(Integer.class, testFilter);
            fail("Expected UnsupportedOperationException when modifying the unmodifiable fieldFilters map");
        } catch (UnsupportedOperationException expected) {
            // success – the map is correctly sealed
        }

        // ------------------------------------------------------------
        // Additional sanity checks – other collections are also unmodifiable
        // ------------------------------------------------------------
        // methodFilters
        Field methodFiltersField = writeOptions.getClass().getDeclaredField("methodFilters");
        methodFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<?,?> methodFilters = (Map<?,?>) methodFiltersField.get(writeOptions);
        try {
            methodFilters.put("dummy", new Object());
            fail("Expected UnsupportedOperationException when modifying methodFilters");
        } catch (UnsupportedOperationException ignored) { }

        // accessorFactories
        Field accessorFactoriesField = writeOptions.getClass().getDeclaredField("accessorFactories");
        accessorFactoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<?,?> accessorFactories = (Map<?,?>) accessorFactoriesField.get(writeOptions);
        try {
            accessorFactories.put("dummy", new Object());
            fail("Expected UnsupportedOperationException when modifying accessorFactories");
        } catch (UnsupportedOperationException ignored) { }
    }
}
