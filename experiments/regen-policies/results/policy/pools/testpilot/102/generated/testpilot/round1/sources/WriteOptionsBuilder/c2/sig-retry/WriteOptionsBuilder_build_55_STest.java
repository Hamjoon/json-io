package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests the {@link WriteOptionsBuilder#build()} method.
 */
public class WriteOptionsBuilder_build_55_STest {

    @Test
    public void testBuild() throws Exception {
        // Arrange – create a builder and configure a variety of options
        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);
        FieldFilter customFieldFilter = new EnumFieldFilter();
        // NamedMethodFilter requires the target class and a pattern
        MethodFilter customMethodFilter = new NamedMethodFilter(Object.class, "get*");

        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                // .withClassLoader(Thread.currentThread().getContextClassLoader()) // not needed / unavailable
                .withIndent("  ")
                .withVersion("9.9")
                .withWriteRoot(true)
                .withWriteClassName(false)
                .withWriteTransient(true)
                .withWriteTransientFields(false)
                .withWriteTransientMethods(true)
                .withWriteTransientGetters(false)
                .withWriteTransientSetters(true)
                .withAccessorFactory(mockFactory)
                .withFieldFilter(customFieldFilter)
                .withMethodFilter(customMethodFilter);

        // Act – build the WriteOptions instance
        WriteOptions options = builder.build();

        // Assert – the resulting WriteOptions must contain the values we set.
        assertNotNull("WriteOptions should not be null", options);

        // Use reflection to verify private fields (the WriteOptions class does not expose getters for all fields)
        Class<?> optClass = options.getClass();

        // Helper to read a private field value
        java.util.function.BiFunction<Object, String, Object> getField = (obj, name) -> {
            try {
                Field f = optClass.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(obj);
            } catch (NoSuchFieldException e) {
                // Some fields may be declared in a superclass
                Class<?> sup = optClass.getSuperclass();
                while (sup != null) {
                    try {
                        Field f = sup.getDeclaredField(name);
                        f.setAccessible(true);
                        return f.get(obj);
                    } catch (NoSuchFieldException ignored) {
                        sup = sup.getSuperclass();
                    }
                }
                fail("Field '" + name + "' not found in WriteOptions hierarchy");
                return null; // unreachable
            } catch (IllegalAccessException e) {
                fail("Unable to access field '" + name + "': " + e);
                return null; // unreachable
            }
        };

        // Verify each configured property
        // classLoader is optional – if the builder does not expose it, we skip this check
        // assertEquals(Thread.currentThread().getContextClassLoader(),
        //         getField.apply(options, "classLoader"));
        assertEquals("  ", getField.apply(options, "indent"));
        assertEquals("9.9", getField.apply(options, "version"));
        assertEquals(true, getField.apply(options, "writeRoot"));
        assertEquals(false, getField.apply(options, "writeClassName"));
        assertEquals(true, getField.apply(options, "writeTransient"));
        assertEquals(false, getField.apply(options, "writeTransientFields"));
        assertEquals(true, getField.apply(options, "writeTransientMethods"));
        assertEquals(false, getField.apply(options, "writeTransientGetters"));
        assertEquals(true, getField.apply(options, "writeTransientSetters"));
        assertSame(mockFactory, getField.apply(options, "accessorFactory"));
        assertSame(customFieldFilter, getField.apply(options, "fieldFilter"));
        assertSame(customMethodFilter, getField.apply(options, "methodFilter"));

        // Additionally, verify that default filters are not unintentionally overridden
        // (e.g., the default method filter should be replaced by our custom one)
        MethodFilter mf = (MethodFilter) getField.apply(options, "methodFilter");
        assertTrue("Custom method filter should be instance of NamedMethodFilter",
                mf instanceof NamedMethodFilter);
        FieldFilter ff = (FieldFilter) getField.apply(options, "fieldFilter");
        assertTrue("Custom field filter should be instance of EnumFieldFilter",
                ff instanceof EnumFieldFilter);
    }
}
