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

import java.util.Collection;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_getDefaultReadOptions_1_STest {

    @Test
    public void testGetDefaultReadOptions() {
        // Obtain the default ReadOptions instance
        ReadOptions defaults = ReadOptionsBuilder.getDefaultReadOptions();

        // Basic sanity checks
        assertNotNull("Default ReadOptions should not be null", defaults);

        // Verify that the default factories are of the expected concrete types
        assertTrue("ArrayFactory should be an instance of ArrayFactory",
                defaults.getArrayFactory() instanceof ArrayFactory);
        assertTrue("EnumClassFactory should be an instance of EnumClassFactory",
                defaults.getEnumClassFactory() instanceof EnumClassFactory);
        assertTrue("RecordFactory should be an instance of RecordFactory",
                defaults.getRecordFactory() instanceof RecordFactory);
        assertTrue("ThrowableFactory should be an instance of ThrowableFactory",
                defaults.getThrowableFactory() instanceof ThrowableFactory);

        // Verify the default InjectorFactory
        InjectorFactory injectorFactory = defaults.getInjectorFactory();
        assertNotNull("InjectorFactory should not be null", injectorFactory);
        assertTrue("InjectorFactory should be an instance of MethodInjectorFactory",
                injectorFactory instanceof MethodInjectorFactory);

        // Verify the default field filters contain EnumFieldFilter and StaticFieldFilter
        Collection<?> fieldFilters = defaults.getFieldFilters();
        assertNotNull("Field filters collection should not be null", fieldFilters);
        assertTrue("Field filters should be a Collection", fieldFilters instanceof Collection);

        boolean hasEnumFilter = false;
        boolean hasStaticFilter = false;
        for (Object filter : fieldFilters) {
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
