package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.factory.ArrayFactory;
import com.cedarsoftware.io.factory.ConvertableFactory;
import com.cedarsoftware.io.factory.EnumClassFactory;
import com.cedarsoftware.io.factory.ThrowableFactory;
import com.cedarsoftware.io.reflect.InjectorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests that {@link ReadOptionsBuilder#build()} correctly transfers the
 * configuration supplied to the builder into the resulting {@link ReadOptions}
 * instance.
 */
public class ReadOptionsBuilder_build_10_SUTest {

    @Test
    public void testBuild() {
        // ----- arrange -------------------------------------------------------
        // create mock factories / filters so we can verify they are stored unchanged
        ArrayFactory arrayFactory = Mockito.mock(ArrayFactory.class);
        ConvertableFactory convertableFactory = Mockito.mock(ConvertableFactory.class);
        EnumClassFactory enumClassFactory = Mockito.mock(EnumClassFactory.class);
        ThrowableFactory throwableFactory = Mockito.mock(ThrowableFactory.class);
        InjectorFactory injectorFactory = Mockito.mock(InjectorFactory.class);
        FieldFilter fieldFilter = Mockito.mock(FieldFilter.class);

        ClassLoader testClassLoader = Thread.currentThread().getContextClassLoader();

        // configure the builder with a representative set of options
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .allowArrayClass(true)
                .allowClass(true)
                .allowMissingFields(true)
                .allowNan(true)
                .allowInfinity(true)
                .allowNonSerializable(true)
                .allowNonPublicFields(true)
                .allowNonPublicSetters(true)
                .allowNonPublicGetters(true)
                .allowNonPublicConstructors(true)
                .allowNonPublicMethods(true)
                .classLoader(testClassLoader)
                .arrayFactory(arrayFactory)
                .convertableFactory(convertableFactory)
                .enumClassFactory(enumClassFactory)
                .throwableFactory(throwableFactory)
                .injectorFactory(injectorFactory)
                .fieldFilter(fieldFilter);

        // ----- act -----------------------------------------------------------
        ReadOptions options = builder.build();

        // ----- assert --------------------------------------------------------
        assertNotNull("ReadOptions should not be null", options);

        // boolean flags
        assertTrue("allowArrayClass should be true", options.isAllowArrayClass());
        assertTrue("allowClass should be true", options.isAllowClass());
        assertTrue("allowMissingFields should be true", options.isAllowMissingFields());
        assertTrue("allowNan should be true", options.isAllowNan());
        assertTrue("allowInfinity should be true", options.isAllowInfinity());
        assertTrue("allowNonSerializable should be true", options.isAllowNonSerializable());
        assertTrue("allowNonPublicFields should be true", options.isAllowNonPublicFields());
        assertTrue("allowNonPublicSetters should be true", options.isAllowNonPublicSetters());
        assertTrue("allowNonPublicGetters should be true", options.isAllowNonPublicGetters());
        assertTrue("allowNonPublicConstructors should be true", options.isAllowNonPublicConstructors());
        assertTrue("allowNonPublicMethods should be true", options.isAllowNonPublicMethods());

        // factories / filters
        assertSame("ArrayFactory should be the one supplied to the builder", arrayFactory, options.getArrayFactory());
        assertSame("ConvertableFactory should be the one supplied to the builder", convertableFactory, options.getConvertableFactory());
        assertSame("EnumClassFactory should be the one supplied to the builder", enumClassFactory, options.getEnumClassFactory());
        assertSame("ThrowableFactory should be the one supplied to the builder", throwableFactory, options.getThrowableFactory());
        assertSame("InjectorFactory should be the one supplied to the builder", injectorFactory, options.getInjectorFactory());
        assertSame("FieldFilter should be the one supplied to the builder", fieldFilter, options.getFieldFilter());

        // class loader
        assertSame("ClassLoader should be the one supplied to the builder", testClassLoader, options.getClassLoader());
    }
}
