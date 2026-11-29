package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_build_55_SDTest {

    @Test
    public void testBuild() throws Exception {
        // Arrange – create a builder and configure it with custom components
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // mock AccessorFactory and set it on the builder (fluent API)
        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);
        builder.accessorFactory(mockFactory);               // <-- correct method name

        // add a field filter (the builder expects a name and the filter)
        FieldFilter enumFieldFilter = new EnumFieldFilter();
        builder.fieldFilter("enum", enumFieldFilter);      // <-- correct method signature

        // add a method filter (the NamedMethodFilter needs a target class and a pattern)
        MethodFilter namedMethodFilter = new NamedMethodFilter(Object.class, "get*");
        builder.methodFilter("named", namedMethodFilter);  // <-- correct method signature

        // Act – build the immutable WriteOptions instance
        WriteOptions options = builder.build();

        // Assert – the result is non‑null and contains the exact objects we supplied
        assertNotNull("build() must return a non‑null WriteOptions instance", options);

        // Verify accessorFactory was transferred correctly
        Field accessorFactoryField = WriteOptions.class.getDeclaredField("accessorFactory");
        accessorFactoryField.setAccessible(true);
        Object actualFactory = accessorFactoryField.get(options);
        assertSame("AccessorFactory should be the one supplied to the builder", mockFactory, actualFactory);

        // Verify the field filter list contains our EnumFieldFilter
        Field fieldFiltersField = WriteOptions.class.getDeclaredField("fieldFilters");
        fieldFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<FieldFilter> fieldFilters = (List<FieldFilter>) fieldFiltersField.get(options);
        assertTrue("FieldFilters should contain the EnumFieldFilter we added", fieldFilters.contains(enumFieldFilter));

        // Verify the method filter list contains our NamedMethodFilter
        Field methodFiltersField = WriteOptions.class.getDeclaredField("methodFilters");
        methodFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<MethodFilter> methodFilters = (List<MethodFilter>) methodFiltersField.get(options);
        assertTrue("MethodFilters should contain the NamedMethodFilter we added", methodFilters.contains(namedMethodFilter));
    }
}
