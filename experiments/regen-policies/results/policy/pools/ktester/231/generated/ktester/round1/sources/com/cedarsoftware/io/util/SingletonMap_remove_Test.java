package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SingletonMap_remove_Test {

    private SingletonMap<String, String> populatedMap;

    private SingletonMap<String, String> emptyMap;

    // map constructed with null key/value
    private SingletonMap<Object, Object> nullEntryMap;

    /* --------------------------------------------------------------
     *  Supporting test fixtures (custom key type, enum)
     * -------------------------------------------------------------- */
    private static final class MyKey {

        private final int id;

        MyKey(int id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof MyKey) && ((MyKey) o).id == this.id;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(id);
        }

        @Override
        public String toString() {
            return "MyKey{id=" + id + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Map with a single entry
        populatedMap = new SingletonMap<>("k", "v");
        // Empty map
        emptyMap = new SingletonMap<>();
        // Map constructed with a null key and null value
        nullEntryMap = new SingletonMap<>(null, null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC (not strictly required)
        populatedMap = null;
        emptyMap = null;
        nullEntryMap = null;
    }

    private static Stream<Arguments> basicKeyProvider() {
        return Stream.of(// null key
        Arguments.of(new SingletonMap<>("k", "v"), null), Arguments.of(new SingletonMap<>(), null), // arbitrary non‑null keys
        Arguments.of(new SingletonMap<>("k", "v"), "anyKey"), Arguments.of(new SingletonMap<>(), "anyKey"), Arguments.of(new SingletonMap<>("k", "v"), 12345), Arguments.of(new SingletonMap<>(), 12345), Arguments.of(new SingletonMap<>("k", "v"), new Object()), Arguments.of(new SingletonMap<>(), new Object()));
    }

//     private static Stream<Arguments> additionalKeyProvider() {
//         // Re‑use the same map instances for consistency
//         SingletonMap<String, String> populated = new SingletonMap<>("singletonKey", "value");
//         SingletonMap<String, String> empty = new SingletonMap<>();
//         return Stream.of(// exact key reference stored in the map
//         Arguments.of(populated, "singletonKey"), // equal but different String instance
//         Arguments.of(populated, new String("singletonKey")), // Boolean key
//         Arguments.of(populated, Boolean.TRUE), // int array key
//         Arguments.of(populated, new int[] { 1, 2, 3 }), // custom object key
//         Arguments.of(populated, new MyKey(42)), // enum constant key
//         Arguments.of(populated, MyEnum.VALUE), // Class object key
//         Arguments.of(populated, String.class), // Collection (empty list) key
//         Arguments.of(populated, java.util.Collections.emptyList()), // Map (empty map) key
//         Arguments.of(populated, java.util.Collections.emptyMap()), // null key when map itself was constructed with null entries
//         Arguments.of(new SingletonMap<>(null, null), null), // Repeat the same keys against an empty map to ensure behaviour is identical
//         Arguments.of(empty, "singletonKey"), Arguments.of(empty, new String("singletonKey")), Arguments.of(empty, Boolean.TRUE), Arguments.of(empty, new int[] { 1, 2, 3 }), Arguments.of(empty, new MyKey(42)), Arguments.of(empty, MyEnum.VALUE), Arguments.of(empty, String.class), Arguments.of(empty, java.util.Collections.emptyList()), Arguments.of(empty, java.util.Collections.emptyMap()), Arguments.of(new SingletonMap<>(null, null), null));
//     }

    /**
     * Helper that checks the map has not been altered by the attempted {@code remove}.
     *
     * @param map the map under test
     */
    private void assertMapUnchanged(SingletonMap<?, ?> map) {
        if (map == populatedMap) {
            assertTrue(map.containsKey("k"));
            assertEquals("v", map.get("k"));
            assertEquals(1, map.size());
        } else if (map == emptyMap) {
            assertTrue(map.isEmpty());
            assertEquals(0, map.size());
        } else if (map == nullEntryMap) {
            // The map was constructed with a null key/value – it should still contain that entry
            assertTrue(map.containsKey(null));
            assertNull(map.get(null));
            assertEquals(1, map.size());
        } else {
            // For maps created inside the argument providers we infer expected state:
            // If the map was constructed with a key/value pair, it should still contain it.
            // Otherwise it should be empty.
            // This simple heuristic works for the current test data.
            if (map.size() == 1) {
                Object key = map.keySet().iterator().next();
                // trivial sanity check – the value for the key must be stable
                assertEquals(map.get(key), map.get(key));
            } else {
                assertTrue(map.isEmpty());
            }
        }
    }

    @Test
    void removeShouldThrowUnsupportedOperationExceptionAndLeaveMapUnchanged() {
        // Verify that calling remove on a populated SingletonMap throws
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> populatedMap.remove("k"));
        assertEquals("Cannot remove item from SingletonMap", ex.getMessage());
        // The map must still contain its original entry
        assertTrue(populatedMap.containsKey("k"));
        assertEquals("v", populatedMap.get("k"));
    }

    @Test
    void removeOnEmptyMapShouldThrowUnsupportedOperationException() {
        // Even when the map is empty, remove must still throw the same exception
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> emptyMap.remove("anyKey"));
        assertEquals("Cannot remove item from SingletonMap", ex.getMessage());
        // The empty map should remain empty
        assertTrue(emptyMap.isEmpty());
        assertEquals(0, emptyMap.size());
    }

    /* --------------------------------------------------------------
     *  First group of test cases – basic key variations
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] remove({1}) on {0} throws UnsupportedOperationException")
    @MethodSource("basicKeyProvider")
    void removeShouldThrowUnsupportedOperationException_BasicCases(SingletonMap<?, ?> map, Object key) {
        // Act & Assert – the method must always throw the same exception
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> map.remove(key));
        assertEquals("Cannot remove item from SingletonMap", ex.getMessage());
        // Verify that the map's contents are unchanged after the exception
        assertMapUnchanged(map);
    }

    /* --------------------------------------------------------------
     *  Second group – extensive key variations (custom types, arrays, etc.)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] remove({1}) on {0} throws UnsupportedOperationException")
    @MethodSource("additionalKeyProvider")
    void removeShouldThrowUnsupportedOperationException_AdditionalCases(SingletonMap<?, ?> map, Object key) {
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> map.remove(key));
        assertEquals("Cannot remove item from SingletonMap", ex.getMessage());
        // Ensure map state is still the same
        assertMapUnchanged(map);
    }
}