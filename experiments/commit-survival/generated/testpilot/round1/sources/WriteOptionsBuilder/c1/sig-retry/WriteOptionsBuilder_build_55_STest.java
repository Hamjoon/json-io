package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link WriteOptionsBuilder#build()}.
 */
public class WriteOptionsBuilder_build_55_STest {

    @Test
    public void testBuild() {
        // ----- default build -------------------------------------------------
        // In the current version of json‑io the builder is instantiated via its
        // public constructor (there is no static builder() method).
        WriteOptions defaultOptions = new WriteOptionsBuilder().build();
        assertNotNull("The default WriteOptions instance must not be null", defaultOptions);

        // ----- custom build --------------------------------------------------
        // Create mocks for the components that can be injected into the builder.
        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);
        FieldFilter mockFieldFilter = Mockito.mock(FieldFilter.class);
        MethodFilter mockMethodFilter = Mockito.mock(MethodFilter.class);

        // Build a WriteOptions instance with the custom components.
        WriteOptions customOptions = new WriteOptionsBuilder()
                .withAccessorFactory(mockFactory)
                .withFieldFilter(mockFieldFilter)
                .withMethodFilter(mockMethodFilter)
                .build();

        // Verify that the custom components are the exact ones stored in the resulting options.
        // The WriteOptions class exposes the injected components as public fields
        // (accessorFactory, fieldFilter, methodFilter) in this version of the library.
        assertSame("AccessorFactory should be the one supplied to the builder",
                mockFactory, customOptions.accessorFactory);
        assertSame("FieldFilter should be the one supplied to the builder",
                mockFieldFilter, customOptions.fieldFilter);
        assertSame("MethodFilter should be the one supplied to the builder",
                mockMethodFilter, customOptions.methodFilter);
    }
}
