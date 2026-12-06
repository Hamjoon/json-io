package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.fail;

/**
 * Tests that {@link WriteOptionsBuilder#build()} returns a {@link WriteOptions}
 * whose internal collections are immutable (unmodifiable) as required by the
 * builder contract.
 */
public class WriteOptionsBuilder_build_57_SBDUTest {

    @Test
    public void testBuild() throws Exception {
        // ------------------------------------------------------------
        // Arrange – configure a builder with a handful of mutable options
        // ------------------------------------------------------------
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // add a field filter
        builder.fieldFilter(String.class, new EnumFieldFilter());

        // add a method filter
        builder.methodFilter(String.class, new DefaultMethodFilter());

        // add an accessor factory
        AccessorFactory accessorFactory = new GetMethodAccessorFactory();
        builder.accessorFactory(accessorFactory);

        // add a custom option
        builder.customOption("myOption", "myValue");

        // ------------------------------------------------------------
        // Act – build the immutable WriteOptions instance
        // ------------------------------------------------------------
        WriteOptions options = builder.build();

        // ------------------------------------------------------------
        // Assert – each collection that should be immutable throws
        // UnsupportedOperationException when a mutating operation is attempted.
        // ------------------------------------------------------------
        // maps
        assertUnmodifiableMap(options, "fieldFilters");
        assertUnmodifiableMap(options, "methodFilters");
        assertUnmodifiableMap(options, "accessorFactories");
        assertUnmodifiableMap(options, "customOptions");
        assertUnmodifiableMap(options, "includedFieldNames");
        assertUnmodifiableMap(options, "excludedFieldNames");
        assertUnmodifiableMap(options, "aliasTypeNames");
        // sets (or ClassValueSet which implements Set)
        assertUnmodifiableSet(options, "notCustomWrittenClasses");
        assertUnmodifiableSet(options, "nonRefClasses");
        // nonStandardGetters is a ClassValueMap, but we treat it as a map
        assertUnmodifiableMap(options, "nonStandardGetters");
    }

    /**
     * Helper that verifies a field of type {@link Map} is unmodifiable.
     */
    private void assertUnmodifiableMap(Object target, String fieldName) throws Exception {
        Field f = getDeclaredField(target, fieldName);
        @SuppressWarnings("unchecked")
        Map<Object, Object> map = (Map<Object, Object>) f.get(target);
        try {
            map.put(new Object(), new Object());
            fail("Map field '" + fieldName + "' should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }
    }

    /**
     * Helper that verifies a field of type {@link Set} is unmodifiable.
     */
    private void assertUnmodifiableSet(Object target, String fieldName) throws Exception {
        Field f = getDeclaredField(target, fieldName);
        @SuppressWarnings("unchecked")
        Set<Object> set = (Set<Object>) f.get(target);
        try {
            set.add(new Object());
            fail("Set field '" + fieldName + "' should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }
    }

    /**
     * Retrieves a declared field (including private) from the given object,
     * makes it accessible, and returns it.
     */
    private Field getDeclaredField(Object target, String fieldName) throws NoSuchFieldException {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f;
    }
}
