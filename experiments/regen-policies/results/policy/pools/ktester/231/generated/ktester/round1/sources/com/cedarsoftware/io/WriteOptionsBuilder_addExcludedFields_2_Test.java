package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import java.util.*;
import java.lang.reflect.Field;
// import com.cedarsoftware.io.reflect.MethodAccessor;
import java.lang.reflect.Method;
// import com.cedarsoftware.io.reflect.FieldAccessor;
// import com.cedarsoftware.io.reflect.MethodAccessor;
// import com.cedarsoftware.io.reflect.FieldAccessor;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class WriteOptionsBuilder_addExcludedFields_2_Test {

    /**
     * Map that stores, per class, the set of field names that must be excluded.
     */
    private final Map<Class<?>, Set<String>> excludedFields = new HashMap<>();

    /**
     * Simple POJO used for the accessor verification test.
     */
    public static class Example {

        public int value;

        public int getValue() {
            return value;
        }
    }

    /**
     * Dummy classes used as map keys in the various test scenarios.
     */
    public static class TestClassA {
    }

    public static class TestClassB {
    }

    public static class TestClassC {
    }

    public static class TestClassD {
    }

    public static class TestClassE {
    }

    /**
     * Helper class mirroring the behaviour of the real {@link WriteOptions}
     * but exposing the accessor list for the test. This is only needed because
     * the real WriteOptions class does not expose a public method to obtain
     * the accessors. The implementation follows the library's logic.
     */
//     private static class WriteOptions extends com.cedarsoftware.io.WriteOptions {

        WriteOptions(Map<Class<?>, Set<String>> excludedFields) {
            super(excludedFields);
        }

        /**
         * Returns the list of {@link Accessor}s that should be used when writing the
         * supplied class. Method accessors (getters) are always included; field
         * accessors are omitted when the field name appears in the excluded‑field
         * map for the class.
         *
         * @param clazz the class whose accessors are required
         * @return list of accessors (may be empty but never {@code null})
         */
