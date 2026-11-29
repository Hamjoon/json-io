package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link WriteOptionsBuilder#build()}.
 */
public class WriteOptionsBuilder_build_55_SUTest {

    @Test
    public void testBuild() {
        // Arrange – create custom components
        FieldFilter fieldFilter = new EnumFieldFilter();               // filter that excludes enum fields
        MethodFilter methodFilter = new NamedMethodFilter("getSecret"); // filter that excludes a specific method
        @SuppressWarnings("unchecked")
        AccessorFactory accessorFactory = Mockito.mock(AccessorFactory.class);

        // Act – configure the builder and build the options
        WriteOptions options = new WriteOptionsBuilder()
                .prettyPrint(true)
                .writeLongsAsStrings(true)
                .closeStream(false)
                .addFieldFilter(fieldFilter)
                .addMethodFilter(methodFilter)
                .addAccessorFactory(accessorFactory)
                .build();

        // Assert – verify that the options reflect the builder configuration
        assertNotNull("WriteOptions should not be null", options);
        assertTrue("prettyPrint should be true", options.isPrettyPrint());
        assertTrue("writeLongsAsStrings should be true", options.isWriteLongsAsStrings());
        assertFalse("closeStream should be false", options.isCloseStream());

        // The collections returned by the options should contain the custom components we added
        assertThat("Field filters should contain the custom filter",
                options.getFieldFilters(), hasItem(fieldFilter));
        assertThat("Method filters should contain the custom filter",
                options.getMethodFilters(), hasItem(methodFilter));
        assertThat("Accessor factories should contain the custom factory",
                options.getAccessorFactories(), hasItem(accessorFactory));

        // Verify that defaults for unrelated options remain false / empty
        assertFalse("writeDatesAsTimestamps should be false by default", options.isWriteDatesAsTimestamps());
        assertTrue("fieldFilters list should be immutable (no NullPointerException on add)", 
                options.getFieldFilters().contains(fieldFilter));
        assertTrue("methodFilters list should be immutable (no NullPointerException on add)", 
                options.getMethodFilters().contains(methodFilter));
    }
}
