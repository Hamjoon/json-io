package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import static org.mockito.Mockito.*;

public class WriteOptionsBuilder_build_55_STest {

    @Test
    public void testBuild() {
        // Arrange – create mocks and concrete filter instances
        AccessorFactory mockFactory = mock(AccessorFactory.class);

        List<FieldFilter> fieldFilters = Arrays.asList(
                new EnumFieldFilter(),
                new StaticFieldFilter()
        );

        List<MethodFilter> methodFilters = Arrays.asList(
                new DefaultMethodFilter(),
                // NamedMethodFilter requires a target class and a pattern
                new NamedMethodFilter(Object.class, "get*")
        );

        // Act – configure the builder and build the WriteOptions
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .accessorFactory(mockFactory)          // correct builder method name
                .withFieldFilters(fieldFilters)
                .withMethodFilters(methodFilters);

        WriteOptions options = builder.build();

        // Assert – the built object reflects the configuration
        assertNotNull("WriteOptions should not be null", options);
        assertSame("AccessorFactory should be the mock supplied", mockFactory, options.accessorFactory());

        // Field filters – order and type must be preserved
        assertThat("Field filters list size", options.fieldFilters(), hasSize(2));
        assertThat("First field filter is EnumFieldFilter", options.fieldFilters().get(0), instanceOf(EnumFieldFilter.class));
        assertThat("Second field filter is StaticFieldFilter", options.fieldFilters().get(1), instanceOf(StaticFieldFilter.class));

        // Method filters – order and type must be preserved
        assertThat("Method filters list size", options.methodFilters(), hasSize(2));
        assertThat("First method filter is DefaultMethodFilter", options.methodFilters().get(0), instanceOf(DefaultMethodFilter.class));
        assertThat("Second method filter is NamedMethodFilter", options.methodFilters().get(1), instanceOf(NamedMethodFilter.class));

        // Verify that default values for unrelated options are sensible (non‑null where appropriate)
        assertNotNull("ClassLoader should default to the current thread's context class loader", options.getClassLoader());
        assertNull("Indent should be null by default", options.getIndent());
        assertEquals("Version should default to 0", 0L, options.getVersion());
        assertFalse("EnumAsString should be false by default", options.isEnumAsString());
        assertFalse("ClassName should be false by default", options.isClassName());
        assertFalse("ClassId should be false by default", options.isClassId());
        assertFalse("ClassVersion should be false by default", options.isClassVersion());
    }
}