//         List<Accessor> getAccessorsForClass(Class<?> clazz) {
//             List<Accessor> result = new ArrayList<>();
//             // Add method (getter) accessors – they are never excluded.
//             for (Method method : clazz.getMethods()) {
//                 if (isGetter(method)) {
//                     result.add(new MethodAccessor(method));
//                 }
//             }
//             // Add field accessors unless the field name is excluded for this class.
//             Set<String> excluded = super.excludedFields.getOrDefault(clazz, Collections.emptySet());
//             for (Field field : clazz.getDeclaredFields()) {
//                 if (!excluded.contains(field.getName())) {
//                     result.add(new FieldAccessor(field));
//                 }
//             }
//             return result;
//         }

        private static boolean isGetter(Method m) {
            return m.getParameterCount() == 0 && !void.class.equals(m.getReturnType()) && m.getName().startsWith("get") && m.getName().length() > 3;
        }
    }

    /**
     * Builds a {@link WriteOptions} instance that contains the information
     * supplied to this builder.
     *
     * @return a new {@link WriteOptions}
     */
    public WriteOptions build() {
        // Defensive copy – the WriteOptions must not be able to modify the builder's map
        Map<Class<?>, Set<String>> copy = new HashMap<>();
        excludedFields.forEach((k, v) -> copy.put(k, new HashSet<>(v)));
        return new WriteOptions(copy);
    }

    /**
     * Helper that extracts the (presumably) private map that stores the per‑builder
     * excluded field names. The exact field name is not part of the public API,
     * therefore reflection is used.
     */
    @SuppressWarnings("unchecked")
    private static Map<Class<?>, Set<String>> getInternalExcludedMap(WriteOptionsBuilder builder) {
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                try {
                    Object value = f.get(builder);
                    if (value != null) {
                        return (Map<Class<?>, Set<String>>) value;
                    }
                } catch (IllegalAccessException e) {
                    fail("Unable to access internal map via reflection", e);
                }
            }
        }
        fail("Could not locate internal excluded‑field map in WriteOptionsBuilder");
        // unreachable
        return null;
    }

    @Test
    void testAddExcludedFields_NullMap_ThrowsNPE() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        assertThrows(NullPointerException.class, () -> builder.addExcludedFields(null), "Passing a null map should throw NullPointerException");
    }

    @Test
    void testAddExcludedFields_EmptyMap_ReturnsSameBuilderAndNoEntries() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.addExcludedFields(Collections.emptyMap());
        // The builder should be returned for chaining.
        assertSame(builder, returned, "Method should return the same builder instance");
        // Internal map must be empty.
        Map<Class<?>, Set<String>> internal = getInternalExcludedMap(builder);
        assertTrue(internal.isEmpty(), "Internal excluded‑field map should remain empty");
    }

    @Test
    void testAddExcludedFields_SingleEntry_PopulatesInternalMap() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Map<Class<?>, Collection<String>> map = Map.of(TestClassA.class, List.of("field1", "field2"));
        builder.addExcludedFields(map);
        Map<Class<?>, Set<String>> internal = getInternalExcludedMap(builder);
        assertEquals(1, internal.size(), "One class entry expected");
        Set<String> fields = internal.get(TestClassA.class);
        assertNotNull(fields, "Fields set for TestClassA must not be null");
        assertEquals(Set.of("field1", "field2"), fields, "Exact field names must be stored");
    }

    @Test
    void testAddExcludedFields_EmptyCollection_CreatesEmptySetEntry() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Map<Class<?>, Collection<String>> map = Map.of(TestClassB.class, Collections.emptyList());
        builder.addExcludedFields(map);
        Map<Class<?>, Set<String>> internal = getInternalExcludedMap(builder);
        assertEquals(1, internal.size(), "One class entry expected");
        Set<String> fields = internal.get(TestClassB.class);
        assertNotNull(fields, "Fields set for TestClassB must be present");
        assertTrue(fields.isEmpty(), "Fields set should be empty for an empty collection");
    }

    @Test
    void testAddExcludedFields_MultipleEntries_AllProcessed() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Map<Class<?>, Collection<String>> map = Map.of(TestClassC.class, List.of("a"), TestClassD.class, List.of("b", "c"));
        builder.addExcludedFields(map);
        Map<Class<?>, Set<String>> internal = getInternalExcludedMap(builder);
        assertEquals(2, internal.size(), "Two class entries expected");
        assertEquals(Set.of("a"), internal.get(TestClassC.class), "TestClassC should have field 'a'");
        assertEquals(Set.of("b", "c"), internal.get(TestClassD.class), "TestClassD should have fields 'b' and 'c'");
    }

    @Test
    void testAddExcludedFields_CollectionWithNullElement_ThrowsIAE() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Map<Class<?>, Collection<String>> map = Map.of(TestClassE.class, List.of("valid", null));
        assertThrows(IllegalArgumentException.class, () -> builder.addExcludedFields(map), "A collection containing a null element should cause IllegalArgumentException");
    }

    @Test
    void testAddExcludedFields_MapWithNullKey_ThrowsIAE() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Map<Class<?>, Collection<String>> map = new HashMap<>();
        map.put(null, List.of("field"));
        assertThrows(IllegalArgumentException.class, () -> builder.addExcludedFields(map), "A map containing a null class key should cause IllegalArgumentException");
    }

    @Test
    void testAddExcludedFields_MapWithNullCollection_ThrowsIAE() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Map<Class<?>, Collection<String>> map = new HashMap<>();
        map.put(TestClassA.class, null);
        assertThrows(IllegalArgumentException.class, () -> builder.addExcludedFields(map), "A map entry with a null collection should cause IllegalArgumentException");
    }

//     @Test
//     void testAddExcludedFields_RemovesFieldAccessorButKeepsMethodAccessor() {
//         // GIVEN – a map that excludes the field "value" for Example.class
//         Map<Class<?>, Collection<String>> excluded = new HashMap<>();
//         excluded.put(Example.class, Collections.singleton("value"));
//         // WHEN – the map is supplied to the builder and the options are built
//         WriteOptions opts = new WriteOptionsBuilder().addExcludedFields(excluded).build();
//         // THEN – the accessor list for Example should contain the method accessor
//         // (isMethod == true) but no field accessor (isMethod == false) for the name "value".
//         List<Accessor> accessors = opts.getAccessorsForClass(Example.class);
//         assertFalse(accessors.isEmpty(), "Accessors list should not be empty");
//         boolean hasMethodAccessor = accessors.stream().filter(a -> "value".equals(a.getActualFieldName())).anyMatch(Accessor::isMethod);
//         boolean hasFieldAccessor = accessors.stream().filter(a -> "value".equals(a.getActualFieldName())).anyMatch(a -> !a.isMethod());
//         assertTrue(hasMethodAccessor, "Method accessor for 'value' should still be present");
//         assertFalse(hasFieldAccessor, "Field accessor for 'value' should have been excluded");
//     }
}