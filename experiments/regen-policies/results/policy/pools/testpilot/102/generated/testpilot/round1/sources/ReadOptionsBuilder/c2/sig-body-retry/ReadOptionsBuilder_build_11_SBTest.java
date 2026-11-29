package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.InjectorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_build_11_SBTest {

    @Test
    public void testBuild() throws Exception {
        // Build the options
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions options = builder.build();

        // ---- aliasTypeNames (Map) must be unmodifiable ----
        Field aliasMapField = ReadOptions.class.getDeclaredField("aliasTypeNames");
        aliasMapField.setAccessible(true);
        Object aliasMapObj = aliasMapField.get(options);
        assertTrue("aliasTypeNames should be a Map", aliasMapObj instanceof Map);
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> aliasMap = (Map<String, Class<?>>) aliasMapObj;
        try {
            aliasMap.put("test", Object.class);
            fail("aliasTypeNames map should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // ---- fieldFilters (List) must be unmodifiable ----
        Field fieldFiltersField = ReadOptions.class.getDeclaredField("fieldFilters");
        fieldFiltersField.setAccessible(true);
        Object fieldFiltersObj = fieldFiltersField.get(options);
        assertTrue("fieldFilters should be a List", fieldFiltersObj instanceof List);
        @SuppressWarnings("unchecked")
        List<FieldFilter> fieldFilters = (List<FieldFilter>) fieldFiltersObj;
        try {
            fieldFilters.add(Mockito.mock(FieldFilter.class));
            fail("fieldFilters list should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // ---- customOptions (Map) must be unmodifiable ----
        Field customOptionsField = ReadOptions.class.getDeclaredField("customOptions");
        customOptionsField.setAccessible(true);
        Object customOptionsObj = customOptionsField.get(options);
        assertTrue("customOptions should be a Map", customOptionsObj instanceof Map);
        @SuppressWarnings("unchecked")
        Map<String, Object> customOptions = (Map<String, Object>) customOptionsObj;
        try {
            customOptions.put("key", "value");
            fail("customOptions map should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // ---- injectorFactories (List) must be unmodifiable ----
        Field injectorFactoriesField = ReadOptions.class.getDeclaredField("injectorFactories");
        injectorFactoriesField.setAccessible(true);
        Object injectorFactoriesObj = injectorFactoriesField.get(options);
        assertTrue("injectorFactories should be a List", injectorFactoriesObj instanceof List);
        @SuppressWarnings("unchecked")
        List<InjectorFactory> injectorFactories = (List<InjectorFactory>) injectorFactoriesObj;
        try {
            injectorFactories.add(Mockito.mock(InjectorFactory.class));
            fail("injectorFactories list should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // ---- Verify that caches were cleared (no exception thrown) ----
        // The builder's build() method calls options.clearCaches().
        // If clearCaches threw, the test would have failed already.
        // We simply assert that the returned object is not null.
        assertNotNull("ReadOptions should not be null after build()", options);
    }
}
