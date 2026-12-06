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

import java.util.List;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_build_11_SUTest {

    @Test
    public void testBuild() {
        // Arrange – create custom factories / filters
        ArrayFactory customArrayFactory = new ArrayFactory();
        EnumClassFactory customEnumFactory = new EnumClassFactory();
        ThrowableFactory customThrowableFactory = new ThrowableFactory();

        InjectorFactory customInjectorFactory = new InjectorFactory() {
            @Override
            public Injector createInjector(Class<?> clazz) {
                // simple stub – not used in this test
                return null;
            }
        };

        FieldFilter enumFieldFilter = new EnumFieldFilter();
        FieldFilter staticFieldFilter = new StaticFieldFilter();

        // Act – build the ReadOptions with the custom components
        ReadOptions options = new ReadOptionsBuilder()
                .returnAsJsonObjects()
                .arrayFactory(customArrayFactory)
                .enumClassFactory(customEnumFactory)
                .throwableFactory(customThrowableFactory)
                .injectorFactory(customInjectorFactory)
                .fieldFilter(enumFieldFilter)
                .fieldFilter(staticFieldFilter)
                .build();

        // Assert – verify that the built ReadOptions contains exactly what we supplied
        assertTrue("returnAsJsonObjects flag should be true", options.isReturnAsJsonObjects());

        assertSame("ArrayFactory should be the one supplied", customArrayFactory, options.getArrayFactory());
        assertSame("EnumClassFactory should be the one supplied", customEnumFactory, options.getEnumClassFactory());
        assertSame("ThrowableFactory should be the one supplied", customThrowableFactory, options.getThrowableFactory());
        assertSame("InjectorFactory should be the one supplied", customInjectorFactory, options.getInjectorFactory());

        List<FieldFilter> filters = options.getFieldFilters();
        assertNotNull("FieldFilters list must not be null", filters);
        assertEquals("Exactly two field filters should be present", 2, filters.size());
        assertTrue("EnumFieldFilter should be present", filters.contains(enumFieldFilter));
        assertTrue("StaticFieldFilter should be present", filters.contains(staticFieldFilter));
    }
}
