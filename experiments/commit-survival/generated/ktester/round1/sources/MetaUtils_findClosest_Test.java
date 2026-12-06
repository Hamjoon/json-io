package com.cedarsoftware.io;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MetaUtils_findClosest_Test {

    static class B extends A {
    }

    static class C extends B {
    }

    static class Unrelated {
    }

    // Simple class hierarchy used for the tests
    static class A {
    }

    /**
     * Supplies arguments for {@link #findClosest_Parameterized(String, Class, Map, Object, Object)}.
     *
     * <p>The fifth argument is either the expected return value (String) or the
     * expected exception class (e.g. {@link NullPointerException}.class).</p>
     */
    private static Stream<Arguments> findClosestProvider() {
        return Stream.of(// exact class match
        Arguments.of("Exact class match – Integer", Integer.class, mapOf("java.lang.Integer", "ExactMatch"), "Default", "ExactMatch"), // subclass match (ArrayList -> List)
        Arguments.of("Subclass match – ArrayList vs List", java.util.ArrayList.class, mapOf("java.util.List", "ListHandler"), "DefaultHandler", "ListHandler"), // interface match (HashMap implements Map)
        Arguments.of("Interface match – HashMap vs Map", java.util.HashMap.class, mapOf("java.util.Map", "MapHandler"), "DefaultHandler", "MapHandler"), // no related class returns default
        Arguments.of("No related class – String vs Date", String.class, mapOf("java.util.Date", "DateHandler"), "DefaultHandler", "DefaultHandler"), // multiple candidates – choose nearest (List over Collection over Object)
        Arguments.of("Multiple candidates – choose nearest", java.util.ArrayList.class, mapOf("java.util.List", "ListHandler", "java.util.Collection", "CollectionHandler", "java.lang.Object", "ObjectHandler"), "DefaultHandler", "ListHandler"), // empty workerClasses returns default
        Arguments.of("Empty workerClasses – return default", Integer.class, Collections.emptyMap(), "DefaultHandler", "DefaultHandler"), // null clazz – expect NPE
        Arguments.of("Null clazz – NPE", null, mapOf("java.lang.Object", "ObjectHandler"), "DefaultHandler", NullPointerException.class), // null workerClasses – expect NPE
        Arguments.of("Null workerClasses – NPE", Object.class, null, "DefaultHandler", NullPointerException.class), // null key in workerClasses – expect NPE
        Arguments.of("Null key in workerClasses – NPE", String.class, mapWithNullKey("NullKeyHandler"), "DefaultHandler", NullPointerException.class));
    }

    /**
     * Helper that builds a {@code Map<Class<?>, String>} from a var‑args list of
     * <code>"fully.qualified.ClassName"</code> → <code>value</code> entries.
     */
    private static Map<Class<?>, String> mapOf(String... entries) {
        Map<Class<?>, String> map = new LinkedHashMap<>();
        for (int i = 0; i < entries.length; i += 2) {
            try {
                Class<?> key = Class.forName(entries[i]);
                map.put(key, entries[i + 1]);
            } catch (ClassNotFoundException e) {
                throw new RuntimeException(e);
            }
        }
        return map;
    }

    /**
     * Creates a map that contains a single {@code null} key.
     */
    private static Map<Class<?>, String> mapWithNullKey(String value) {
        Map<Class<?>, String> map = new LinkedHashMap<>();
        map.put(null, value);
        return map;
    }

    @Test
    void findClosest_ReturnsExactMatch() {
        // GIVEN
        Map<Class<?>, String> workers = new HashMap<>();
        workers.put(A.class, "valueA");
        workers.put(B.class, "valueB");
        String defaultValue = "default";
        // WHEN
        String result = MetaUtils.findClosest(B.class, workers, defaultValue);
        // THEN
        assertEquals("valueB", result, "Exact match should be returned");
    }

    @Test
    void findClosest_ReturnsClosestSuperclassWhenNoExactMatch() {
        // GIVEN
        Map<Class<?>, String> workers = new HashMap<>();
        // distance 2 from C
        workers.put(A.class, "valueA");
        // distance 1 from C
        workers.put(B.class, "valueB");
        // distance 3 from C
        workers.put(Object.class, "valueObject");
        String defaultValue = "default";
        // WHEN
        String result = MetaUtils.findClosest(C.class, workers, defaultValue);
        // THEN
        assertEquals("valueB", result, "The value whose class is the closest ancestor (B) should be returned");
    }

    @Test
    void findClosest_IgnoresUnrelatedClassesAndReturnsDefault() {
        // GIVEN
        Map<Class<?>, String> workers = new HashMap<>();
        workers.put(A.class, "valueA");
        // not related to B
        workers.put(Unrelated.class, "valueUnrelated");
        String defaultValue = "default";
        // WHEN
        String result = MetaUtils.findClosest(B.class, workers, defaultValue);
        // THEN
        // A is a superclass of B (distance 1), Unrelated returns -1 and is ignored.
        // Since A is related, it should be chosen, not the default.
        assertEquals("valueA", result, "Related superclass should be chosen even when an unrelated entry exists");
    }

    @Test
    void findClosest_NoRelatedClassesReturnsDefault() {
        // GIVEN
        Map<Class<?>, String> workers = new HashMap<>();
        workers.put(Unrelated.class, "valueUnrelated");
        String defaultValue = "default";
        // WHEN
        String result = MetaUtils.findClosest(B.class, workers, defaultValue);
        // THEN
        assertEquals(defaultValue, result, "When no related class is found, the default value must be returned");
    }

    @Test
    void findClosest_PrefersExactMatchOverCloserSuperclass() {
        // GIVEN
        Map<Class<?>, String> workers = new HashMap<>();
        // distance 1 from B
        workers.put(A.class, "valueA");
        // exact match
        workers.put(B.class, "valueB");
        String defaultValue = "default";
        // WHEN
        String result = MetaUtils.findClosest(B.class, workers, defaultValue);
        // THEN
        assertEquals("valueB", result, "Exact match must be returned even if a closer superclass exists");
    }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("findClosestProvider")
//     void findClosest_Parameterized(String description, Class<?> clazz, Map<Class<?>, String> workerClasses, Object defaultValue, Object expected) {
//         // -----------------------------------------------------------------
//         // When the expected object is a Class, we expect an exception.
//         // -----------------------------------------------------------------
//         if (expected instanceof Class && Throwable.class.isAssignableFrom((Class<?>) expected)) {
//             @SuppressWarnings("unchecked")
//             Class<? extends Throwable> exClass = (Class<? extends Throwable>) expected;
//             assertThrows(exClass, () -> MetaUtils.findClosest(clazz, workerClasses, defaultValue), description + " – expected exception");
//         } else {
//             // Normal successful execution
//             @SuppressWarnings("unchecked")
//             String result = MetaUtils.findClosest(clazz, workerClasses, defaultValue);
//             assertEquals(expected, result, description + " – expected value");
//         }
//     }

    @Test
    void findClosest_DistanceTie_SelectsFirstEntry() {
        // GIVEN – a LinkedHashMap preserves insertion order
        Map<Class<?>, String> workers = new LinkedHashMap<>();
        // first entry
        workers.put(java.util.AbstractList.class, "AbstractListHandler");
        // second entry
        workers.put(java.util.AbstractCollection.class, "AbstractCollectionHandler");
        String defaultValue = "DefaultHandler";
        // Mock ClassUtilities.computeInheritanceDistance to return the same distance for both keys
        try (MockedStatic<ClassUtilities> mocked = Mockito.mockStatic(ClassUtilities.class)) {
            mocked.when(() -> ClassUtilities.computeInheritanceDistance(java.util.ArrayList.class, java.util.AbstractList.class)).thenReturn(1);
            mocked.when(() -> ClassUtilities.computeInheritanceDistance(java.util.ArrayList.class, java.util.AbstractCollection.class)).thenReturn(1);
            // WHEN
            String result = MetaUtils.findClosest(java.util.ArrayList.class, workers, defaultValue);
            // THEN – the first entry encountered should win the tie
            assertEquals("AbstractListHandler", result, "When distances are equal, the first map entry (insertion order) must be chosen");
        }
    }
}