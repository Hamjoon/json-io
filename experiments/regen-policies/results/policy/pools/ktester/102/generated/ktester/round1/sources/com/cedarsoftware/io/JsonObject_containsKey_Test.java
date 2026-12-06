package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class JsonObject_containsKey_Test {

    private JsonObject jsonObject;

    /**
     * Simple object with value‑based {@code equals} and {@code hashCode}.
     */
    private static final class EqObject {

        private final int value;

        EqObject(int value) {
            this.value = value;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof EqObject && ((EqObject) o).value == this.value;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(value);
        }

        @Override
        public String toString() {
            return "EqObject(" + value + ")";
        }
    }

    /**
     * Object whose {@code equals} method always throws a {@link RuntimeException}.
     */
    private static final class BadEquals {

        @Override
        public boolean equals(Object o) {
            throw new RuntimeException("Bad equals");
        }

        @Override
        public int hashCode() {
            return 1;
        }
    }

    /**
     * Object whose {@code hashCode} method always throws a {@link RuntimeException}.
     */
    private static final class BadHash {

        @Override
        public boolean equals(Object o) {
            return this == o;
        }

        @Override
        public int hashCode() {
            throw new RuntimeException("Bad hash");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        jsonObject = new JsonObject();
    }

    private static Stream<Arguments> provideStandardContainsKeyCases() {
        return Stream.of(// keys array non‑null and contains the searched key.
        arguments("a", true, "keys array is non‑null and contains the searched key.", new Object[] { "a", "b", "c" }, null), // keys array non‑null but does not contain the searched key.
        arguments("z", false, "keys array is non‑null but does not contain the searched key.", new Object[] { "x", "y" }, null), // keys array contains a null element and the searched key is null.
        arguments(null, true, "keys array contains a null element and the searched key is null.", new Object[] { null, "x" }, null), // keys array contains a null element but the searched key is non‑null.
        arguments("notNull", false, "keys array contains a null element but the searched key is non‑null.", new Object[] { null, "x" }, null), // keys field is null, jsonStore already contains the key.
        arguments("stored", true, "keys field is null, so the method delegates to jsonStore which already contains the key.", null, new Object[][] { { "stored", "value" } }), // keys field is null and jsonStore does not contain the searched key.
        arguments("missing", false, "keys field is null and jsonStore does not contain the searched key.", null, new Object[][] { { "other", "value" } }), // keys array is an empty (zero‑length) array.
        arguments("any", false, "keys array is an empty (zero‑length) array.", new Object[0], null));
    }

    private static Stream<Arguments> provideAdditionalContainsKeyCases() {
        return Stream.of(// keys array present, underlying map also contains the key – map must be ignored.
        arguments("c", false, "keys array is non‑null and does NOT contain the searched key, but jsonStore does contain it.", new Object[] { "a", "b" }, new Object[][] { { "c", "value" } }), // keys array contains the key, map does not.
        arguments("x", true, "keys array is non‑null and contains the searched key, while jsonStore does NOT contain it.", new Object[] { "x", "y" }, null), // duplicate entries in keys array.
        arguments("dup", true, "keys array contains duplicate entries of the same value.", new Object[] { "dup", "dup" }, null), // int[] instances – reference equality matters.
        arguments(new int[] { 1, 2 }, false, "keys array holds an int[] instance; the searched key is a different int[] with identical contents.", new Object[] { new int[] { 1, 2 } }, null), // custom object with proper equals().
        arguments(new EqObject(5), true, "keys array contains a custom object (EqObject) whose equals method returns true for another EqObject with the same value.", new Object[] { new EqObject(5) }, null), // null key when keys field is null, map has explicit null key.
        arguments(null, true, "keys field is null, jsonStore has an explicit null key.", null, new Object[][] { { null, "nullValue" } }), // Integer vs Long – Objects.equals returns false.
        arguments(1, false, "keys field is null, jsonStore contains a Long key with value 1L; searched key is Integer 1.", null, new Object[][] { { 1L, "longValue" } }));
    }

    /**
     * When the {@code keys} array is populated, {@code containsKey} must search only that array.
     */
    @Test
    void containsKey_usesKeysArray_whenPresent() {
        // Arrange: set a keys array containing two distinct keys.
        Object[] keys = new Object[] { "alpha", 42, null };
        // package‑private, accessible because test is in same package
        jsonObject.setKeys(keys);
        // Act & Assert
        assertTrue(jsonObject.containsKey("alpha"), "Should find String key in keys array");
        assertTrue(jsonObject.containsKey(42), "Should find Integer key in keys array");
        assertTrue(jsonObject.containsKey(null), "Should find null key in keys array");
        assertFalse(jsonObject.containsKey("beta"), "Should not find a key that is not in the array");
    }

    /**
     * When the {@code keys} array is present, the underlying map must be ignored.
     */
    @Test
    void containsKey_ignoresJsonStore_whenKeysArrayPresent() {
        // Arrange: put a key into the map but also set a different keys array.
        jsonObject.put("mapKey", "value");
        jsonObject.setKeys(new Object[] { "arrayKey" });
        // Act & Assert
        assertTrue(jsonObject.containsKey("arrayKey"), "Key from keys array must be found");
        assertFalse(jsonObject.containsKey("mapKey"), "Key stored in jsonStore must be ignored when keys array exists");
    }

    /**
     * When the {@code keys} array is {@code null}, the method should delegate to the internal map.
     */
    @Test
    void containsKey_delegatesToJsonStore_whenKeysArrayNull() {
        // No call to setKeys – the internal array stays {@code null}.
        jsonObject.put("first", 1);
        jsonObject.put(2, "second");
        jsonObject.put(null, "nullKey");
        assertTrue(jsonObject.containsKey("first"));
        assertTrue(jsonObject.containsKey(2));
        assertTrue(jsonObject.containsKey(null));
        assertFalse(jsonObject.containsKey("missing"));
    }

    /**
     * Verify that a freshly created {@link JsonObject} (no keys array, empty map) returns {@code false}
     * for any key.
     */
    @Test
    void containsKey_emptyObject_returnsFalse() {
        assertFalse(jsonObject.containsKey("anything"));
        assertFalse(jsonObject.containsKey(null));
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideStandardContainsKeyCases")
    void containsKey_standardCases(Object key, boolean expected, String description, Object[] keysArray, Object[][] mapPairs) {
        // Arrange
        if (keysArray != null) {
            jsonObject.setKeys(keysArray);
        }
        if (mapPairs != null) {
            for (Object[] pair : mapPairs) {
                jsonObject.put(pair[0], pair[1]);
            }
        }
        // Act
        boolean result = jsonObject.containsKey(key);
        // Assert
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideAdditionalContainsKeyCases")
    void containsKey_additionalCases(Object key, boolean expected, String description, Object[] keysArray, Object[][] mapPairs) {
        // Arrange
        if (keysArray != null) {
            jsonObject.setKeys(keysArray);
        }
        if (mapPairs != null) {
            for (Object[] pair : mapPairs) {
                jsonObject.put(pair[0], pair[1]);
            }
        }
        // Act
        boolean result = jsonObject.containsKey(key);
        // Assert
        assertEquals(expected, result, description);
    }

    @Test
    void containsKey_badEqualsThrowsRuntimeException() {
        // Arrange: keys array is non‑null; the key's equals() throws.
        jsonObject.setKeys(new Object[] { "dummy" });
        BadEquals badKey = new BadEquals();
        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class, () -> jsonObject.containsKey(badKey), "Expected RuntimeException from BadEquals.equals()");
        assertEquals("Bad equals", ex.getMessage());
    }

    @Test
    void containsKey_badHashThrowsRuntimeException() {
        // Arrange: keys field is null; map lookup will invoke hashCode() which throws.
        BadHash badKey = new BadHash();
        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class, () -> jsonObject.containsKey(badKey), "Expected RuntimeException from BadHash.hashCode()");
        assertEquals("Bad hash", ex.getMessage());
    }
}
