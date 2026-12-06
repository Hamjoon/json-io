package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.factory.ArrayFactory;
import com.cedarsoftware.io.factory.ConvertableFactory;
import com.cedarsoftware.io.factory.EnumClassFactory;
import com.cedarsoftware.io.factory.ThrowableFactory;
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.reflect.InjectorFactory;
import com.cedarsoftware.io.reflect.factories.MethodInjectorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests that {@link ReadOptionsBuilder#build()} correctly transfers all
 * configuration values supplied to the builder into the resulting {@link ReadOptions}
 * instance.
 */
public class ReadOptionsBuilder_build_10_STest {

    @Test
    public void testBuild() {
        // Arrange – create mocks for every configurable component
        ArrayFactory arrayFactory = Mockito.mock(ArrayFactory.class);
        ConvertableFactory convertableFactory = Mockito.mock(ConvertableFactory.class);
        EnumClassFactory enumClassFactory = Mockito.mock(EnumClassFactory.class);
        ThrowableFactory throwableFactory = Mockito.mock(ThrowableFactory.class);
        Injector injector = Mockito.mock(Injector.class);
        InjectorFactory injectorFactory = Mockito.mock(InjectorFactory.class);
        MethodInjectorFactory methodInjectorFactory = Mockito.mock(MethodInjectorFactory.class);
        FieldFilter fieldFilter = Mockito.mock(FieldFilter.class);
        EnumFieldFilter enumFieldFilter = Mockito.mock(EnumFieldFilter.class);
        StaticFieldFilter staticFieldFilter = Mockito.mock(StaticFieldFilter.class);
        MetaUtils metaUtils = Mockito.mock(MetaUtils.class);

        // Act – configure the builder and build the options object
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .withArrayFactory(arrayFactory)
                .withConvertableFactory(convertableFactory)
                .withEnumClassFactory(enumClassFactory)
                .withThrowableFactory(throwableFactory)
                .withInjector(injector)
                .withInjectorFactory(injectorFactory)
                .withMethodInjectorFactory(methodInjectorFactory)
                .withFieldFilter(fieldFilter)
                .withEnumFieldFilter(enumFieldFilter)
                .withStaticFieldFilter(staticFieldFilter)
                .withMetaUtils(metaUtils);

        ReadOptions options = builder.build();

        // Assert – every supplied component is present in the built ReadOptions
        assertSame("ArrayFactory should be transferred", arrayFactory, options.getArrayFactory());
        assertSame("ConvertableFactory should be transferred", convertableFactory, options.getConvertableFactory());
        assertSame("EnumClassFactory should be transferred", enumClassFactory, options.getEnumClassFactory());
        assertSame("ThrowableFactory should be transferred", throwableFactory, options.getThrowableFactory());
        assertSame("Injector should be transferred", injector, options.getInjector());
        assertSame("InjectorFactory should be transferred", injectorFactory, options.getInjectorFactory());
        assertSame("MethodInjectorFactory should be transferred", methodInjectorFactory, options.getMethodInjectorFactory());
        assertSame("FieldFilter should be transferred", fieldFilter, options.getFieldFilter());
        assertSame("EnumFieldFilter should be transferred", enumFieldFilter, options.getEnumFieldFilter());
        assertSame("StaticFieldFilter should be transferred", staticFieldFilter, options.getStaticFieldFilter());
        assertSame("MetaUtils should be transferred", metaUtils, options.getMetaUtils());
    }
}
