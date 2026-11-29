package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Tests that {@link WriteOptionsBuilder#build()} returns a {@link WriteOptions}
 * instance whose internal collections are wrapped as unmodifiable and that the
 * {@code clearCaches()} method is invoked (the latter is indirectly verified by
 * the fact that the collections are replaced – if they were not cleared the
 * builder would retain mutable references).
 */
public class WriteOptionsBuilder_build_55_SBUTest {

    @Test
    public void testBuild() throws Exception {
        // Create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // --------------------------------------------------------------------
        // 1. Populate the builder's internal WriteOptions with mutable collections
        // --------------------------------------------------------------------
        // Access the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Helper mutable collections
        Map<String, Object> mutableMap = new HashMap<>();
        mutableMap.put("key", "value");
        Set<String> mutableSet = new HashSet<>();
        mutableSet.add("elem");

        // Populate every collection that the builder later makes unmodifiable
        setField(options, "includedFieldNames", mutableMap);
        setField(options, "nonStandardGetters", mutableMap);
        setField(options, "aliasTypeNames", mutableMap);
        setField(options, "notCustomWrittenClasses", mutableSet);
        setField(options, "nonRefClasses", mutableSet);
        setField(options, "excludedFieldNames", mutableMap);
        setField(options, "fieldFilters", mutableMap);
        setField(options, "methodFilters", mutableMap);
        setField(options, "accessorFactories", mutableMap);
        setField(options, "customWrittenClasses", mutableMap);
        setField(options, "customOptions", mutableMap);

        // --------------------------------------------------------------------
        // 2. Build the WriteOptions instance
        // --------------------------------------------------------------------
        WriteOptions result = builder.build();

        // --------------------------------------------------------------------
        // 3. Verify that each collection is now unmodifiable
        // --------------------------------------------------------------------
        assertUnmodifiableMap(result, "includedFieldNames");
        assertUnmodifiableMap(result, "nonStandardGetters");
        assertUnmodifiableMap(result, "aliasTypeNames");
        assertUnmodifiableSet(result, "notCustomWrittenClasses");
        assertUnmodifiableSet(result, "nonRefClasses");
        assertUnmodifiableMap(result, "excludedFieldNames");
        assertUnmodifiableMap(result, "fieldFilters");
        assertUnmodifiableMap(result, "methodFilters");
        assertUnmodifiableMap(result, "accessorFactories");
        assertUnmodifiableMap(result, "customWrittenClasses");
        assertUnmodifiableMap(result, "customOptions");
    }

    // ------------------------------------------------------------------------
    // Helper methods
    // ------------------------------------------------------------------------

    /**
     * Sets a private field on the given target object.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    /**
     * Asserts that the named field on the WriteOptions instance is an
     * unmodifiable Map (i.e., any mutating operation throws
     * UnsupportedOperationException).
     */
    @SuppressWarnings("unchecked")
    private static void assertUnmodifiableMap(WriteOptions options, String fieldName) throws Exception {
        Field f = options.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        Object fieldValue = f.get(options);
        assertTrue("Field '" + fieldName + "' should be a Map", fieldValue instanceof Map);
        Map<Object, Object> map = (Map<Object, Object>) fieldValue;

        // The map should be unmodifiable – attempting to put should fail
        try {
            map.put("newKey", "newValue");
            fail("Expected UnsupportedOperationException when modifying map field '" + fieldName + "'");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Also verify that the map is indeed the unmodifiable wrapper
        assertTrue("Map field '" + fieldName + "' should be wrapped by Collections.unmodifiableMap",
                map.getClass().getName().contains("UnmodifiableMap"));
    }

    /**
     * Asserts that the named field on the WriteOptions instance is an
     * unmodifiable Set (i.e., any mutating operation throws
     * UnsupportedOperationException).
     */
    @SuppressWarnings("unchecked")
    private static void assertUnmodifiableSet(WriteOptions options, String fieldName) throws Exception {
        Field f = options.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        Object fieldValue = f.get(options);
        assertTrue("Field '" + fieldName + "' should be a Set", fieldValue instanceof Set);
        Set<Object> set = (Set<Object>) fieldValue;

        // The set should be unmodifiable – attempting to add should fail
        try {
            set.add("newElement");
            fail("Expected UnsupportedOperationException when modifying set field '" + fieldName + "'");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Verify wrapper type
        assertTrue("Set field '" + fieldName + "' should be wrapped by Collections.unmodifiableSet",
                set.getClass().getName().contains("UnmodifiableSet"));
    }
}
