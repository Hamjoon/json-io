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
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests that {@link WriteOptionsBuilder#build()} correctly transfers the
 * configuration supplied to the builder into the resulting {@link WriteOptions}
 * instance.
 */
public class WriteOptionsBuilder_build_55_SUTest {

    @Test
    public void testBuild() {
        // Arrange – create a mock AccessorFactory and configure the builder
        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);

        FieldFilter enumFilter = new EnumFieldFilter();
        FieldFilter staticFilter = new StaticFieldFilter();

        MethodFilter defaultMethodFilter = new DefaultMethodFilter();
        MethodFilter namedMethodFilter = new NamedMethodFilter("get*");

        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .prettyPrint(true)
                .writeLongsAsStrings(true)
                .writeEnumsAsStrings(true)
                .writeDateAsLong(true)
                .writeClassName(true)
                .accessorFactory(mockFactory)
                .fieldFilter(enumFilter)
                .fieldFilter(staticFilter)
                .methodFilter(defaultMethodFilter)
                .methodFilter(namedMethodFilter);

        // Act – build the WriteOptions instance
        WriteOptions options = builder.build();

        // Assert – verify that all flags are transferred correctly
        assertTrue("prettyPrint should be true", options.isPrettyPrint());
        assertTrue("writeLongsAsStrings should be true", options.isWriteLongsAsStrings());
        assertTrue("writeEnumsAsStrings should be true", options.isWriteEnumsAsStrings());
        assertTrue("writeDateAsLong should be true", options.isWriteDateAsLong());
        assertTrue("writeClassName should be true", options.isWriteClassName());

        // Verify that the accessor factory is the one we supplied
        assertSame("AccessorFactory should be the mock instance", mockFactory, options.getAccessorFactory());

        // Verify that the field filters list contains both filters we added
        assertThat("Field filters should contain EnumFieldFilter and StaticFieldFilter",
                options.getFieldFilters(),
                containsInAnyOrder(enumFilter, staticFilter));

        // Verify that the method filters list contains both filters we added
        assertThat("Method filters should contain DefaultMethodFilter and NamedMethodFilter",
                options.getMethodFilters(),
                containsInAnyOrder(defaultMethodFilter, namedMethodFilter));
    }
}
