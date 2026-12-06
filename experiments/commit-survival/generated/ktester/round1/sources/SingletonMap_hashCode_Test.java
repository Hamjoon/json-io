package com.cedarsoftware.io.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link SingletonMap#hashCode()}.
 */
@ExtendWith(MockitoExtension.class)
class SingletonMapHashCodeTest {

    /** Helper class whose {@code hashCode()} throws an exception. */
    private static class BadKey {
        @Override
        public int hashCode() {
            throw new IllegalStateException("bad key");
        }
    }

    /** Helper class whose {@code hashCode()} throws an exception. */
    private static class BadValue {
        @Override
        public int hashCode() {
            throw new IllegalArgumentException("bad value");
        }
    }

    @Test
    void hashCode_returnsZeroWhenMapIsEmpty() {
        // The default constructor leaves the internal key as UNINITIALIZED,
        // which makes hashCode() return 0 according to the implementation.
        SingletonMap<Object, Object> map = new SingletonMap<>();
        assertEquals(0, map.hashCode(),
                "hashCode() should return 0 when the map is empty (key is UNINITIALIZED)");
    }

    @Test
    void hashCode_combinesKeyAndValueHashCodesWhenBothArePresent() {
        String key = "testKey";
        Integer value = 12345;
        // Construct the map with explicit non‑null key and value.
        SingletonMap<String, Integer> map = new SingletonMap<>(key, value);
        // Expected result per the implementation: key.hashCode() ^ value.hashCode()
        int expected = key.hashCode() ^ value.hashCode();
        assertEquals(expected, map.hashCode(),
                "hashCode() should XOR the key and value hash codes when both are initialized");
    }

    @Test
    void hashCode_returnsKeyHashWhenValueIsNull() {
        // Insert a non‑null key with a null value. The value contributes 0.
        SingletonMap<String, Object> map = new SingletonMap<>();
        map.put("testKey", null);
        // value is null → contributes 0
        int expected = "testKey".hashCode();
        assertEquals(expected, map.hashCode(),
                "hashCode() should return key.hashCode() when value is null");
    }

    @Test
    void hashCode_throwsNullPointerExceptionWhenKeyIsNull() {
        // Explicitly set a null key via put(null, "val").
        SingletonMap<Object, String> map = new SingletonMap<>();
        map.put(null, "val");
        // The internal key becomes null; calling hashCode() should NPE.
        assertThrows(NullPointerException.class, map::hashCode,
                "hashCode() should throw NullPointerException when the internal key is null");
    }

    @Test
    void hashCode_returnsZeroAfterClear() {
        // Insert a pair, then clear the map – internal state returns to UNINITIALIZED.
        SingletonMap<String, String> map = new SingletonMap<>();
        map.put("k", "v");
        map.clear();
        assertEquals(0, map.hashCode(),
                "hashCode() should revert to 0 after clear() resets the internal key");
    }

    @Test
    void hashCode_propagatesExceptionFromKeyHashCode() {
        // Key's hashCode throws IllegalStateException; map.hashCode() must propagate it.
        SingletonMap<BadKey, String> map = new SingletonMap<>();
        map.put(new BadKey(), "value");
        IllegalStateException ex = assertThrows(IllegalStateException.class, map::hashCode,
                "hashCode() should propagate IllegalStateException thrown by key.hashCode()");
        assertEquals("bad key", ex.getMessage());
    }

    @Test
    void hashCode_propagatesExceptionFromValueHashCode() {
        // Value's hashCode throws IllegalArgumentException; map.hashCode() must propagate it.
        SingletonMap<String, BadValue> map = new SingletonMap<>();
        map.put("key", new BadValue());
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, map::hashCode,
                "hashCode() should propagate IllegalArgumentException thrown by value.hashCode()");
        assertEquals("bad value", ex.getMessage());
    }
}