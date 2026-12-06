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
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_build_11_STest {

    /** Simple enum used only for the EnumClassFactory test. */
    private enum TestEnum { A, B }

    @Test
    public void testBuild() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create a builder and configure a handful of options
        // ------------------------------------------------------------
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // ArrayFactory – requires the component class in its constructor
        ArrayFactory<Object> arrayFactory = new ArrayFactory<>(Object.class);
        builder.withArrayFactory(Object.class, arrayFactory);

        // EnumClassFactory – associate it with a concrete enum type
        EnumClassFactory enumClassFactory = new EnumClassFactory();
        builder.withEnumClassFactory(TestEnum.class, enumClassFactory);

        // ThrowableFactory – associate it with a concrete throwable type
        ThrowableFactory throwableFactory = new ThrowableFactory();
        builder.withThrowableFactory(RuntimeException.class, throwableFactory);

        // InjectorFactory – a minimal implementation that satisfies the
        // current abstract method signature.
        InjectorFactory injectorFactory = new InjectorFactory() {
            @Override
            public Injector createInjector(Field field,
                                           Map<Class<?>, Map<String, String>> map,
                                           String something) {
                // Not needed for this test – return null.
                return null;
            }
        };
        builder.withInjectorFactory(injectorFactory);

        // FieldFilter – use the provided static‑field filter implementation.
        FieldFilter fieldFilter = new StaticFieldFilter();
        builder.withFieldFilter(fieldFilter);

        // ------------------------------------------------------------
        // Act – build two distinct ReadOptions instances
        // ------------------------------------------------------------
        ReadOptions opts1 = builder.build();
        ReadOptions opts2 = builder.build();

        // ------------------------------------------------------------
        // Assert – basic sanity checks
        // ------------------------------------------------------------
        assertNotNull("First ReadOptions instance must not be null", opts1);
        assertNotNull("Second ReadOptions instance must not be null", opts2);
        assertNotSame("Two builds should produce distinct ReadOptions objects", opts1, opts2);

        // ------------------------------------------------------------
        // Helper to fetch private fields via reflection
        // ------------------------------------------------------------
        java.util.function.BiConsumer<String, Object> assertMapContains = (fieldName, expectedEntry) -> {
            try {
                Field f = ReadOptions.class.getDeclaredField(fieldName);
                f.setAccessible(true);
                @SuppressWarnings("unchecked")
                Map<Object, Object> map = (Map<Object, Object>) f.get(opts1);
                assertNotNull("Field '" + fieldName + "' should not be null", map);
                assertTrue("Field '" + fieldName + "' should contain the expected key/value pair",
                           map.containsValue(expectedEntry));
            } catch (NoSuchFieldException e) {
                fail("ReadOptions does not contain expected field: " + fieldName);
            } catch (IllegalAccessException e) {
                fail("Unable to access field '" + fieldName + "': " + e.getMessage());
            }
        };

        // ------------------------------------------------------------
        // Verify that the options contain the objects we supplied
        // ------------------------------------------------------------
        // The internal field names in ReadOptions (as of the current library version)
        // are maps for the factories; the field filter and injector factory are stored
        // directly.
        assertMapContains.accept("arrayFactories", arrayFactory);
        assertMapContains.accept("enumClassFactories", enumClassFactory);
        assertMapContains.accept("throwableFactories", throwableFactory);

        // Direct field checks for injectorFactory and fieldFilter
        java.util.function.BiConsumer<String, Object> assertFieldEquals = (fieldName, expected) -> {
            try {
                Field f = ReadOptions.class.getDeclaredField(fieldName);
                f.setAccessible(true);
                Object actual = f.get(opts1);
                assertSame("Field '" + fieldName + "' should contain the configured instance",
                           expected, actual);
            } catch (NoSuchFieldException e) {
                fail("ReadOptions does not contain expected field: " + fieldName);
            } catch (IllegalAccessException e) {
                fail("Unable to access field '" + fieldName + "': " + e.getMessage());
            }
        };

        assertFieldEquals.accept("injectorFactory", injectorFactory);
        assertFieldEquals.accept("fieldFilter", fieldFilter);
    }
}
