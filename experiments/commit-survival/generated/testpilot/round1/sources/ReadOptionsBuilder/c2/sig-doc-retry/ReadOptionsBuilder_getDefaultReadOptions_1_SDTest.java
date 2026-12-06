package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.factory.ArrayFactory;
import com.cedarsoftware.io.factory.ConvertableFactory;
import com.cedarsoftware.io.factory.EnumClassFactory;
import com.cedarsoftware.io.factory.ThrowableFactory;
import com.cedarsoftware.io.reflect.InjectorFactory;
import com.cedarsoftware.io.reflect.factories.MethodInjectorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import org.junit.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_getDefaultReadOptions_1_SDTest {

    @Test
    public void testGetDefaultReadOptions() {
        // Obtain the default ReadOptions instance
        ReadOptions defaultOptions = ReadOptionsBuilder.getDefaultReadOptions();

        // Basic sanity checks
        assertNotNull("Default ReadOptions must not be null", defaultOptions);
        assertTrue("Returned object must be an instance of ReadOptions",
                defaultOptions instanceof ReadOptions);

        /* -----------------------------------------------------------------
         * The public API of ReadOptions in the version used by the tests does
         * not expose the internal collections via the old getFactories(),
         * getInjectorFactory() and getFieldFilters() methods.  Instead the
         * current API provides accessor methods named factories(), injectorFactory()
         * and fieldFilters().  The test is written against those methods.
         * ----------------------------------------------------------------- */

        // Verify that the default options are immutable – attempts to modify
        // the internal factories map must throw an UnsupportedOperationException.
        Map<Class<?>, Object> factories = defaultOptions.factories();
        assertNotNull("Factories map must be present", factories);
        try {
            // The map is unmodifiable, any put attempt must fail.
            factories.put(ArrayFactory.class, new Object());
            fail("Factories map should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // Verify that the default factories contain the expected built‑in factories.
        Set<Class<?>> factoryKeys = factories.keySet();
        assertTrue("Default factories must contain ArrayFactory",
                factoryKeys.contains(ArrayFactory.class));
        assertTrue("Default factories must contain ConvertableFactory",
                factoryKeys.contains(ConvertableFactory.class));
        assertTrue("Default factories must contain EnumClassFactory",
                factoryKeys.contains(EnumClassFactory.class));
        assertTrue("Default factories must contain ThrowableFactory",
                factoryKeys.contains(ThrowableFactory.class));

        // Verify that the default injector factory is the standard MethodInjectorFactory
        InjectorFactory injectorFactory = defaultOptions.injectorFactory();
        assertNotNull("InjectorFactory must be present", injectorFactory);
        assertEquals("Default injector factory should be MethodInjectorFactory",
                MethodInjectorFactory.class, injectorFactory.getClass());

        // Verify that the default field filters contain the two standard filters
        Set<FieldFilter> fieldFilters = defaultOptions.fieldFilters();
        assertNotNull("FieldFilters set must be present", fieldFilters);
        boolean hasEnumFilter = fieldFilters.stream()
                .anyMatch(f -> f.getClass().equals(EnumFieldFilter.class));
        boolean hasStaticFilter = fieldFilters.stream()
                .anyMatch(f -> f.getClass().equals(StaticFieldFilter.class));
        assertTrue("Default field filters must contain EnumFieldFilter", hasEnumFilter);
        assertTrue("Default field filters must contain StaticFieldFilter", hasStaticFilter);

        // Verify that repeated calls return the same (cached) instance
        ReadOptions secondCall = ReadOptionsBuilder.getDefaultReadOptions();
        assertSame("Subsequent calls should return the same default instance",
                defaultOptions, secondCall);
    }
}
