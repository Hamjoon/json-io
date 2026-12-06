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
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_build_10_STest {

    @Test
    public void testBuild() throws Exception {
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

        // Act – configure the builder and build the options object.
        // The actual builder API uses the plain property names (no “with” prefix).
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .arrayFactory(arrayFactory)
                .convertableFactory(convertableFactory)
                .enumClassFactory(enumClassFactory)
                .throwableFactory(throwableFactory)
                .injector(injector)
                .injectorFactory(injectorFactory)
                .methodInjectorFactory(methodInjectorFactory)
                .fieldFilter(fieldFilter)
                .enumFieldFilter(enumFieldFilter)
                .staticFieldFilter(staticFieldFilter)
                .metaUtils(metaUtils);

        ReadOptions options = builder.build();

        // Assert – every supplied component is present in the built ReadOptions.
        // The ReadOptions class does not expose public getters, so we read the
        // fields via reflection.
        assertSame("ArrayFactory should be transferred",
                arrayFactory, getField(options, "arrayFactory"));
        assertSame("ConvertableFactory should be transferred",
                convertableFactory, getField(options, "convertableFactory"));
        assertSame("EnumClassFactory should be transferred",
                enumClassFactory, getField(options, "enumClassFactory"));
        assertSame("ThrowableFactory should be transferred",
                throwableFactory, getField(options, "throwableFactory"));
        assertSame("Injector should be transferred",
                injector, getField(options, "injector"));
        assertSame("InjectorFactory should be transferred",
                injectorFactory, getField(options, "injectorFactory"));
        assertSame("MethodInjectorFactory should be transferred",
                methodInjectorFactory, getField(options, "methodInjectorFactory"));
        assertSame("FieldFilter should be transferred",
                fieldFilter, getField(options, "fieldFilter"));
        assertSame("EnumFieldFilter should be transferred",
                enumFieldFilter, getField(options, "enumFieldFilter"));
        assertSame("StaticFieldFilter should be transferred",
                staticFieldFilter, getField(options, "staticFieldFilter"));
        assertSame("MetaUtils should be transferred",
                metaUtils, getField(options, "metaUtils"));
    }

    /**
     * Helper that uses reflection to read a (possibly private) field from an object.
     *
     * @param target the object containing the field
     * @param name   the field name
     * @param <T>    expected type
     * @return the field value
     * @throws RuntimeException if the field cannot be accessed
     */
    @SuppressWarnings("unchecked")
    private static <T> T getField(Object target, String name) {
        try {
            Field f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            return (T) f.get(target);
        } catch (Exception e) {
            throw new RuntimeException("Unable to access field '" + name + "' on " + target, e);
        }
    }
}
