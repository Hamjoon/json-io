package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.fail;

public class WriteOptionsBuilder_build_55_SBUTest {

    @Test
    public void testBuild() throws Exception {
        // Arrange – configure the builder with a few mutable collections
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addFieldFilter("enum", new EnumFieldFilter());
        builder.addMethodFilter("default", new DefaultMethodFilter());
        // The builder expects a name/key together with the factory
        builder.addAccessorFactory("getMethod", new GetMethodAccessorFactory());

        // Act – build the immutable WriteOptions instance
        WriteOptions options = builder.build();

        // Assert – fieldFilters map is unmodifiable
        Field fieldFiltersField = options.getClass().getDeclaredField("fieldFilters");
        fieldFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> fieldFilters = (Map<String, FieldFilter>) fieldFiltersField.get(options);
        try {
            fieldFilters.put("newKey", new EnumFieldFilter());
            fail("fieldFilters should be unmodifiable after build()");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // Assert – methodFilters map is unmodifiable
        Field methodFiltersField = options.getClass().getDeclaredField("methodFilters");
        methodFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) methodFiltersField.get(options);
        try {
            methodFilters.put("newKey", new DefaultMethodFilter());
            fail("methodFilters should be unmodifiable after build()");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // Assert – accessorFactories map is unmodifiable
        Field accessorFactoriesField = options.getClass().getDeclaredField("accessorFactories");
        accessorFactoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> accessorFactories =
                (Map<String, AccessorFactory>) accessorFactoriesField.get(options);
        try {
            accessorFactories.put("newKey", new GetMethodAccessorFactory());
            fail("accessorFactories should be unmodifiable after build()");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }
    }
}
