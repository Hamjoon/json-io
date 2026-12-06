package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.factory.ArrayFactory;
import com.cedarsoftware.io.factory.EnumClassFactory;
import com.cedarsoftware.io.factory.RecordFactory;
import com.cedarsoftware.io.factory.ThrowableFactory;
import com.cedarsoftware.io.reflect.InjectorFactory;
import com.cedarsoftware.io.reflect.factories.MethodInjectorFactory;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_getDefaultReadOptions_1_STest {

    @Test
    public void testGetDefaultReadOptions() {
        // Obtain the default read options
        ReadOptions options = ReadOptionsBuilder.getDefaultReadOptions();

        // Basic sanity checks
        assertNotNull("Default ReadOptions should not be null", options);

        // Verify that the default factories are of the expected concrete types.
        // In the current API the factories are exposed as public fields (no getters).
        assertTrue("ArrayFactory should be default",
                options.arrayFactory instanceof ArrayFactory);
        assertTrue("EnumClassFactory should be default",
                options.enumClassFactory instanceof EnumClassFactory);
        assertTrue("RecordFactory should be default",
                options.recordFactory instanceof RecordFactory);
        assertTrue("ThrowableFactory should be default",
                options.throwableFactory instanceof ThrowableFactory);

        // Verify the default injector factory
        InjectorFactory injectorFactory = options.injectorFactory;
        assertNotNull("InjectorFactory should not be null", injectorFactory);
        assertTrue("InjectorFactory should be MethodInjectorFactory by default",
                injectorFactory instanceof MethodInjectorFactory);

        // Verify the default field filters – the default set should contain at least the
        // static‑field filter and the enum‑field filter.
        assertNotNull("Field filters collection should not be null", options.fieldFilters);
        boolean hasStaticFilter = false;
        boolean hasEnumFilter = false;
        for (Object filter : options.fieldFilters) {
            if (filter instanceof StaticFieldFilter) {
                hasStaticFilter = true;
            }
            if (filter instanceof EnumFieldFilter) {
                hasEnumFilter = true;
            }
        }
        assertTrue("Default field filters should contain StaticFieldFilter", hasStaticFilter);
        assertTrue("Default field filters should contain EnumFieldFilter", hasEnumFilter);
    }
}
