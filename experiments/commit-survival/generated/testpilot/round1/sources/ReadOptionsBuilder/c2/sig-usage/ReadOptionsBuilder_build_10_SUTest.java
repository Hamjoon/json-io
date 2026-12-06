package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.factory.ArrayFactory;
import com.cedarsoftware.io.factory.ConvertableFactory;
import com.cedarsoftware.io.factory.EnumClassFactory;
import com.cedarsoftware.io.factory.ThrowableFactory;
import com.cedarsoftware.io.reflect.InjectorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_build_10_SUTest {

    // Minimal stub implementations required by the builder
    public static class DummyArrayFactory implements ArrayFactory {
        @Override
        public Object newArray(Class<?> componentType, int length) {
            return java.lang.reflect.Array.newInstance(componentType, length);
        }
    }

    public static class DummyConvertableFactory implements ConvertableFactory {
        @Override
        public Object convert(Object source, Class<?> target) {
            return null;
        }
    }

    public static class DummyEnumClassFactory implements EnumClassFactory {
        @Override
        public Enum<?> fromString(Class<? extends Enum<?>> enumClass, String name) {
            return null;
        }
    }

    public static class DummyThrowableFactory implements ThrowableFactory {
        @Override
        public Throwable newThrowable(Class<? extends Throwable> type, String message, Throwable cause) {
            return null;
        }
    }

    public static class DummyInjectorFactory implements InjectorFactory {
        @Override
        public Injector newInjector(Class<?> targetClass) {
            return null;
        }
    }

    @Test
    public void testBuild() {
        // Arrange – configure the builder with a variety of options
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        FieldFilter filter = new StaticFieldFilter();

        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .allowArray(true)
                .allowNonPublicFields(false)
                .classLoader(cl)
                .arrayFactory(DummyArrayFactory.class)
                .convertableFactory(DummyConvertableFactory.class)
                .enumClassFactory(DummyEnumClassFactory.class)
                .throwableFactory(DummyThrowableFactory.class)
                .injectorFactory(new DummyInjectorFactory())
                .fieldFilter(filter);

        // Act – build the ReadOptions instance
        ReadOptions options = builder.build();

        // Assert – each option set on the builder is reflected in the built object
        assertTrue("allowArray should be true", options.isAllowArray());
        assertFalse("allowNonPublicFields should be false", options.isAllowNonPublicFields());
        assertSame("classLoader should be the one supplied", cl, options.getClassLoader());

        assertEquals("arrayFactory should be DummyArrayFactory",
                DummyArrayFactory.class, options.getArrayFactory());
        assertEquals("convertableFactory should be DummyConvertableFactory",
                DummyConvertableFactory.class, options.getConvertableFactory());
        assertEquals("enumClassFactory should be DummyEnumClassFactory",
                DummyEnumClassFactory.class, options.getEnumClassFactory());
        assertEquals("throwableFactory should be DummyThrowableFactory",
                DummyThrowableFactory.class, options.getThrowableFactory());

        assertSame("injectorFactory should be the instance supplied", 
                DummyInjectorFactory.class, options.getInjectorFactory().getClass());

        assertSame("fieldFilter should be the instance supplied", filter, options.getFieldFilter());
    }
}
