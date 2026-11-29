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

/**
 * Tests for {@link ReadOptionsBuilder#getDefaultReadOptions()}.
 */
public class ReadOptionsBuilder_getDefaultReadOptions_1_SDTest {

    @Test
    public void testGetDefaultReadOptions() {
        // Obtain the default options twice and verify they are the same (singleton / cached) instance
        ReadOptions default1 = ReadOptionsBuilder.getDefaultReadOptions();
        ReadOptions default2 = ReadOptionsBuilder.getDefaultReadOptions();
        assertSame("Default ReadOptions should be the same instance", default1, default2);
        assertNotNull("Default ReadOptions must not be null", default1);

        // Verify the default factories are of the expected concrete types
        assertNotNull("ArrayFactory must be present", default1.getArrayFactory());
        assertTrue("ArrayFactory should be an instance of ArrayFactory",
                default1.getArrayFactory() instanceof ArrayFactory);

        assertNotNull("EnumClassFactory must be present", default1.getEnumClassFactory());
        assertTrue("EnumClassFactory should be an instance of EnumClassFactory",
                default1.getEnumClassFactory() instanceof EnumClassFactory);

        assertNotNull("ThrowableFactory must be present", default1.getThrowableFactory());
        assertTrue("ThrowableFactory should be an instance of ThrowableFactory",
                default1.getThrowableFactory() instanceof ThrowableFactory);

        // Verify the injector factory and its underlying method injector factory
        assertNotNull("InjectorFactory must be present", default1.getInjectorFactory());
        assertTrue("InjectorFactory should be an instance of InjectorFactory",
                default1.getInjectorFactory() instanceof InjectorFactory);
        // The default InjectorFactory is built with a MethodInjectorFactory
        InjectorFactory injectorFactory = default1.getInjectorFactory();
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
