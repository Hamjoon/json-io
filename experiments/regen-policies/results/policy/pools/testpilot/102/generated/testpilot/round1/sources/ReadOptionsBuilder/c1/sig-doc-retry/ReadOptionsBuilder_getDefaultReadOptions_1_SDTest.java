package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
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
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ReadOptionsBuilder_getDefaultReadOptions_1_SDTest {

    @Test
    public void testGetDefaultReadOptions() throws Exception {
        // Obtain the default options twice – they should be the same (singleton) instance
        ReadOptions defaultOpts1 = ReadOptionsBuilder.getDefaultReadOptions();
        ReadOptions defaultOpts2 = ReadOptionsBuilder.getDefaultReadOptions();

        assertNotNull("Default ReadOptions must not be null", defaultOpts1);
        assertSame("Default ReadOptions should be a shared immutable instance", defaultOpts1, defaultOpts2);

        // Verify that the default factories are the expected concrete implementations
        assertTrue("ArrayFactory should be the default",
                getField(defaultOpts1, "arrayFactory") instanceof ArrayFactory);
        assertTrue("EnumClassFactory should be the default",
                getField(defaultOpts1, "enumClassFactory") instanceof EnumClassFactory);
        assertTrue("ThrowableFactory should be the default",
                getField(defaultOpts1, "throwableFactory") instanceof ThrowableFactory);

        // Verify the default injector factory
        InjectorFactory injectorFactory = (InjectorFactory) getField(defaultOpts1, "injectorFactory");
        assertNotNull("InjectorFactory must not be null", injectorFactory);
        assertTrue("InjectorFactory should be MethodInjectorFactory by default",
                injectorFactory instanceof MethodInjectorFactory);

        // Verify the default field filters – they must contain EnumFieldFilter and StaticFieldFilter
        @SuppressWarnings("unchecked")
        List<FieldFilter> fieldFilters = (List<FieldFilter>) getField(defaultOpts1, "fieldFilters");
        assertNotNull("FieldFilters list must not be null", fieldFilters);
        assertThat("FieldFilters should contain EnumFieldFilter",
                fieldFilters, hasItem(instanceOf(EnumFieldFilter.class)));
        assertThat("FieldFilters should contain StaticFieldFilter",
                fieldFilters, hasItem(instanceOf(StaticFieldFilter.class)));

        // The list of field filters must be unmodifiable – attempts to add should throw
        try {
            fieldFilters.add(new FieldFilter() {
                @Override
                public boolean accept(Object target, java.lang.reflect.Field field) {
                    return true;
                }
            });
            fail("FieldFilters list should be unmodifiable and throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }

    /**
     * Helper that uses reflection to obtain a (possibly private) field value.
     */
    private static Object getField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
