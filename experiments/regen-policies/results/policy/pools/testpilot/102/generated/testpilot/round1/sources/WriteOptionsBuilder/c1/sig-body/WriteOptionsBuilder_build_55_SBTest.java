package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import com.cedarsoftware.io.reflect.filters.field.FieldFilter;
import com.cedarsoftware.io.reflect.filters.method.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.fail;

/**
 * Tests that {@link WriteOptionsBuilder#build()} returns a {@link WriteOptions}
 * whose mutable collections have been wrapped as unmodifiable views.
 */
public class WriteOptionsBuilder_build_55_SBTest {

    @Test
    public void testBuild() throws Exception {
        // Create a builder and inject mutable data into its internal WriteOptions instance.
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Access the private 'options' field inside the builder.
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        WriteOptions internalOptions = (WriteOptions) optionsField.get(builder);

        // Populate the mutable maps before calling build().
        // 1. fieldFilters
        Field fieldFiltersField = WriteOptions.class.getDeclaredField("fieldFilters");
        fieldFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> fieldFilters = (Map<String, FieldFilter>) fieldFiltersField.get(internalOptions);
        fieldFilters.put("testField", new EnumFieldFilter());

        // 2. methodFilters
        Field methodFiltersField = WriteOptions.class.getDeclaredField("methodFilters");
        methodFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) methodFiltersField.get(internalOptions);
        methodFilters.put("testMethod", new DefaultMethodFilter());

        // Build the options – this should wrap the collections as unmodifiable.
        WriteOptions builtOptions = builder.build();

        // Verify that the fieldFilters map is now unmodifiable.
        Field builtFieldFiltersField = WriteOptions.class.getDeclaredField("fieldFilters");
        builtFieldFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> builtFieldFilters = (Map<String, FieldFilter>) builtFieldFiltersField.get(builtOptions);
        try {
            builtFieldFilters.put("another", new EnumFieldFilter());
            fail("fieldFilters map should be unmodifiable after build()");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // Verify that the methodFilters map is now unmodifiable.
        Field builtMethodFiltersField = WriteOptions.class.getDeclaredField("methodFilters");
        builtMethodFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> builtMethodFilters = (Map<String, MethodFilter>) builtMethodFiltersField.get(builtOptions);
        try {
            builtMethodFilters.put("anotherMethod", new DefaultMethodFilter());
            fail("methodFilters map should be unmodifiable after build()");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }
    }
}
