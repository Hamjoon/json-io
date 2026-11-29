package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.factory.ArrayFactory;
import com.cedarsoftware.io.factory.EnumClassFactory;
import com.cedarsoftware.io.factory.ThrowableFactory;
import com.cedarsoftware.io.reflect.InjectorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_getDefaultReadOptions_1_SBTest {

    @Test
    public void testGetDefaultReadOptions() {
        // Obtain the default read options twice
        ReadOptions opt1 = ReadOptionsBuilder.getDefaultReadOptions();
        ReadOptions opt2 = ReadOptionsBuilder.getDefaultReadOptions();

        // The default options should never be null
        assertNotNull("Default ReadOptions should not be null", opt1);
        assertNotNull("Second retrieval of Default ReadOptions should not be null", opt2);

        // The default options should be a singleton – the same instance each time
        assertSame("ReadOptionsBuilder.getDefaultReadOptions() should return the same instance", opt1, opt2);

        // Verify that the default factories are of the expected types
        assertTrue("ArrayFactory should be the default", opt1.getArrayFactory() instanceof ArrayFactory);
        assertTrue("EnumClassFactory should be the default", opt1.getEnumClassFactory() instanceof EnumClassFactory);
        assertTrue("ThrowableFactory should be the default", opt1.getThrowableFactory() instanceof ThrowableFactory);
        assertTrue("InjectorFactory should be the default", opt1.getInjectorFactory() instanceof InjectorFactory);

        // Verify that the default field filters list is not null and contains the expected default filters
        assertNotNull("Field filters list should not be null", opt1.getFieldFilters());
        // The default filters typically include static and enum field filters; check for at least one known type
        boolean hasStaticFilter = false;
        boolean hasEnumFilter = false;
        for (FieldFilter filter : opt1.getFieldFilters()) {
            if (filter.getClass().getSimpleName().equals("StaticFieldFilter")) {
                hasStaticFilter = true;
            }
            if (filter.getClass().getSimpleName().equals("EnumFieldFilter")) {
                hasEnumFilter = true;
            }
        }
        assertTrue("Default field filters should contain a StaticFieldFilter", hasStaticFilter);
        assertTrue("Default field filters should contain an EnumFieldFilter", hasEnumFilter);
    }
}
