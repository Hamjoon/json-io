package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.factory.ArrayFactory;
import com.cedarsoftware.io.factory.EnumClassFactory;
import com.cedarsoftware.io.factory.ThrowableFactory;
import com.cedarsoftware.io.reflect.InjectorFactory;
import com.cedarsoftware.io.reflect.factories.MethodInjectorFactory;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests for {@link ReadOptionsBuilder#getDefaultReadOptions()}.
 */
public class ReadOptionsBuilder_getDefaultReadOptions_1_SDTest {

    /**
     * Helper that extracts a private field value via reflection.
     */
    @SuppressWarnings("unchecked")
    private static <T> T getPrivateField(Object target, String fieldName, Class<T> type) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            Object value = f.get(target);
            return type.cast(value);
        } catch (NoSuchFieldException e) {
            // Some versions expose the field with a different name (e.g., prefixed with "_").
            // Try a leading underscore as a fallback.
            try {
                Field f = target.getClass().getDeclaredField("_" + fieldName);
                f.setAccessible(true);
                Object value = f.get(target);
                return type.cast(value);
            } catch (Exception ex) {
                throw new AssertionError("Unable to access field '" + fieldName + "' on " + target.getClass(), ex);
            }
        } catch (Exception e) {
            throw new AssertionError("Unable to access field '" + fieldName + "' on " + target.getClass(), e);
        }
    }

    @Test
    public void testGetDefaultReadOptions() {
        // Obtain the default options twice and verify they are the same (singleton / cached) instance
        ReadOptions default1 = ReadOptionsBuilder.getDefaultReadOptions();
        ReadOptions default2 = ReadOptionsBuilder.getDefaultReadOptions();
        assertSame("Default ReadOptions should be the same instance", default1, default2);
        assertNotNull("Default ReadOptions must not be null", default1);

        // Verify the default factories are of the expected concrete types using reflection
        ArrayFactory arrayFactory = getPrivateField(default1, "arrayFactory", ArrayFactory.class);
        assertNotNull("ArrayFactory must be present", arrayFactory);
        assertTrue("ArrayFactory should be an instance of ArrayFactory", arrayFactory instanceof ArrayFactory);

        EnumClassFactory enumClassFactory = getPrivateField(default1, "enumClassFactory", EnumClassFactory.class);
        assertNotNull("EnumClassFactory must be present", enumClassFactory);
        assertTrue("EnumClassFactory should be an instance of EnumClassFactory", enumClassFactory instanceof EnumClassFactory);

        ThrowableFactory throwableFactory = getPrivateField(default1, "throwableFactory", ThrowableFactory.class);
        assertNotNull("ThrowableFactory must be present", throwableFactory);
        assertTrue("ThrowableFactory should be an instance of ThrowableFactory", throwableFactory instanceof ThrowableFactory);

        // Verify the injector factory and its underlying method injector factory
        InjectorFactory injectorFactory = getPrivateField(default1, "injectorFactory", InjectorFactory.class);
        assertNotNull("InjectorFactory must be present", injectorFactory);
        assertTrue("InjectorFactory should be an instance of InjectorFactory", injectorFactory instanceof InjectorFactory);

        // The default InjectorFactory is built with a MethodInjectorFactory
        assertNotNull("MethodInjectorFactory should be used internally", injectorFactory.getInjectorFactory());
        assertTrue("Internal injector should be a MethodInjectorFactory",
                injectorFactory.getInjectorFactory() instanceof MethodInjectorFactory);

        // Verify the default field filters list
        List<FieldFilter> filters = default1.getFieldFilters();
        assertNotNull("FieldFilters list must not be null", filters);
        // The default list should contain the Enum and Static field filters
        assertThat("FieldFilters should contain EnumFieldFilter",
                filters, Matchers.hasItem(Matchers.instanceOf(EnumFieldFilter.class)));
        assertThat("FieldFilters should contain StaticFieldFilter",
                filters, Matchers.hasItem(Matchers.instanceOf(StaticFieldFilter.class)));

        // Verify the list is unmodifiable – attempts to modify should throw UnsupportedOperationException
        try {
            filters.add(Mockito.mock(FieldFilter.class));
            fail("FieldFilters list should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }
}
