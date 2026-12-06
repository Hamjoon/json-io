package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

class ReadOptionsBuilder_addPermanentCoercedType_Test {

    /**
     * Dummy source class for coercion.
     */
    static class SourceClass {
    }

    /**
     * Dummy destination class for coercion.
     */
    static class DestinationClass {
    }

    /**
     * Clears the static map before each test to avoid cross‑test contamination.
     */
    @BeforeEach
    void clearStaticMap() {
        getBaseCoercedTypesMap().clear();
    }

    /**
     * Supplies successful mapping cases.
     */
//     private static Stream<SuccessfulCase> successfulCases() {
//         return Stream.of(new SuccessfulCase(String.class, Integer.class, "Normal addition of a new mapping"), new SuccessfulCase(String.class, String.class, "Identity mapping (source equals destination)"), new SuccessfulCase(int.class, Integer.class, "Primitive source class to wrapper destination"), new SuccessfulCase(String[].class, Object[].class, "Array class source to compatible array destination"), new SuccessfulCase(List.class, ArrayList.class, "Interface source to concrete implementation destination"));
//     }

    @Test
    void testAddPermanentCoercedType() {
        // Verify that a brand‑new builder does NOT know about the coercion yet.
        ReadOptions before = new ReadOptionsBuilder().build();
        assertFalse(before.isClassCoerced(SourceClass.class), "SourceClass should not be coerced before the permanent registration.");
        // Register the permanent coercion.
        ReadOptionsBuilder.addPermanentCoercedType(SourceClass.class, DestinationClass.class);
        // A new builder should now see the coercion.
        ReadOptions after = new ReadOptionsBuilder().build();
        assertTrue(after.isClassCoerced(SourceClass.class), "SourceClass should be recognized as coerced after registration.");
        assertSame(DestinationClass.class, after.getCoercedClass(SourceClass.class), "The destination class returned should be DestinationClass.");
        // Builders created BEFORE the registration must remain unchanged.
        assertFalse(before.isClassCoerced(SourceClass.class), "The previously built options must stay immutable and unchanged.");
    }

    /**
     * Helper to obtain the private static {@code BASE_COERCED_TYPES} map via reflection.
     */
    @SuppressWarnings("unchecked")
    private static Map<Class<?>, Class<?>> getBaseCoercedTypesMap() {
        try {
            Field f = ReadOptionsBuilder.class.getDeclaredField("BASE_COERCED_TYPES");
            f.setAccessible(true);
            return (Map<Class<?>, Class<?>>) f.get(null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("successfulCases")
//     void testAddPermanentCoercedType_success(SuccessfulCase tc) {
//         // Verify map is initially empty
//         assertTrue(getBaseCoercedTypesMap().isEmpty(), "Pre‑condition: map must be empty before adding.");
//         // Register the coercion
//         ReadOptionsBuilder.addPermanentCoercedType(tc.source(), tc.destination());
//         // Verify the entry exists in the static map
//         assertEquals(tc.destination(), getBaseCoercedTypesMap().get(tc.source()), "The static map should contain the expected destination class.");
//         // Verify a newly built ReadOptions sees the coercion
//         ReadOptions options = new ReadOptionsBuilder().build();
//         assertTrue(options.isClassCoerced(tc.source()), "ReadOptions should report the source class as coerced.");
//         assertSame(tc.destination(), options.getCoercedClass(tc.source()), "ReadOptions should return the correct coerced destination class.");
//     }

    @Test
    void testOverwriteExistingMapping() {
        // First registration
        ReadOptionsBuilder.addPermanentCoercedType(String.class, Integer.class);
        assertEquals(Integer.class, getBaseCoercedTypesMap().get(String.class));
        // Overwrite with a different destination
        ReadOptionsBuilder.addPermanentCoercedType(String.class, Double.class);
        assertEquals(Double.class, getBaseCoercedTypesMap().get(String.class), "The previous destination should be replaced by the new one.");
        // Ensure ReadOptions reflects the overwritten mapping
        ReadOptions options = new ReadOptionsBuilder().build();
        assertSame(Double.class, options.getCoercedClass(String.class));
    }

    @Test
    void testDuplicateAdditionNoChange() {
        ReadOptionsBuilder.addPermanentCoercedType(Long.class, Double.class);
        int sizeAfterFirst = getBaseCoercedTypesMap().size();
        // Add the same mapping again
        ReadOptionsBuilder.addPermanentCoercedType(Long.class, Double.class);
        int sizeAfterSecond = getBaseCoercedTypesMap().size();
        assertEquals(sizeAfterFirst, sizeAfterSecond, "Adding the identical mapping must not increase the map size.");
        assertEquals(Double.class, getBaseCoercedTypesMap().get(Long.class));
    }

    @Test
    void testMultipleDistinctMappingsCoexist() {
        // First mapping
        ReadOptionsBuilder.addPermanentCoercedType(String.class, Integer.class);
        // Second distinct mapping
        ReadOptionsBuilder.addPermanentCoercedType(Short.class, Integer.class);
        Map<Class<?>, Class<?>> map = getBaseCoercedTypesMap();
        assertEquals(2, map.size(), "Both distinct entries should be present.");
        assertEquals(Integer.class, map.get(String.class));
        assertEquals(Integer.class, map.get(Short.class));
    }

    @Test
    void testNullSourceClassThrowsNPE() {
        NullPointerException ex = assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.addPermanentCoercedType(null, Boolean.class));
        assertNotNull(ex);
        // Verify map unchanged
        assertTrue(getBaseCoercedTypesMap().isEmpty(), "Map must stay empty after a NPE caused by a null source.");
    }

    @Test
    void testNullDestinationClassThrowsNPE() {
        NullPointerException ex = assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.addPermanentCoercedType(Long.class, null));
        assertNotNull(ex);
        // Verify map unchanged
        assertTrue(getBaseCoercedTypesMap().isEmpty(), "Map must stay empty after a NPE caused by a null destination.");
    }

    @Test
    void testBothParametersNullThrowsNPE() {
        NullPointerException ex = assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.addPermanentCoercedType(null, null));
        assertNotNull(ex);
        // Verify map unchanged
        assertTrue(getBaseCoercedTypesMap().isEmpty(), "Map must stay empty after a NPE when both arguments are null.");
    }

    @Test
    void testPreviouslyBuiltOptionsRemainUnchanged() {
        // Build an options instance BEFORE any registration
        ReadOptions before = new ReadOptionsBuilder().build();
        assertFalse(before.isClassCoerced(SourceClass.class));
        // Register a new coercion
        ReadOptionsBuilder.addPermanentCoercedType(SourceClass.class, DestinationClass.class);
        // New options should see the mapping
        ReadOptions after = new ReadOptionsBuilder().build();
        assertTrue(after.isClassCoerced(SourceClass.class));
        // The earlier instance must stay immutable
        assertFalse(before.isClassCoerced(SourceClass.class), "Options built before registration must not be affected.");
    }
}