package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.factory.ArrayFactory;
import com.cedarsoftware.io.factory.EnumClassFactory;
import com.cedarsoftware.io.factory.ThrowableFactory;
import com.cedarsoftware.io.reflect.InjectorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ReadOptionsBuilder_build_11_SUTest {

    @Test
    public void testBuild() {
        // ----- arrange -------------------------------------------------------
        // create mock collaborators for the builder
        ArrayFactory mockArrayFactory = mock(ArrayFactory.class);
        EnumClassFactory mockEnumFactory = mock(EnumClassFactory.class);
        ThrowableFactory mockThrowableFactory = mock(ThrowableFactory.class);
        InjectorFactory mockInjectorFactory = mock(InjectorFactory.class);
        FieldFilter mockFieldFilter = mock(FieldFilter.class);

        // configure the builder with a mixture of defaults and custom values
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .returnAsJsonObjects()                     // enable JSON‑object return mode
                .arrayFactory(mockArrayFactory)            // custom array factory
                .enumClassFactory(mockEnumFactory)         // custom enum factory
                .throwableFactory(mockThrowableFactory)    // custom throwable factory
                .injectorFactory(mockInjectorFactory)      // custom injector factory
                .fieldFilter(mockFieldFilter);             // custom field filter

        // ----- act -----------------------------------------------------------
        ReadOptions options = builder.build();

        // ----- assert --------------------------------------------------------
        // the built object must not be null
        assertNotNull("ReadOptions should be created", options);

        // verify that the builder correctly propagated the flag
        assertTrue("returnAsJsonObjects flag should be true", options.isReturnAsJsonObjects());

        // verify that each custom component is stored unchanged
        assertSame("ArrayFactory should be the one supplied to the builder",
                mockArrayFactory, options.getArrayFactory());

        assertSame("EnumClassFactory should be the one supplied to the builder",
                mockEnumFactory, options.getEnumClassFactory());

        assertSame("ThrowableFactory should be the one supplied to the builder",
                mockThrowableFactory, options.getThrowableFactory());

        assertSame("InjectorFactory should be the one supplied to the builder",
                mockInjectorFactory, options.getInjectorFactory());

        // field filters are stored as an array; ensure our filter appears
        FieldFilter[] filters = options.getFieldFilters();
        assertNotNull("Field filters array must not be null", filters);
        assertEquals("Exactly one field filter should be present", 1, filters.length);
        assertSame("The field filter should be the one supplied to the builder",
                mockFieldFilter, filters[0]);

        // ----- additional sanity check ---------------------------------------
        // building a default options object should have sensible defaults
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        assertNotNull("Default ReadOptions should be created", defaultOptions);
        assertFalse("Default returnAsJsonObjects should be false",
                defaultOptions.isReturnAsJsonObjects());
        // default factories should not be null (library provides defaults)
        assertNotNull("Default ArrayFactory should be non‑null", defaultOptions.getArrayFactory());
        assertNotNull("Default EnumClassFactory should be non‑null", defaultOptions.getEnumClassFactory());
        assertNotNull("Default ThrowableFactory should be non‑null", defaultOptions.getThrowableFactory());
        assertNotNull("Default InjectorFactory should be non‑null", defaultOptions.getInjectorFactory());
        // default field filters may be empty but must not be null
        assertNotNull("Default field filters array must not be null", defaultOptions.getFieldFilters());
    }
}
