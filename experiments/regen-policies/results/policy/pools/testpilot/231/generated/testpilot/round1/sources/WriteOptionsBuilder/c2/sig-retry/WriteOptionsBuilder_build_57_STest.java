package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Unit test for {@link WriteOptionsBuilder#build()}.
 *
 * The test verifies that the builder correctly propagates the objects supplied via its
 * configuration methods into the resulting {@link WriteOptions} instance.
 */
public class WriteOptionsBuilder_build_57_STest {

    @Test
    public void testBuild() {
        // ----- Arrange -------------------------------------------------------
        // Create mocks for the components that can be injected into the builder.
        AccessorFactory mockAccessorFactory = Mockito.mock(AccessorFactory.class);
        FieldFilter mockFieldFilter = Mockito.mock(FieldFilter.class);
        MethodFilter mockMethodFilter = Mockito.mock(MethodFilter.class);

        // ----- Act -----------------------------------------------------------
        // Configure the builder with the mocks and build the WriteOptions object.
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .withAccessorFactory(mockAccessorFactory)
                .withFieldFilter(mockFieldFilter)
                .withMethodFilter(mockMethodFilter);

        WriteOptions options = builder.build();

        // ----- Assert --------------------------------------------------------
        // The resulting WriteOptions must contain the exact instances supplied.
        assertThat("WriteOptions should not be null", options, notNullValue());

        assertSame("AccessorFactory should be the one supplied to the builder",
                mockAccessorFactory, options.accessorFactory);

        assertSame("FieldFilter should be the one supplied to the builder",
                mockFieldFilter, options.fieldFilter);

        assertSame("MethodFilter should be the one supplied to the builder",
                mockMethodFilter, options.methodFilter);

        // Verify that unrelated options retain their defaults (null or zero).
        assertNull("Indent should be null by default", options.indent);
        assertEquals("Version should be the default (0)", 0, options.version);
    }
}
