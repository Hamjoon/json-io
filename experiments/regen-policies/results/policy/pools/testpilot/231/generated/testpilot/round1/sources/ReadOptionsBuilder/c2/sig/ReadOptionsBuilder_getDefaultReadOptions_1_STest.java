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

import java.lang.reflect.Field;
import java.util.Collection;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_getDefaultReadOptions_1_STest {

    @Test
    public void testGetDefaultReadOptions() throws Exception {
        // Obtain the default ReadOptions instance
        ReadOptions defaults = ReadOptionsBuilder.getDefaultReadOptions();

        // Basic sanity checks
        assertNotNull("Default ReadOptions should not be null", defaults);

        // Verify that the default factories are of the expected concrete types
        assertTrue("ArrayFactory should be an instance of ArrayFactory",
                getField(defaults, "arrayFactory") instanceof ArrayFactory);
        assertTrue("EnumClassFactory should be an instance of EnumClassFactory",
                getField(defaults, "enumClassFactory") instanceof EnumClassFactory);
        assertTrue("RecordFactory should be an instance of RecordFactory",
                getField(defaults, "recordFactory") instanceof RecordFactory);
        assertTrue("ThrowableFactory should be an instance of ThrowableFactory",
                getField(defaults, "throwableFactory") instanceof ThrowableFactory);

        // Verify the default InjectorFactory
        Object injectorFactory = getField(defaults, "injectorFactory");
        assertNotNull("InjectorFactory should not be null", injectorFactory);
        assertTrue("InjectorFactory should be an instance of MethodInjectorFactory",
                injectorFactory instanceof MethodInjectorFactory);

        // Verify the default field filters contain EnumFieldFilter and StaticFieldFilter
        Object fieldFiltersObj = getField(defaults, "fieldFilters");
        assertNotNull("Field filters collection should not be null", fieldFiltersObj);
        assertTrue("Field filters should be a Collection", fieldFiltersObj instanceof Collection);
        @SuppressWarnings("unchecked")
        Collection<Object> fieldFilters = (Collection<Object>) fieldFiltersObj;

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

    /**
     * Utility method to retrieve a (possibly private) field value via reflection.
     *
     * @param target the object from which to read the field
     * @param name   the name of the field
     * @return the value of the field
     * @throws Exception if reflection fails
     */
    private static Object getField(Object target, String name) throws Exception {
        Field field = null;
        Class<?> cls = target.getClass();
        // Walk the class hierarchy to find the field
        while (cls != null) {
            try {
                field = cls.getDeclaredField(name);
                break;
            } catch (NoSuchFieldException e) {
                cls = cls.getSuperclass();
            }
        }
        if (field == null) {
            fail("Field '" + name + "' not found in class hierarchy of " + target.getClass());
        }
        field.setAccessible(true);
        return field.get(target);
    }
}
