package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.reflect.InjectorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ReadOptionsBuilder_build_11_SDUTest {

    /**
     * Helper that reads a (possibly private) field from an object via reflection.
     */
    private static Object getField(Object target, String name) {
        try {
            Field f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            return f.get(target);
        } catch (NoSuchFieldException e) {
            // try superclass (ReadOptions is a package‑private class that may extend another class)
            Class<?> sup = target.getClass().getSuperclass();
            while (sup != null) {
                try {
                    Field f = sup.getDeclaredField(name);
                    f.setAccessible(true);
                    return f.get(target);
                } catch (NoSuchFieldException ignored) {
                    sup = sup.getSuperclass();
                }
            }
            throw new AssertionError("Field '" + name + "' not found in " + target.getClass(), e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access field '" + name + "'", e);
        }
    }

    @Test
    public void testBuild() {
        // Arrange – create mocks and concrete objects for the builder
        InjectorFactory mockInjectorFactory = mock(InjectorFactory.class);
        FieldFilter customFilter = new StaticFieldFilter();
        ClassLoader customClassLoader = this.getClass().getClassLoader();

        // Act – configure the builder with a variety of options and build
        // The current version of ReadOptionsBuilder uses no‑argument “enable” methods.
        ReadOptions options = new ReadOptionsBuilder()
                .allowArrayFactory()               // enable array‑factory support
                .allowEnumClassFactory()           // enable enum‑class‑factory support
                .allowThrowableFactory()           // enable throwable‑factory support
                .returnAsJsonObjects()             // enable JSON‑object return mode
                .injectorFactory(mockInjectorFactory)
                .fieldFilter(customFilter)
                .classLoader(customClassLoader)
                .build();

        // Assert – the built ReadOptions reflects the configuration
        assertNotNull("ReadOptions should not be null", options);

        // Use reflection to verify the internal state (the public API may not expose getters)
        assertTrue("ArrayFactory should be allowed",
                (Boolean) getField(options, "allowArrayFactory"));
        assertTrue("EnumClassFactory should be allowed",
                (Boolean) getField(options, "allowEnumClassFactory"));
        assertTrue("ThrowableFactory should be allowed",
                (Boolean) getField(options, "allowThrowableFactory"));
        assertTrue("returnAsJsonObjects flag should be true",
                (Boolean) getField(options, "returnAsJsonObjects"));

        assertSame("InjectorFactory should be the one supplied",
                mockInjectorFactory, getField(options, "injectorFactory"));
        assertSame("FieldFilter should be the one supplied",
                customFilter, getField(options, "fieldFilter"));
        assertSame("ClassLoader should be the one supplied",
                customClassLoader, getField(options, "classLoader"));
    }
}
