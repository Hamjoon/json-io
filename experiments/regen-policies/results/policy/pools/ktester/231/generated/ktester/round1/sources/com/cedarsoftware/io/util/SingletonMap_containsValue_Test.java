package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SingletonMap_containsValue_Test {

    /**
     * Re‑used map instance for some tests – reset before each test.
     */
    private SingletonMap<String, String> map;

    /**
     * Simple POJO with equals based on an internal int field.
     */
    private static final class EqualObject {

        private final int id;

        EqualObject(int id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof EqualObject))
                return false;
            return this.id == ((EqualObject) o).id;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(id);
        }
    }

    /**
     * {@code equals()} always throws {@link IllegalStateException}.
     */
    private static final class IllegalStateEqualsObject {

        @Override
        public boolean equals(Object o) {
            throw new IllegalStateException("forced");
        }
    }

    /**
     * {@code equals()} always throws {@link NullPointerException}.
     */
    private static final class NullPointerEqualsObject {

        @Override
        public boolean equals(Object o) {
            throw new NullPointerException("forced");
        }
    }

    /**
     * {@code equals()} recursively calls itself, causing a {@link StackOverflowError}.
     */
    private static final class StackOverflowEqualsObject {

        @Override
        public boolean equals(Object o) {
            // Deliberate infinite recursion
            return this.equals(o);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Start each test with a fresh, empty map.
        map = new SingletonMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        map = null;
    }

    static Stream<org.junit.jupiter.params.provider.Arguments> emptyMapValues() {
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of("any", false));
    }

    @Test
    void containsValue_returnsTrueWhenValueMatches() {
        map = new SingletonMap<>("key", "value");
        assertTrue(map.containsValue("value"), "containsValue should return true for the exact stored value");
    }

    @Test
    void containsValue_returnsFalseWhenValueDoesNotMatch() {
        map = new SingletonMap<>("key", "value");
        assertFalse(map.containsValue("other"), "containsValue should return false for a different value");
        assertFalse(map.containsValue(null), "containsValue should return false when searching for null and stored value is non‑null");
    }

    @Test
    void containsValue_returnsFalseForEmptyMap() {
        // map is freshly created with the no‑arg constructor → empty
        assertFalse(map.containsValue("anything"), "An empty SingletonMap must never report containing a value");
    }

    @Test
    void containsValue_behaviourWhenKeyIsNullButValueIsSet() {
        // Null key is converted to UNINITIALIZED, but value is stored normally.
        map = new SingletonMap<>(null, "v");
        // The map is considered empty because key is UNINITIALIZED, but containsValue only checks value.
        assertTrue(map.containsValue("v"), "containsValue should succeed even if the key is null (UNINITIALIZED) as long as the value matches");
        assertFalse(map.containsValue("x"));
    }

    @Test
    void containsValue_afterPutReflectsNewValue() {
        // Start with an empty map and put a value.
        assertNull(map.put("k", "first"));
        assertTrue(map.containsValue("first"));
        // Replace the existing value.
        assertEquals("first", map.put("k", "second"));
        assertFalse(map.containsValue("first"));
        assertTrue(map.containsValue("second"));
    }

    @Test
    void containsValue_returnsFalseWhenValueIsUninitialized() {
        // Construct with a null value – the constructor treats null as UNINITIALIZED.
        map = new SingletonMap<>("k", null);
        assertFalse(map.containsValue(null), "When the stored value is UNINITIALIZED (null passed to constructor), containsValue must return false");
    }

    // 1. Empty map – any value should yield false
    @ParameterizedTest(name = "[{index}] value={0}")
    @MethodSource("emptyMapValues")
    void containsValue_whenMapIsEmpty(String value, boolean expected) {
        assertEquals(expected, map.containsValue(value), "Empty map should always return false");
    }

    // 2. Map has a stored value – matching query returns true
    @Test
    void containsValue_whenMapHasValue_matching() {
        map.put("k", "stored");
        assertTrue(map.containsValue("stored"), "containsValue should return true for the exact stored value");
    }

    // 3. Map has a stored value – non‑matching query returns false
    @Test
    void containsValue_whenMapHasValue_nonMatching() {
        map.put("k", "stored");
        assertFalse(map.containsValue("different"), "containsValue should return false for a value that differs from the stored one");
    }

    // 4. Map has a stored value – null parameter returns false
    @Test
    void containsValue_whenMapHasValue_nullParameter() {
        map.put("k", "stored");
        assertFalse(map.containsValue(null), "When the map holds a non‑null value, passing null must return false");
    }

    // 5. Map stores a null value – containsValue(null) throws NPE
    @Test
    void containsValue_whenMapHasNullValue() {
        // store a literal null
        map.put("k", null);
        assertThrows(NullPointerException.class, () -> map.containsValue(null), "containsValue should propagate NullPointerException when stored value is null");
    }

    // 6. After clear() the internal value is UNINITIALIZED again → false
    @Test
    void containsValue_afterClear() {
        map.put("k", "stored");
        map.clear();
        assertFalse(map.containsValue("stored"), "After clear() the map must behave as empty");
    }

    // 7. Equality with a different instance but equal according to equals()
//     @Test
//     void containsValue_withEqualButDifferentInstance() {
//         EqualObject stored = new EqualObject(42);
//         map.put("k", stored);
//         // different instance, same state
//         EqualObject query = new EqualObject(42);
//         assertTrue(map.containsValue(query), "containsValue should return true when stored and queried objects are equal per equals()");
//     }

    // 8. Stored value's equals() throws IllegalStateException – should propagate
//     @Test
//     void containsValue_whenStoredValueEqualsThrowsIllegalStateException() {
//         IllegalStateEqualsObject stored = new IllegalStateEqualsObject();
//         map.put("k", stored);
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> map.containsValue("any"), "IllegalStateException from equals() must propagate");
//         assertEquals("forced", ex.getMessage());
//     }

    // 9. Stored value's equals() throws NullPointerException – should propagate
//     @Test
//     void containsValue_whenStoredValueEqualsThrowsNullPointerExceptionFromEquals() {
//         NullPointerEqualsObject stored = new NullPointerEqualsObject();
//         map.put("k", stored);
//         assertThrows(NullPointerException.class, () -> map.containsValue("any"), "NullPointerException from equals() must propagate");
//     }

    // 10. Stored value's equals() causes StackOverflowError – should propagate
//     @Test
//     void containsValue_whenStoredValueEqualsThrowsStackOverflowError() {
//         StackOverflowEqualsObject stored = new StackOverflowEqualsObject();
//         map.put("k", stored);
//         assertThrows(StackOverflowError.class, () -> map.containsValue("any"), "StackOverflowError from equals() must propagate");
//     }
}