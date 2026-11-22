package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.Map;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import java.util.ArrayList;
import java.util.List;
import java.lang.reflect.Array;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_addPermanentCoercedType_Test {

    /**
     * Holds a reference to the private static {@code BASE_COERCED_TYPES} field.
     */
    private static Field baseCoercedTypesField;

    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Obtain the private static field once for the whole test class.
        baseCoercedTypesField = ReadOptionsBuilder.class.getDeclaredField("BASE_COERCED_TYPES");
        baseCoercedTypesField.setAccessible(true);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean state before each test.
        baseCoercedTypesMap().clear();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up after each test to avoid cross‑test contamination.
        baseCoercedTypesMap().clear();
    }

    /**
     * Helper that converts a textual class name (including primitives and arrays)
     * into a {@link Class} instance.
     */
    private static Class<?> toClass(String name) {
        // Array handling – e.g. "java.lang.String[]" or "int[]"
        if (name.endsWith("[]")) {
            String componentName = name.substring(0, name.length() - 2);
            Class<?> componentClass = toClass(componentName);
            // Create a zero‑length array of the component type and obtain its class.
            return Array.newInstance(componentClass, 0).getClass();
        }
        // Primitive types
        switch(name) {
            case "int":
                return int.class;
            case "boolean":
                return boolean.class;
            case "byte":
                return byte.class;
            case "short":
                return short.class;
            case "long":
                return long.class;
            case "float":
                return float.class;
            case "double":
                return double.class;
            case "char":
                return char.class;
            default:
                try {
                    return Class.forName(name);
                } catch (ClassNotFoundException e) {
                    throw new RuntimeException("Unable to load class: " + name, e);
                }
        }
    }

    /**
     * Successful registration scenarios (no exception expected).
     */
    private static Stream<Arguments> successfulMappings() {
        return Stream.of(// regular reference types
        Arguments.of("java.lang.String", "java.lang.Integer", "regular mapping"), // primitive source type
        Arguments.of("int", "java.lang.Integer", "primitive source"), // same source & destination (non‑primitive)
        Arguments.of("java.time.ZoneId", "java.time.ZoneId", "identical non‑primitive"), // interface source, concrete destination
        Arguments.of("java.util.List", "java.util.ArrayList", "interface → concrete"), // primitive destination
        Arguments.of("java.lang.Integer", "int", "primitive destination"), // array types
        Arguments.of("java.lang.String[]", "java.lang.Object[]", "array mapping"), // same class (Boolean)
        Arguments.of("java.lang.Boolean", "java.lang.Boolean", "identical wrapper"));
    }

    /**
     * The map instance stored in {@code BASE_COERCED_TYPES}.
     */
    @SuppressWarnings("unchecked")
    private static Map<Class<?>, Class<?>> baseCoercedTypesMap() {
        try {
            return (Map<Class<?>, Class<?>>) baseCoercedTypesField.get(null);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access BASE_COERCED_TYPES", e);
        }
    }

    @Test
    void addPermanentCoercedType_registersMapping() {
        // GIVEN – a fresh builder and two distinct classes
        Class<?> source = java.util.Date.class;
        Class<?> destination = java.time.Instant.class;
        // WHEN – the static method is invoked
        ReadOptionsBuilder.addPermanentCoercedType(source, destination);
        // THEN – the internal map contains the expected entry
        Map<Class<?>, Class<?>> map = baseCoercedTypesMap();
        assertEquals(1, map.size(), "Map should contain exactly one entry");
        assertTrue(map.containsKey(source), "Map should contain the source class as a key");
        assertEquals(destination, map.get(source), "Map should map source to the destination class");
    }

    @Test
    void addPermanentCoercedType_overwritesExistingMapping() {
        // GIVEN – an existing mapping
        Class<?> source = Integer.class;
        Class<?> firstDest = Long.class;
        Class<?> secondDest = Double.class;
        ReadOptionsBuilder.addPermanentCoercedType(source, firstDest);
        assertEquals(firstDest, baseCoercedTypesMap().get(source));
        // WHEN – the same source is registered with a different destination
        ReadOptionsBuilder.addPermanentCoercedType(source, secondDest);
        // THEN – the map reflects the new destination (overwrite semantics)
        Map<Class<?>, Class<?>> map = baseCoercedTypesMap();
        assertEquals(1, map.size(), "Map should still contain a single entry");
        assertEquals(secondDest, map.get(source), "Destination should be updated to the second class");
    }

    @Test
    void addPermanentCoercedType_allowsNullDestination() {
        // GIVEN – a source class and a null destination (allowed by the API)
        Class<?> source = String.class;
        // WHEN – registering with a null destination
        ReadOptionsBuilder.addPermanentCoercedType(source, null);
        // THEN – the map stores the null value
        Map<Class<?>, Class<?>> map = baseCoercedTypesMap();
        assertTrue(map.containsKey(source), "Map should contain the source key");
        assertNull(map.get(source), "The associated destination should be null");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("successfulMappings")
    void addPermanentCoercedType_successfulRegistrations(String sourceName, String destName, String _description) {
        Class<?> source = toClass(sourceName);
        Class<?> dest = toClass(destName);
        ReadOptionsBuilder.addPermanentCoercedType(source, dest);
        Map<Class<?>, Class<?>> map = baseCoercedTypesMap();
        assertTrue(map.containsKey(source), "Map should contain the source class");
        assertEquals(dest, map.get(source), "Destination class should be stored correctly");
    }

    /**
     * Overwrite scenario – first add a mapping, then add another for the same source.
     */
    @Test
    void addPermanentCoercedType_overwriteWithDifferentDestination() {
        Class<?> source = String.class;
        Class<?> firstDest = Integer.class;
        Class<?> secondDest = Long.class;
        // first registration
        ReadOptionsBuilder.addPermanentCoercedType(source, firstDest);
        assertEquals(firstDest, baseCoercedTypesMap().get(source));
        // overwrite
        ReadOptionsBuilder.addPermanentCoercedType(source, secondDest);
        Map<Class<?>, Class<?>> map = baseCoercedTypesMap();
        assertEquals(1, map.size(), "Map should still contain a single entry after overwrite");
        assertEquals(secondDest, map.get(source), "Destination should be replaced by the second class");
    }

    /**
     * Idempotent scenario – adding the same mapping twice does not change the size.
     */
    @Test
    void addPermanentCoercedType_idempotentSameMapping() {
        Class<?> source = Short.class;
        Class<?> dest = Byte.class;
        // first addition
        ReadOptionsBuilder.addPermanentCoercedType(source, dest);
        int sizeAfterFirst = baseCoercedTypesMap().size();
        // second addition (same mapping)
        ReadOptionsBuilder.addPermanentCoercedType(source, dest);
        int sizeAfterSecond = baseCoercedTypesMap().size();
        assertEquals(sizeAfterFirst, sizeAfterSecond, "Map size should remain unchanged for identical re‑registration");
        assertEquals(dest, baseCoercedTypesMap().get(source), "Mapping should still point to the original destination");
    }

    /**
     * Size‑increase scenario – adding a distinct mapping grows the map by one.
     */
    @Test
    void addPermanentCoercedType_sizeIncreasesWithNewMapping() {
        // pre‑populate with a couple of entries
        ReadOptionsBuilder.addPermanentCoercedType(String.class, Integer.class);
        ReadOptionsBuilder.addPermanentCoercedType(List.class, ArrayList.class);
        int sizeBefore = baseCoercedTypesMap().size();
        // new distinct mapping
        ReadOptionsBuilder.addPermanentCoercedType(Short.class, Byte.class);
        int sizeAfter = baseCoercedTypesMap().size();
        assertEquals(sizeBefore + 1, sizeAfter, "Map size should increase by one for a new source class");
        assertEquals(Byte.class, baseCoercedTypesMap().get(Short.class), "New mapping should be present");
    }

    /**
     * Null‑source scenario – ConcurrentHashMap does not allow null keys, expect NPE.
     */
    @Test
    void addPermanentCoercedType_nullSource_throwsNPE() {
        Class<?> destination = Integer.class;
        assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.addPermanentCoercedType(null, destination), "Passing a null source class should throw NullPointerException");
    }

    /**
     * Null‑destination scenario – ConcurrentHashMap does not allow null values, expect NPE.
     */
    @Test
    void addPermanentCoercedType_nullDestination_throwsNPE() {
        Class<?> source = String.class;
        assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.addPermanentCoercedType(source, null), "Passing a null destination class should throw NullPointerException");
    }

    /**
     * Additional overwrite test where source already exists with a different destination.
     */
    @Test
    void addPermanentCoercedType_overwriteExistingWithNewDestination() {
        Class<?> source = Short.class;
        Class<?> firstDest = Byte.class;
        Class<?> secondDest = Long.class;
        // initial mapping
        ReadOptionsBuilder.addPermanentCoercedType(source, firstDest);
        assertEquals(firstDest, baseCoercedTypesMap().get(source));
        // overwrite with a new destination
        ReadOptionsBuilder.addPermanentCoercedType(source, secondDest);
        Map<Class<?>, Class<?>> map = baseCoercedTypesMap();
        assertEquals(1, map.size(), "Map should still contain a single entry after overwrite");
        assertEquals(secondDest, map.get(source), "Destination should be updated to the new class");
    }
}
