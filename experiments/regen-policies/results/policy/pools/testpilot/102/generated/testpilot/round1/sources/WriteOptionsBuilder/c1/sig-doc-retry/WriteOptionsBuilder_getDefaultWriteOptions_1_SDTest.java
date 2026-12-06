package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import com.cedarsoftware.io.reflect.factories.IsMethodAccessorFactory;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilder_getDefaultWriteOptions_1_SDTest {

    @Test
    public void testGetDefaultWriteOptions() {
        // Obtain the default WriteOptions instance
        WriteOptions defaultOptions = WriteOptionsBuilder.getDefaultWriteOptions();

        // Basic sanity checks
        assertNotNull("Default WriteOptions should not be null", defaultOptions);

        // Verify accessor factories contain the expected default factories
        // The current API exposes the collections via accessorFactories(), fieldFilters() and methodFilters()
        List<AccessorFactory> accessorFactories = defaultOptions.accessorFactories();
        assertNotNull("Accessor factories list should not be null", accessorFactories);
        assertThat("Accessor factories should contain exactly the default factories",
                accessorFactories,
                containsInAnyOrder(
                        instanceOf(GetMethodAccessorFactory.class),
                        instanceOf(IsMethodAccessorFactory.class)
                ));

        // Verify field filters contain the expected default filters
        List<FieldFilter> fieldFilters = defaultOptions.fieldFilters();
        assertNotNull("Field filters list should not be null", fieldFilters);
        assertThat("Field filters should contain exactly the default filters",
                fieldFilters,
                containsInAnyOrder(
                        instanceOf(EnumFieldFilter.class),
                        instanceOf(StaticFieldFilter.class)
                ));

        // Verify method filters contain the expected default filters
        List<MethodFilter> methodFilters = defaultOptions.methodFilters();
        assertNotNull("Method filters list should not be null", methodFilters);
        assertThat("Method filters should contain exactly the default filters",
                methodFilters,
                containsInAnyOrder(
                        instanceOf(DefaultMethodFilter.class),
                        instanceOf(NamedMethodFilter.class)
                ));

        // Verify the default options object is immutable – attempts to modify its collections should fail
        try {
            accessorFactories.add(new GetMethodAccessorFactory());
            fail("Accessor factories list should be immutable");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        try {
            fieldFilters.add(new EnumFieldFilter());
            fail("Field filters list should be immutable");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        try {
            methodFilters.add(new DefaultMethodFilter());
            fail("Method filters list should be immutable");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // Verify that repeated calls return the same (shared) instance
        WriteOptions secondCall = WriteOptionsBuilder.getDefaultWriteOptions();
        assertSame("Multiple calls should return the same default WriteOptions instance",
                defaultOptions, secondCall);
    }
}
