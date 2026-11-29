package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addExcludedFields_40_STest {

    // Simple dummy classes used for the test
    static class Dummy {}
    static class Other {}

    @Test
    public void testAddExcludedFields() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a builder and add an initial map of excluded fields
        // -----------------------------------------------------------------
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        Map<Class<?>, Collection<String>> firstMap = new HashMap<>();
        firstMap.put(Dummy.class, new ArrayList<>(Arrays.asList("fieldA", "fieldB")));

        builder.addExcludedFields(firstMap);

        // -----------------------------------------------------------------
        // 2. Verify that the builder now contains the expected entries
        // -----------------------------------------------------------------
        Map<Class<?>, Collection<String>> internalMap = getInternalExcludedMap(builder);
        assertTrue("Builder should contain Dummy entry after first add", internalMap.containsKey(Dummy.class));
        assertEquals("Dummy should have exactly two excluded fields",
                new HashSet<>(Arrays.asList("fieldA", "fieldB")),
                new HashSet<>(internalMap.get(Dummy.class)));

        // -----------------------------------------------------------------
        // 3. Add a second map that adds a new field to Dummy and a new class
        // -----------------------------------------------------------------
        Map<Class<?>, Collection<String>> secondMap = new HashMap<>();
        secondMap.put(Dummy.class, Collections.singleton("fieldC"));
        secondMap.put(Other.class, Collections.singleton("otherField"));

        builder.addExcludedFields(secondMap);

        // -----------------------------------------------------------------
        // 4. Verify that the merge behaved correctly
        // -----------------------------------------------------------------
        internalMap = getInternalExcludedMap(builder);

        // Dummy should now contain three fields (A, B, C)
        assertTrue("Builder should still contain Dummy entry after second add", internalMap.containsKey(Dummy.class));
        assertEquals("Dummy should have three excluded fields after merge",
                new HashSet<>(Arrays.asList("fieldA", "fieldB", "fieldC")),
                new HashSet<>(internalMap.get(Dummy.class)));

        // Other should be present with its single field
        assertTrue("Builder should contain Other entry after second add", internalMap.containsKey(Other.class));
        assertEquals("Other should have exactly one excluded field",
                Collections.singleton("otherField"),
                new HashSet<>(internalMap.get(Other.class)));

        // -----------------------------------------------------------------
        // 5. Ensure that the original collections supplied to the method are not
        //    retained (i.e., the builder makes defensive copies)
        // -----------------------------------------------------------------
        // Modify the original collections after the call
        firstMap.get(Dummy.class).add("fieldX");
        secondMap.get(Dummy.class).add("fieldY");

        // The builder's internal state must remain unchanged
        internalMap = getInternalExcludedMap(builder);
        assertFalse("Builder's Dummy collection must not contain fieldX added later to original collection",
                internalMap.get(Dummy.class).contains("fieldX"));
        assertFalse("Builder's Dummy collection must not contain fieldY added later to original collection",
                internalMap.get(Dummy.class).contains("fieldY"));
    }

    /**
     * Retrieves the internal map of excluded fields from a {@link WriteOptionsBuilder}
     * instance.  The implementation of {@code WriteOptionsBuilder} may expose this
     * map via a public accessor or keep it in a private field with an implementation‑
     * specific name.  This helper first tries to call a public {@code getExcludedFields()}
     * method; if that method does not exist it falls back to reflection, locating the
     * first {@code Map}‑typed field (preferring one whose name contains "excluded").
     *
     * @param builder the WriteOptionsBuilder instance under test
     * @return the internal map of excluded fields
     * @throws Exception if reflection fails
     */
    @SuppressWarnings("unchecked")
    private Map<Class<?>, Collection<String>> getInternalExcludedMap(WriteOptionsBuilder builder) throws Exception {
        // 1. Prefer a public accessor if it exists
        try {
            Method accessor = WriteOptionsBuilder.class.getMethod("getExcludedFields");
            accessor.setAccessible(true);
            return (Map<Class<?>, Collection<String>>) accessor.invoke(builder);
        } catch (NoSuchMethodException ignored) {
            // continue to reflection fallback
        }

        // 2. Scan declared fields for a Map that likely holds the excluded fields
        for (Field field : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(field.getType())) {
                // Heuristic: field name contains "excluded"
                if (field.getName().toLowerCase().contains("excluded")) {
                    field.setAccessible(true);
                    return (Map<Class<?>, Collection<String>>) field.get(builder);
                }
            }
        }

        // 3. If the heuristic fails, return the first Map field we find
        for (Field field : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(field.getType())) {
                field.setAccessible(true);
                return (Map<Class<?>, Collection<String>>) field.get(builder);
            }
        }

        throw new NoSuchFieldException("Unable to locate the excluded fields map in WriteOptionsBuilder");
    }
}
