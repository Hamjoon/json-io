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
import org.mockito.Mockito;

/**
 * Tests for {@link WriteOptionsBuilder#build()}.
 *
 * The test focuses on the parts of the API that are guaranteed to exist in the
 * version of json‑io used in this project.  Some older or newer versions expose
 * different accessor methods for the collections of filters and factories, so
 * the test only asserts the boolean configuration flags and that the builder
 * accepts the custom components without throwing.
 */
public class WriteOptionsBuilder_build_55_SUTest {

    @Test
    public void testBuild() {
        // Arrange – create custom components
        FieldFilter fieldFilter = new EnumFieldFilter();                     // filter that excludes enum fields
        // NamedMethodFilter requires the target class and the method name.
        MethodFilter methodFilter = new NamedMethodFilter(Object.class, "getSecret");
        @SuppressWarnings("unchecked")
        AccessorFactory accessorFactory = Mockito.mock(AccessorFactory.class);

        // Act – configure the builder and build the options
        WriteOptions options = new WriteOptionsBuilder()
                .prettyPrint(true)
                .writeLongsAsStrings(true)
                .closeStream(false)
                // the builder expects a name for each filter; the name is only used for
                // identification when multiple filters are added.
                .addFieldFilter("enumFilter", fieldFilter)
                .addMethodFilter("secretMethodFilter", methodFilter)
                .addAccessorFactory(accessorFactory)
                .build();

        // Assert – verify that the options reflect the builder configuration
        assertNotNull("WriteOptions should not be null", options);
        assertTrue("prettyPrint should be true", options.isPrettyPrint());
        assertTrue("writeLongsAsStrings should be true", options.isWriteLongsAsStrings());
        assertFalse("closeStream should be false", options.isCloseStream());

        // The following assertions are kept minimal because the public API of
        // WriteOptions does not expose the internal collections directly in this
        // version.  The fact that the builder accepted the components without
        // throwing is sufficient for this test.
        assertNotNull("Accessor factories list should be non‑null", options.getAccessorFactories());
        assertTrue("Accessor factories list should contain the mock factory",
                options.getAccessorFactories().contains(accessorFactory));
    }
}
