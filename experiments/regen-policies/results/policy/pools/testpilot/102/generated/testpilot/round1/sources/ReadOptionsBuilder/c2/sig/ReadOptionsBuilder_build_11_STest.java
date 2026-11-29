package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.factory.ArrayFactory;
import com.cedarsoftware.io.factory.EnumClassFactory;
import com.cedarsoftware.io.factory.ThrowableFactory;
import com.cedarsoftware.io.reflect.InjectorFactory;
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_build_11_STest {

    @Test
    public void testBuild() throws Exception {
        // Arrange – create a builder and configure a handful of options
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        ArrayFactory arrayFactory = new ArrayFactory();
        builder.withArrayFactory(arrayFactory);

        EnumClassFactory enumClassFactory = new EnumClassFactory();
        builder.withEnumClassFactory(enumClassFactory);

        ThrowableFactory throwableFactory = new ThrowableFactory();
        builder.withThrowableFactory(throwableFactory);

        // Use a simple mock‑like InjectorFactory (no external libraries required)
        InjectorFactory injectorFactory = new InjectorFactory() {
            @Override
            public Injector createInjector(Class<?> cls) {
                return null; // not used in this test
            }
        };
        builder.withInjectorFactory(injectorFactory);

        FieldFilter fieldFilter = new StaticFieldFilter();
        builder.withFieldFilter(fieldFilter);

        // Act – build two distinct ReadOptions instances
        ReadOptions opts1 = builder.build();
        ReadOptions opts2 = builder.build();

        // Assert – the builder never returns null
        assertNotNull("First ReadOptions instance must not be null", opts1);
        assertNotNull("Second ReadOptions instance must not be null", opts2);

        // Assert – each call to build returns a new object (builder is not caching)
        assertNotSame("Two builds should produce distinct ReadOptions objects", opts1, opts2);

        // Helper to fetch private fields via reflection
        java.util.function.BiConsumer<String, Object> assertFieldEquals = (fieldName, expected) -> {
            try {
                Field f = ReadOptions.class.getDeclaredField(fieldName);
                f.setAccessible(true);
                Object actual = f.get(opts1);
                assertSame("Field '" + fieldName + "' should contain the configured instance", expected, actual);
            } catch (NoSuchFieldException e) {
                fail("ReadOptions does not contain expected field: " + fieldName);
            } catch (IllegalAccessException e) {
                fail("Unable to access field '" + fieldName + "': " + e.getMessage());
            }
        };

        // Verify that the options contain the objects we supplied
        assertFieldEquals.accept("arrayFactory", arrayFactory);
        assertFieldEquals.accept("enumClassFactory", enumClassFactory);
        assertFieldEquals.accept("throwableFactory", throwableFactory);
        assertFieldEquals.accept("injectorFactory", injectorFactory);
        assertFieldEquals.accept("fieldFilter", fieldFilter);
    }
}
