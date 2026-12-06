package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_build_11_SBDTest {

    @Test
    public void testBuild() throws Exception {
        // Build a ReadOptions instance using the builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions options = builder.build();

        // -----------------------------------------------------------------
        // Verify that the alias type name map is unmodifiable
        // -----------------------------------------------------------------
        Field aliasMapField = ReadOptions.class.getDeclaredField("aliasTypeNames");
        aliasMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> aliasMap = (Map<String, Class<?>>) aliasMapField.get(options);
        assertNotNull("aliasTypeNames map should not be null", aliasMap);
        try {
            aliasMap.put("test", Object.class);
            fail("aliasTypeNames map should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // -----------------------------------------------------------------
        // Verify that the list of field filters is unmodifiable
        // -----------------------------------------------------------------
        Field fieldFiltersField = ReadOptions.class.getDeclaredField("fieldFilters");
        fieldFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<FieldFilter> fieldFilters = (List<FieldFilter>) fieldFiltersField.get(options);
        assertNotNull("fieldFilters list should not be null", fieldFilters);
        try {
            // Use a simple dummy FieldFilter implementation instead of Mockito
            fieldFilters.add(new FieldFilter() {
                @Override
                public boolean accept(Field field) {
                    return true;
                }
            });
            fail("fieldFilters list should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // -----------------------------------------------------------------
        // Verify that the custom options map is unmodifiable
        // -----------------------------------------------------------------
        Field customOptionsField = ReadOptions.class.getDeclaredField("customOptions");
        customOptionsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> customOptions = (Map<String, Object>) customOptionsField.get(options);
        assertNotNull("customOptions map should not be null", customOptions);
        try {
            customOptions.put("key", "value");
            fail("customOptions map should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // -----------------------------------------------------------------
        // Verify that the injector factories list is unmodifiable
        // -----------------------------------------------------------------
        Field injectorFactoriesField = ReadOptions.class.getDeclaredField("injectorFactories");
        injectorFactoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> injectorFactories = (List<Object>) injectorFactoriesField.get(options);
        assertNotNull("injectorFactories list should not be null", injectorFactories);
        try {
            injectorFactories.add(new Object());
            fail("injectorFactories list should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }
}
