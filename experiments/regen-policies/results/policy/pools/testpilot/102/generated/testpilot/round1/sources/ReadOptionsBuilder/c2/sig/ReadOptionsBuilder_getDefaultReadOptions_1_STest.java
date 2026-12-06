package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.factory.ArrayFactory;
import com.cedarsoftware.io.factory.EnumClassFactory;
import com.cedarsoftware.io.factory.ThrowableFactory;
import com.cedarsoftware.io.reflect.InjectorFactory;
import com.cedarsoftware.io.reflect.factories.MethodInjectorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_getDefaultReadOptions_1_STest {

    @Test
    public void testGetDefaultReadOptions() {
        // Obtain the default ReadOptions instance
        ReadOptions options = ReadOptionsBuilder.getDefaultReadOptions();

        // Basic sanity checks
        assertNotNull("Default ReadOptions should not be null", options);

        // Verify that the default factories are present and of the expected concrete types
        assertNotNull("ArrayFactory should be set", options.getArrayFactory());
        assertTrue("ArrayFactory should be an instance of ArrayFactory",
                options.getArrayFactory() instanceof ArrayFactory);

        assertNotNull("EnumClassFactory should be set", options.getEnumClassFactory());
        assertTrue("EnumClassFactory should be an instance of EnumClassFactory",
                options.getEnumClassFactory() instanceof EnumClassFactory);

        assertNotNull("ThrowableFactory should be set", options.getThrowableFactory());
        assertTrue("ThrowableFactory should be an instance of ThrowableFactory",
                options.getThrowableFactory() instanceof ThrowableFactory);

        // Verify injector factory defaults
        InjectorFactory injectorFactory = options.getInjectorFactory();
        assertNotNull("InjectorFactory should be set", injectorFactory);
        // The default injector factory in json‑io is MethodInjectorFactory
        assertTrue("InjectorFactory should be an instance of MethodInjectorFactory",
                injectorFactory instanceof MethodInjectorFactory);

        // Verify that the default field filters contain the expected filters
        List<FieldFilter> filters = options.getFieldFilters();
        assertNotNull("FieldFilters list should not be null", filters);
        boolean hasEnumFilter = false;
        boolean hasStaticFilter = false;
        for (FieldFilter filter : filters) {
            if (filter instanceof EnumFieldFilter) {
                hasEnumFilter = true;
            }
            if (filter instanceof StaticFieldFilter) {
                hasStaticFilter = true;
            }
        }
        assertTrue("Default field filters should contain EnumFieldFilter", hasEnumFilter);
        assertTrue("Default field filters should contain StaticFieldFilter", hasStaticFilter);
    }
}
