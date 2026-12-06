package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.factory.ArrayFactory;
import com.cedarsoftware.io.factory.ConvertableFactory;
import com.cedarsoftware.io.factory.EnumClassFactory;
import com.cedarsoftware.io.factory.ThrowableFactory;
import com.cedarsoftware.io.reflect.InjectorFactory;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.CoreMatchers.instanceOf;

/**
 * Tests the {@code ReadOptionsBuilder#getDefaultReadOptions()} method.
 */
public class ReadOptionsBuilder_getDefaultReadOptions_1_STest {

    @Test
    public void testGetDefaultReadOptions() {
        // Obtain the default read options
        ReadOptions defaultOpts = ReadOptionsBuilder.getDefaultReadOptions();

        // Basic sanity checks
        assertNotNull("Default ReadOptions must not be null", defaultOpts);
        assertSame("ClassLoader should be the thread context ClassLoader",
                Thread.currentThread().getContextClassLoader(),
                defaultOpts.getClassLoader());

        // Verify that each factory is the expected default implementation
        assertThat("ArrayFactory should be the default ArrayFactory",
                defaultOpts.getArrayFactory(), instanceOf(ArrayFactory.class));

        assertThat("ConvertableFactory should be the default ConvertableFactory",
                defaultOpts.getConvertableFactory(), instanceOf(ConvertableFactory.class));

        assertThat("EnumClassFactory should be the default EnumClassFactory",
                defaultOpts.getEnumClassFactory(), instanceOf(EnumClassFactory.class));

        assertThat("ThrowableFactory should be the default ThrowableFactory",
                defaultOpts.getThrowableFactory(), instanceOf(ThrowableFactory.class));

        // Verify injector factory and field filter defaults
        assertThat("InjectorFactory should be the default InjectorFactory",
                defaultOpts.getInjectorFactory(), instanceOf(InjectorFactory.class));

        assertThat("FieldFilter should be the default StaticFieldFilter",
                defaultOpts.getFieldFilter(), instanceOf(StaticFieldFilter.class));

        // Verify MetaUtils default
        assertThat("MetaUtils should be the default MetaUtils",
                defaultOpts.getMetaUtils(), instanceOf(MetaUtils.class));
    }
}
