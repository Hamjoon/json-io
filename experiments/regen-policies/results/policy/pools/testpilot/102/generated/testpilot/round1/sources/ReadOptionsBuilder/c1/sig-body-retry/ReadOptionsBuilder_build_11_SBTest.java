package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.FieldFilter;   // <-- added import
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_build_11_SBTest {

    @Test
    public void testBuild() throws Exception {
        // Create a builder and add a mutable element to a collection that will be made unmodifiable.
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // The builder API provides a way to add a field filter; this ensures the list is non‑empty.
        builder.addFieldFilter(new StaticFieldFilter());

        // Build the ReadOptions instance.
        ReadOptions options = builder.build();

        // -----------------------------------------------------------------
        // Verify that the aliasTypeNames map is now unmodifiable.
        // -----------------------------------------------------------------
        Field aliasMapField = ReadOptions.class.getDeclaredField("aliasTypeNames");
        aliasMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> aliasMap = (Map<String, Class<?>>) aliasMapField.get(options);
        try {
            aliasMap.put("testAlias", String.class);
            fail("aliasTypeNames map should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // -----------------------------------------------------------------
        // Verify that the fieldFilters list is now unmodifiable.
        // -----------------------------------------------------------------
        Field fieldFiltersField = ReadOptions.class.getDeclaredField("fieldFilters");
        fieldFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<FieldFilter> fieldFilters = (List<FieldFilter>) fieldFiltersField.get(options);
        try {
            fieldFilters.add(new StaticFieldFilter());
            fail("fieldFilters list should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // -----------------------------------------------------------------
        // Verify that a few other collections are also unmodifiable.
        // -----------------------------------------------------------------
        // customOptions map
        Field customOptionsField = ReadOptions.class.getDeclaredField("customOptions");
        customOptionsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> customOptions = (Map<String, Object>) customOptionsField.get(options);
        try {
            customOptions.put("key", "value");
            fail("customOptions map should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // nonRefClasses set
        Field nonRefClassesField = ReadOptions.class.getDeclaredField("nonRefClasses");
        nonRefClassesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        java.util.Set<Class<?>> nonRefClasses = (java.util.Set<Class<?>>) nonRefClassesField.get(options);
        try {
            nonRefClasses.add(String.class);
            fail("nonRefClasses set should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }
}
