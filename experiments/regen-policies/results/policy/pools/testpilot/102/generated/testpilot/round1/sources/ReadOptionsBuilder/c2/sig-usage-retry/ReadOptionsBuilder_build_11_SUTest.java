package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.factory.ArrayFactory;
import com.cedarsoftware.io.factory.EnumClassFactory;
import com.cedarsoftware.io.factory.ThrowableFactory;
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.reflect.InjectorFactory;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_build_11_SUTest {

    /** Simple enum used only for the purpose of the test. */
    private enum TestEnum { ONE, TWO }

    @Test
    public void testBuild() {
        // Arrange – create custom factories / filters
        // ArrayFactory requires the component type of the array it will create.
        ArrayFactory customArrayFactory = new ArrayFactory(Object[].class);

        // EnumClassFactory requires the enum class it will handle.
        EnumClassFactory customEnumFactory = new EnumClassFactory(TestEnum.class);

        // ThrowableFactory requires the throwable class it will handle.
        ThrowableFactory customThrowableFactory = new ThrowableFactory(RuntimeException.class);

        // Provide a minimal InjectorFactory implementation – the method signature
        // changed in newer versions of json‑io, so we implement the current one.
        InjectorFactory customInjectorFactory = new InjectorFactory() {
            @Override
            public Injector createInjector(Field field,
                                           Map<Class<?>, Map<String, String>> classToFieldMap,
                                           String name) {
                // Not needed for this test – return null.
                return null;
            }
        };

        FieldFilter enumFieldFilter = new EnumFieldFilter();
        FieldFilter staticFieldFilter = new StaticFieldFilter();

        // Act – build the ReadOptions with the custom components
        ReadOptions options = new ReadOptionsBuilder()
                .returnAsJsonObjects()
                .arrayFactory(Object[].class, customArrayFactory)
                .enumClassFactory(TestEnum.class, customEnumFactory)
                .throwableFactory(RuntimeException.class, customThrowableFactory)
                .injectorFactory(customInjectorFactory)
                .fieldFilter(enumFieldFilter)
                .fieldFilter(staticFieldFilter)
                .build();

        // Assert – verify that the built ReadOptions contains exactly what we supplied
        assertTrue("returnAsJsonObjects flag should be true", options.isReturnAsJsonObjects());

        assertSame("ArrayFactory should be the one supplied",
                customArrayFactory, options.getArrayFactory(Object[].class));
        assertSame("EnumClassFactory should be the one supplied",
                customEnumFactory, options.getEnumClassFactory(TestEnum.class));
        assertSame("ThrowableFactory should be the one supplied",
                customThrowableFactory, options.getThrowableFactory(RuntimeException.class));
        assertSame("InjectorFactory should be the one supplied",
                customInjectorFactory, options.getInjectorFactory());

        List<FieldFilter> filters = options.getFieldFilters();
        assertNotNull("FieldFilters list must not be null", filters);
        assertEquals("Exactly two field filters should be present", 2, filters.size());
        assertTrue("EnumFieldFilter should be present", filters.contains(enumFieldFilter));
        assertTrue("StaticFieldFilter should be present", filters.contains(staticFieldFilter));
    }
}
