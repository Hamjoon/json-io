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

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_getDefaultReadOptions_1_STest {

    @Test
    public void testGetDefaultReadOptions() throws Exception {
        // Obtain the default ReadOptions instance
        ReadOptions options = ReadOptionsBuilder.getDefaultReadOptions();

        // Basic sanity check
        assertNotNull("Default ReadOptions should not be null", options);

        // -----------------------------------------------------------------
        // The public API of ReadOptions exposes the *class* of the factories,
        // not the factory instances themselves.  Verify that the default
        // factory classes are present and are assignable from the expected
        // concrete types.
        // -----------------------------------------------------------------
        Class<? extends ArrayFactory> arrayFactoryClass = options.getArrayFactoryClass();
        assertNotNull("ArrayFactory class should be set", arrayFactoryClass);
        assertTrue("ArrayFactory class should be assignable from ArrayFactory",
                ArrayFactory.class.isAssignableFrom(arrayFactoryClass));

        Class<? extends EnumClassFactory> enumFactoryClass = options.getEnumClassFactoryClass();
        assertNotNull("EnumClassFactory class should be set", enumFactoryClass);
        assertTrue("EnumClassFactory class should be assignable from EnumClassFactory",
                EnumClassFactory.class.isAssignableFrom(enumFactoryClass));

        Class<? extends ThrowableFactory> throwableFactoryClass = options.getThrowableFactoryClass();
        assertNotNull("ThrowableFactory class should be set", throwableFactoryClass);
        assertTrue("ThrowableFactory class should be assignable from ThrowableFactory",
                ThrowableFactory.class.isAssignableFrom(throwableFactoryClass));

        // -----------------------------------------------------------------
        // Injector factory defaults – the default is MethodInjectorFactory.
        // -----------------------------------------------------------------
        Class<? extends InjectorFactory> injectorFactoryClass = options.getInjectorFactoryClass();
        assertNotNull("InjectorFactory class should be set", injectorFactoryClass);
        assertTrue("InjectorFactory should be an instance of MethodInjectorFactory",
                MethodInjectorFactory.class.isAssignableFrom(injectorFactoryClass));

        // -----------------------------------------------------------------
        // Field filters – the fieldFilters list is not part of the public API,
        // so we obtain it via reflection.
        // -----------------------------------------------------------------
        Field filtersField = ReadOptions.class.getDeclaredField("fieldFilters");
        filtersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<FieldFilter> filters = (List<FieldFilter>) filtersField.get(options);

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
