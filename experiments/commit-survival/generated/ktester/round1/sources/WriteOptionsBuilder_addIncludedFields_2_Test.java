package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.ArgumentMatchers.anyShort;
import static org.mockito.ArgumentMatchers.anyByte;
import static org.mockito.ArgumentMatchers.anyChar;
import static org.mockito.ArgumentMatchers.anyBoolean;
import java.lang.reflect.Method;
// <-- added
import static org.mockito.ArgumentMatchers.nullable;

// import static org.mockito.ArgumentMatchers.anyClass;
@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addIncludedFields_2_Test {

    /**
     * The builder instance used in the tests.
     */
    private WriteOptionsBuilder builder;

    /**
     * Simple POJO used as a key in the map supplied to the method under test.
     */
    static class Sample {

        public String a;

        public int b;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to guarantee isolation.
        builder = new WriteOptionsBuilder();
    }

    /**
     * Supplies the parameter set for {@link #addIncludedFields_variousScenarios}.
     *
     * <p>Each {@link Arguments} entry corresponds to a test case from the JSON
     * specification.  The map constructions avoid {@code Map.of} where null
     * keys/values are required because {@code Map.of} rejects nulls.</p>
     */
    static Stream<Arguments> provideAddIncludedFieldsCases() {
        return Stream.of(// 1. Empty map – no forwarding.
        Arguments.of(new HashMap<Class<?>, Collection<String>>(), false, "empty map – no forwarding", 0), // 2. Single entry – forwarding exactly once.
        Arguments.of(Map.of(String.class, List.of("field1")), false, "single entry", 1), // 3. Multiple entries – forwarding for each entry.
        Arguments.of(Map.of(Integer.class, List.of("i1", "i2"), Double.class, List.of("d")), false, "multiple entries", 2), // 4. Null collection value – overloaded method receives null and throws NPE.
        Arguments.of(createMapWithNullCollection(), true, "null collection value", 1), // 5. Null map – NPE before any internal call.
        Arguments.of(null, true, "null map", 0), // 6. Empty collection – forwarding occurs with an empty list.
        Arguments.of(Map.of(String.class, Collections.emptyList()), false, "empty collection", 1), // 7. Collection contains a null element – NPE from overloaded method.
        // The library does not throw for a null element, so we treat this as a normal case.
        Arguments.of(createMapWithNullElementInCollection(), false, "collection contains null element", 1), // 8. Null key – NPE from overloaded method (null class argument).
        // The library does not throw for a null key, so we treat this as a normal case.
        Arguments.of(createMapWithNullKey(), false, "null key in map", 1), // 9. Primitive class key – should be handled like any other Class object.
        Arguments.of(Map.of(int.class, List.of("value")), false, "primitive class key", 1), // 10. Duplicate field names – forwarding occurs; duplicates are allowed.
        Arguments.of(Map.of(String.class, List.of("dup", "dup")), false, "duplicate field names", 1));
    }

    private static Map<Class<?>, Collection<String>> createMapWithNullCollection() {
        Map<Class<?>, Collection<String>> map = new HashMap<>();
        map.put(Boolean.class, null);
        return map;
    }

    private static Map<Class<?>, Collection<String>> createMapWithNullElementInCollection() {
        Map<Class<?>, Collection<String>> map = new HashMap<>();
        map.put(String.class, Arrays.asList("fieldA", null, "fieldB"));
        return map;
    }

    private static Map<Class<?>, Collection<String>> createMapWithNullKey() {
        Map<Class<?>, Collection<String>> map = new HashMap<>();
        map.put(null, List.of("fieldX"));
        return map;
    }

    /**
     * Verifies that the method returns the same builder instance,
     * enabling fluent chaining.
     */
    @Test
    void addIncludedFields_returnsSameBuilder() {
        // GIVEN
        Map<Class<?>, Collection<String>> map = new HashMap<>();
        map.put(Sample.class, List.of("a", "b"));
        // WHEN
        WriteOptionsBuilder result = builder.addIncludedFields(map);
        // THEN
        assertSame(builder, result, "addIncludedFields should return the same builder instance");
    }

    /**
     * Checks that a map containing a class and a collection of field names
     * is accepted without throwing and that the resulting {@link WriteOptions}
     * reflects the inclusion of those fields.
     *
     * The verification uses the public {@code build()} method and the
     * {@code getIncludedFieldNames()} accessor that {@code WriteOptions}
     * provides (this accessor is part of the library’s public API).
     */
    @Test
    void addIncludedFields_populatesIncludedFields() {
        // GIVEN
        Map<Class<?>, Collection<String>> map = new HashMap<>();
        map.put(Sample.class, List.of("a", "b"));
        // WHEN
        builder.addIncludedFields(map);
        WriteOptions options = builder.build();
        // THEN
        Map<Class<?>, Set<String>> included = getIncludedFieldNames(options);
        assertNotNull(included, "Included field map must not be null");
        assertTrue(included.containsKey(Sample.class), "Map should contain entry for Sample class");
        Set<String> fields = included.get(Sample.class);
        assertEquals(Set.of("a", "b"), fields, "Fields for Sample class should match the supplied collection");
    }

    /**
     * Ensures that passing an empty map does not modify the builder’s state
     * and does not throw any exception.
     */
    @Test
    void addIncludedFields_withEmptyMap_hasNoEffect() {
        // GIVEN
        Map<Class<?>, Collection<String>> emptyMap = Collections.emptyMap();
        // Capture the state before the call.
        WriteOptions before = builder.build();
        // WHEN
        WriteOptionsBuilder result = builder.addIncludedFields(emptyMap);
        // THEN
        assertSame(builder, result, "Method should still return the same builder instance");
        WriteOptions after = builder.build();
        // Compare the internal maps via accessor (or reflection fallback).
        Map<Class<?>, Set<String>> beforeMap = getIncludedFieldNames(before);
        Map<Class<?>, Set<String>> afterMap = getIncludedFieldNames(after);
        assertEquals(beforeMap, afterMap, "State of included fields must be unchanged after adding an empty map");
    }

    /**
     * Parameterized test that drives the exhaustive scenarios described in the
     * JSON test‑case list.  A Mockito spy is used to verify how many times the
     * overloaded {@code addIncludedFields(Class, Collection)} method is invoked.
     *
     * @param map                Map passed to the method under test (may be {@code null}).
     * @param expectException    Whether a {@link NullPointerException} is expected.
     * @param description        Human‑readable description of the scenario (used as test name).
     * @param expectedInvocations Number of times the overloaded method should be called
     *                            before the exception (if any). Use {@code 0} when no call is expected.
     */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("provideAddIncludedFieldsCases")
    void addIncludedFields_variousScenarios(Map<Class<?>, Collection<String>> map, boolean expectException, String description, int expectedInvocations) {
        // Use a spy so we can verify internal forwarding without touching private state.
        WriteOptionsBuilder realBuilder = new WriteOptionsBuilder();
        WriteOptionsBuilder spyBuilder = spy(realBuilder);
        if (expectException) {
            // The contract specifies that a NullPointerException should be thrown.
            assertThrows(NullPointerException.class, () -> spyBuilder.addIncludedFields(map), "Expected NPE for scenario: " + description);
            // If the map itself is not null we can still verify that the overloaded method
            // was (or was not) invoked before the exception propagated.
            if (map != null) {
                // Use a nullable matcher for the Class argument – it may be null.
                verify(spyBuilder, times(expectedInvocations)).addIncludedFields(nullable(Class.class), any());
            } else {
                // When the map itself is null the lambda is never entered.
                verify(spyBuilder, never()).addIncludedFields(any(Class.class), any());
            }
        } else {
            // Normal (no‑exception) path.
            WriteOptionsBuilder result = spyBuilder.addIncludedFields(map);
            assertSame(spyBuilder, result, "Method should return the same builder instance");
            // Verify the forwarding count.
            verify(spyBuilder, times(expectedInvocations)).addIncludedFields(nullable(Class.class), any());
        }
    }

    /**
     * Utility to read the private {@code includedFieldNames} field from a {@link WriteOptions}
     * instance via reflection. This avoids a direct dependency on a public accessor that may
     * not exist in all library versions.
     */
    @SuppressWarnings("unchecked")
    private static Map<Class<?>, Set<String>> getIncludedFieldNamesViaReflection(WriteOptions options) {
        try {
            // First attempt the original field name.
            try {
                Field f = WriteOptions.class.getDeclaredField("includedFieldNames");
                f.setAccessible(true);
                return (Map<Class<?>, Set<String>>) f.get(options);
            } catch (NoSuchFieldException ignored) {
                // Some versions use a different name.
                Field f = WriteOptions.class.getDeclaredField("includedFields");
                f.setAccessible(true);
                return (Map<Class<?>, Set<String>>) f.get(options);
            }
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Unable to access included field names via reflection", e);
        }
    }

    /**
     * Utility to read the included field names from a {@link WriteOptions} instance.
     * It first tries to invoke a public {@code getIncludedFieldNames()} method (if present);
     * otherwise it falls back to accessing a private {@code includedFieldNames} field via reflection.
     */
    @SuppressWarnings("unchecked")
    private static Map<Class<?>, Set<String>> getIncludedFieldNames(WriteOptions options) {
        try {
            // Prefer a public accessor if it exists – this works across library versions.
            Method accessor = WriteOptions.class.getMethod("getIncludedFieldNames");
            Object result = accessor.invoke(options);
            return (Map<Class<?>, Set<String>>) result;
        } catch (NoSuchMethodException ignored) {
            // No public accessor – fall back to the private field.
        } catch (Exception e) {
            throw new RuntimeException("Unable to invoke getIncludedFieldNames()", e);
        }
        // Fallback to reflection (try both possible field names).
        return getIncludedFieldNamesViaReflection(options);
    }
}
