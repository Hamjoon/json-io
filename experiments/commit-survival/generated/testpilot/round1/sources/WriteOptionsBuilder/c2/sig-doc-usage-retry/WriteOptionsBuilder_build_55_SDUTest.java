package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_build_55_SDUTest {

    @Test
    public void testBuild() throws Exception {
        // Arrange – configure a builder with a variety of options
        FieldFilter fieldFilter = new StaticFieldFilter();
        MethodFilter methodFilter = new DefaultMethodFilter();
        AccessorFactory accessorFactory = new GetMethodAccessorFactory();

        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .prettyPrint(true)
                .writeLongsAsStrings(true)
                .closeStream(false);

        // The current version of WriteOptionsBuilder does not expose setters for
        // fieldFilter, methodFilter and accessorFactory via a fluent API.
        // Use reflection to inject the desired values before building.
        setFieldValue(builder, "fieldFilter", fieldFilter);
        setFieldValue(builder, "methodFilter", methodFilter);
        setFieldValue(builder, "accessorFactory", accessorFactory);

        // Act – build the immutable WriteOptions instance
        WriteOptions options = builder.build();

        // Assert – the built instance reflects the builder's configuration
        assertTrue("prettyPrint should be true", (Boolean) getFieldValue(options, "prettyPrint"));
        assertTrue("writeLongsAsStrings should be true", (Boolean) getFieldValue(options, "writeLongsAsStrings"));
        assertFalse("closeStream should be false", (Boolean) getFieldValue(options, "closeStream"));
        assertSame("fieldFilter should be the one supplied", fieldFilter,
                getFieldValue(options, "fieldFilter"));
        assertSame("methodFilter should be the one supplied", methodFilter,
                getFieldValue(options, "methodFilter"));
        assertSame("accessorFactory should be the one supplied", accessorFactory,
                getFieldValue(options, "accessorFactory"));

        // The builder must be sealed after build – any further mutation should fail
        try {
            builder.prettyPrint(false);
            fail("Expected IllegalStateException when mutating a sealed builder");
        } catch (IllegalStateException expected) {
            // expected behaviour
        }
    }

    /**
     * Helper that uses reflection to read a (possibly private) field from an object.
     */
    @SuppressWarnings("unchecked")
    private static <T> T getFieldValue(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return (T) f.get(target);
    }

    /**
     * Helper that uses reflection to write a (possibly private) field on an object.
     */
    private static void setFieldValue(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }
}
