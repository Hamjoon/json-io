package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.factory.ArrayFactory;
import com.cedarsoftware.io.factory.EnumClassFactory;
import com.cedarsoftware.io.factory.ThrowableFactory;
import com.cedarsoftware.io.reflect.InjectorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_getDefaultReadOptions_1_STest {

    @Test
    public void testGetDefaultReadOptions() throws Exception {
        // Obtain the default ReadOptions instance
        ReadOptions defaults = ReadOptionsBuilder.getDefaultReadOptions();
        assertNotNull("Default ReadOptions should not be null", defaults);

        Class<?> roClass = defaults.getClass();

        // -----------------------------------------------------------------
        // Helper to fetch a field value via reflection (including private)
        // -----------------------------------------------------------------
        Object getFieldValue(String name) throws Exception {
            Field f = roClass.getDeclaredField(name);
            f.setAccessible(true);
            return f.get(defaults);
        }

        // Verify the ArrayFactory is present and of the correct type
        Object arrayFactory = getFieldValue("arrayFactory");
        assertNotNull("ArrayFactory should be non‑null", arrayFactory);
        assertTrue("ArrayFactory should be an instance of ArrayFactory",
                arrayFactory instanceof ArrayFactory);

        // Verify the EnumClassFactory is present and of the correct type
        Object enumFactory = getFieldValue("enumClassFactory");
        assertNotNull("EnumClassFactory should be non‑null", enumFactory);
        assertTrue("EnumClassFactory should be an instance of EnumClassFactory",
                enumFactory instanceof EnumClassFactory);

        // Verify the ThrowableFactory is present and of the correct type
        Object throwableFactory = getFieldValue("throwableFactory");
        assertNotNull("ThrowableFactory should be non‑null", throwableFactory);
        assertTrue("ThrowableFactory should be an instance of ThrowableFactory",
                throwableFactory instanceof ThrowableFactory);

        // Verify the InjectorFactory is present and of the correct type
        Object injectorFactory = getFieldValue("injectorFactory");
        assertNotNull("InjectorFactory should be non‑null", injectorFactory);
        assertTrue("InjectorFactory should be an instance of InjectorFactory",
                injectorFactory instanceof InjectorFactory);

        // Verify the default field filters contain the expected filters
        @SuppressWarnings("unchecked")
        List<FieldFilter> fieldFilters = (List<FieldFilter>) getFieldValue("fieldFilters");
        assertNotNull("FieldFilters list should be non‑null", fieldFilters);
        assertFalse("FieldFilters list should not be empty", fieldFilters.isEmpty());

        boolean hasEnumFilter = false;
        boolean hasStaticFilter = false;
        for (FieldFilter filter : fieldFilters) {
            if (filter instanceof EnumFieldFilter) {
                hasEnumFilter = true;
            }
            if (filter instanceof StaticFieldFilter) {
                hasStaticFilter = true;
            }
        }
        assertTrue("FieldFilters should contain an EnumFieldFilter", hasEnumFilter);
        assertTrue("FieldFilters should contain a StaticFieldFilter", hasStaticFilter);
    }
}
