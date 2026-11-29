package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.factory.ArrayFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

/**
 * Tests the {@link ReadOptionsBuilder#build()} method to ensure that the
 * {@link ReadOptions} instance reflects the configuration supplied to the builder.
 */
public class ReadOptionsBuilder_build_11_SDUTest {

    @Test
    public void testBuild() throws Exception {
        // Arrange – configure the builder with a mixture of options
        // ArrayFactory requires the component type of the array it will create.
        ArrayFactory arrayFactory = new ArrayFactory(Object.class);

        FieldFilter staticFilter = new StaticFieldFilter();

        // The key for addFactory is the type that the factory creates (the array type),
        // not the factory class itself.
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .returnAsJsonObjects()          // enable JSON‑object return mode
                .failOnUnknownType(false)      // disable failure on unknown types
                .addFactory(Object[].class, arrayFactory) // custom factory for Object[]
                .addFieldFilter(staticFilter); // custom field filter

        // Act – build the immutable ReadOptions instance
        ReadOptions options = builder.build();

        // Assert – use reflection to verify that the internal state matches the builder configuration

        // 1. returnAsJsonObjects flag should be true
        Field returnJsonField = options.getClass().getDeclaredField("returnAsJsonObjects");
        returnJsonField.setAccessible(true);
        assertTrue("returnAsJsonObjects should be true", (Boolean) returnJsonField.get(options));

        // 2. failOnUnknownType flag should be false
        Field failUnknownField = options.getClass().getDeclaredField("failOnUnknownType");
        failUnknownField.setAccessible(true);
        assertFalse("failOnUnknownType should be false", (Boolean) failUnknownField.get(options));

        // 3. factories map must contain the custom ArrayFactory entry for Object[]
        Field factoriesField = options.getClass().getDeclaredField("factories");
        factoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Object> factories = (Map<Class<?>, Object>) factoriesField.get(options);
        assertSame("Factories map should contain the supplied ArrayFactory for Object[]",
                arrayFactory, factories.get(Object[].class));

        // 4. fieldFilters list must contain the supplied StaticFieldFilter
        Field filtersField = options.getClass().getDeclaredField("fieldFilters");
        filtersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<FieldFilter> filters = (List<FieldFilter>) filtersField.get(options);
        assertThat("FieldFilters list should contain the supplied filter",
                filters, Matchers.hasItem(staticFilter));
    }
}
