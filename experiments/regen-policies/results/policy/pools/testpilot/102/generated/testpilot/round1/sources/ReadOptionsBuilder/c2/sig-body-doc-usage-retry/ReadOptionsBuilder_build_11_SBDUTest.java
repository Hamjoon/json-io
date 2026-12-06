package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_build_11_SBDUTest {

    @Test
    public void testBuild() throws Exception {
        // Build a ReadOptions instance using the builder
        ReadOptions options = new ReadOptionsBuilder().build();
        assertNotNull("ReadOptions should not be null", options);

        // -----------------------------------------------------------------
        // Verify that the internal collections are made unmodifiable.
        // We use reflection to reach the private fields because the API
        // does not expose mutators for these collections.
        // -----------------------------------------------------------------

        // 1. aliasTypeNames – should be an unmodifiable empty map
        Field aliasField = ReadOptions.class.getDeclaredField("aliasTypeNames");
        aliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasField.get(options);
        assertTrue("aliasTypeNames map should be empty", aliasMap.isEmpty());
        try {
            aliasMap.put("foo", "bar");
            fail("aliasTypeNames map should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // 2. fieldFilters – should be an unmodifiable empty list
        Field filtersField = ReadOptions.class.getDeclaredField("fieldFilters");
        filtersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<FieldFilter> filters = (List<FieldFilter>) filtersField.get(options);
        assertTrue("fieldFilters list should be empty", filters.isEmpty());
        try {
            filters.add(new StaticFieldFilter());
            fail("fieldFilters list should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // 3. injectorFactories – should be an unmodifiable empty list
        Field injectorFactoriesField = ReadOptions.class.getDeclaredField("injectorFactories");
        injectorFactoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> injectorFactories = (List<Object>) injectorFactoriesField.get(options);
        assertTrue("injectorFactories list should be empty", injectorFactories.isEmpty());
        try {
            injectorFactories.add(new Object()); // use a plain object instead of Mockito
            fail("injectorFactories list should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // 4. customOptions – should be an unmodifiable empty map
        Field customOptionsField = ReadOptions.class.getDeclaredField("customOptions");
        customOptionsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> customOptions = (Map<String, Object>) customOptionsField.get(options);
        assertTrue("customOptions map should be empty", customOptions.isEmpty());
        try {
            customOptions.put("key", "value");
            fail("customOptions map should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }
    }
}
