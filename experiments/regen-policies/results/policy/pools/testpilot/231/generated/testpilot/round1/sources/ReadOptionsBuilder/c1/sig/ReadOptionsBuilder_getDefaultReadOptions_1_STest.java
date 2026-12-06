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

        // Verify that the default factories are of the expected concrete types
        assertTrue("ArrayFactory should be default",
                options.getArrayFactory() instanceof ArrayFactory);
        assertTrue("EnumClassFactory should be default",
                options.getEnumClassFactory() instanceof EnumClassFactory);
        assertTrue("RecordFactory should be default",
                options.getRecordFactory() instanceof RecordFactory);
        assertTrue("ThrowableFactory should be default",
                options.getThrowableFactory() instanceof ThrowableFactory);

        // Verify the default injector factory
        InjectorFactory injectorFactory = options.getInjectorFactory();
        assertNotNull("InjectorFactory should not be null", injectorFactory);
        assertTrue("InjectorFactory should be MethodInjectorFactory by default",
                injectorFactory instanceof MethodInjectorFactory);

        // Verify the default field filters – the default set should contain at least the
        // static‑field filter and the enum‑field filter.
        assertNotNull("Field filters collection should not be null", options.getFieldFilters());
        boolean hasStaticFilter = false;
        boolean hasEnumFilter = false;
        for (Object filter : options.getFieldFilters()) {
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
