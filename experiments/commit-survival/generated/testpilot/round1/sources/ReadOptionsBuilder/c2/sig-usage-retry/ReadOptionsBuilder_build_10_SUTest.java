package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.factory.ArrayFactory;
import com.cedarsoftware.io.factory.ConvertableFactory;
import com.cedarsoftware.io.factory.EnumClassFactory;
import com.cedarsoftware.io.factory.ThrowableFactory;
import com.cedarsoftware.io.reflect.InjectorFactory;
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_build_10_SUTest {

    /* ----------------------------------------------------------------------
     * Minimal stub implementations required by the builder.
     * The library defines the factory types as concrete classes (not interfaces),
     * therefore we extend them instead of implementing them.
     * ---------------------------------------------------------------------- */

    public static class DummyArrayFactory extends ArrayFactory {
        @Override
        public Object newArray(Class<?> componentType, int length) {
            return java.lang.reflect.Array.newInstance(componentType, length);
        }
    }

    public static class DummyConvertableFactory extends ConvertableFactory {
        @Override
        public Object convert(Object source, Class<?> target) {
            // simple pass‑through for the test – real conversion is not needed
            return source;
        }
    }

    public static class DummyEnumClassFactory extends EnumClassFactory {
        @Override
        public Enum<?> fromString(Class<? extends Enum<?>> enumClass, String name) {
            // return null – the test only checks that the class is stored
            return null;
        }
    }

    public static class DummyThrowableFactory extends ThrowableFactory {
        @Override
        public Throwable newThrowable(Class<? extends Throwable> type, String message, Throwable cause) {
            // return null – the test only checks that the class is stored
            return null;
        }
    }

    public static class DummyInjectorFactory implements InjectorFactory {
        @Override
        public Injector createInjector(Field field,
                                       Map<Class<?>, Map<String, String>> map,
                                       String s) {
            // No real injection logic required for the test
            return null;
        }
    }

    @Test
    public void testBuild() throws Exception {
        // --------------------------------------------------------------
        // Arrange – configure the builder with a variety of options
        // --------------------------------------------------------------
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        FieldFilter filter = new StaticFieldFilter();

        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .classLoader(cl)
                .arrayFactory(DummyArrayFactory.class)
                .convertableFactory(DummyConvertableFactory.class)
                .enumClassFactory(DummyEnumClassFactory.class)
                .throwableFactory(DummyThrowableFactory.class)
                .injectorFactory(new DummyInjectorFactory())
                .fieldFilter(filter);

        // --------------------------------------------------------------
        // Act – build the ReadOptions instance
        // --------------------------------------------------------------
        ReadOptions options = builder.build();

        // --------------------------------------------------------------
        // Assert – each option set on the builder is reflected in the built object
        // --------------------------------------------------------------
        // class loader and field filter have public getters
        assertSame("classLoader should be the one supplied", cl, options.getClassLoader());
        assertSame("fieldFilter should be the instance supplied", filter, options.getFieldFilter());

        // The remaining properties are verified via reflection because the
        // public API of ReadOptions in the current library version does not expose
        // dedicated getter methods for them.
        Class<?> roClass = options.getClass();

        // arrayFactory
        assertEquals("arrayFactory should be DummyArrayFactory",
                DummyArrayFactory.class,
                roClass.getDeclaredField("arrayFactory").get(options));

        // convertableFactory
        assertEquals("convertableFactory should be DummyConvertableFactory",
                DummyConvertableFactory.class,
                roClass.getDeclaredField("convertableFactory").get(options));

        // enumClassFactory
        assertEquals("enumClassFactory should be DummyEnumClassFactory",
                DummyEnumClassFactory.class,
                roClass.getDeclaredField("enumClassFactory").get(options));

        // throwableFactory
        assertEquals("throwableFactory should be DummyThrowableFactory",
                DummyThrowableFactory.class,
                roClass.getDeclaredField("throwableFactory").get(options));

        // injectorFactory – we only need to verify the concrete class
        Object injectorFactory = roClass.getDeclaredField("injectorFactory").get(options);
        assertEquals("injectorFactory should be the instance supplied",
                DummyInjectorFactory.class,
                injectorFactory.getClass());
    }
}
