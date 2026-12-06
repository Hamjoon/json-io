package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.fail;

/**
 * Tests that {@link WriteOptionsBuilder#build()} returns a {@link WriteOptions}
 * instance whose internal collections are made unmodifiable.
 */
public class WriteOptionsBuilder_build_55_SBUTest {

    @Test
    public void testBuild() throws Exception {
        WriteOptions options = new WriteOptionsBuilder().build();

        // --- maps ------------------------------------------------------------
        assertUnmodifiableMap(getField(options, "fieldFilters"),
                "fieldFilters");

        assertUnmodifiableMap(getField(options, "methodFilters"),
                "methodFilters");

        assertUnmodifiableMap(getField(options, "includedFieldNames"),
                "includedFieldNames");

        assertUnmodifiableMap(getField(options, "excludedFieldNames"),
                "excludedFieldNames");

        assertUnmodifiableMap(getField(options, "aliasTypeNames"),
                "aliasTypeNames");

        assertUnmodifiableMap(getField(options, "customOptions"),
                "customOptions");

        assertUnmodifiableMap(getField(options, "accessorFactories"),
                "accessorFactories");

        assertUnmodifiableMap(getField(options, "nonStandardGetters"),
                "nonStandardGetters");

        assertUnmodifiableMap(getField(options, "customWrittenClasses"),
                "customWrittenClasses");

        // --- sets ------------------------------------------------------------
        assertUnmodifiableSet(getField(options, "notCustomWrittenClasses"),
                "notCustomWrittenClasses");

        assertUnmodifiableSet(getField(options, "nonRefClasses"),
                "nonRefClasses");
    }

    /**
     * Retrieves a private field from {@link WriteOptions} and makes it accessible.
     */
    @SuppressWarnings("unchecked")
    private <T> T getField(WriteOptions options, String fieldName) throws Exception {
        Field f = WriteOptions.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        return (T) f.get(options);
    }

    /**
     * Asserts that a map is unmodifiable by attempting a put operation.
     */
    private void assertUnmodifiableMap(Map<?, ?> map, String name) {
        try {
            map.put("testKey", new Object());
            fail(name + " should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }
    }

    /**
     * Asserts that a set is unmodifiable by attempting an add operation.
     */
    private void assertUnmodifiableSet(Set<?> set, String name) {
        try {
            set.add(new Object());
            fail(name + " should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }
    }
}
