package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class JsonWriter_ensureJsonPrimitiveKeys_Test {

    private static Stream<Arguments> provideJsonCases() {
        return Stream.of(// 1. empty map → true
        Arguments.of(Collections.emptyMap(), true, "An empty map has no keys, therefore the method should return true."), // 2. all‑String keys → true
        Arguments.of(Map.of("name", "Alice", "city", "Wonderland", "role", "admin"), true, "All keys are instances of String; the method should return true."), // 3. non‑String key (Integer) → false
        Arguments.of(Map.of(123, "Bob", "name", "Bob"), false, "The key \"id\" is an Integer, not a String; the method should return false."), // 4. map containing a null key → false
        Arguments.of(new HashMap<Object, Object>() {

            {
                put(null, "nullKey");
                put("valid", "yes");
            }
        }, false, "The map contains a null key; instanceof String evaluates to false, so the method should return false."), // 5. mixed key types (String and Boolean) → false
        Arguments.of(new HashMap<Object, Object>() {

            {
                put("status", "active");
                put(true, "enabled");
                put("count", "10");
            }
        }, false, "Mixed key types (String and Boolean) are present; the method should detect the non‑String key and return false."));
    }

    @Test
    void ensureJsonPrimitiveKeys_AllStringKeys_ReturnsTrue() {
        Map<String, Object> map = new HashMap<>();
        map.put("first", 1);
        map.put("second", "value");
        map.put("third", Collections.emptyList());
        boolean result = JsonWriter.ensureJsonPrimitiveKeys(map);
        assertTrue(result, "Method should return true when all keys are strings");
    }

    @Test
    void ensureJsonPrimitiveKeys_EmptyMap_ReturnsTrue() {
        Map<Object, Object> empty = new HashMap<>();
        boolean result = JsonWriter.ensureJsonPrimitiveKeys(empty);
        assertTrue(result, "Method should return true for an empty map");
    }

    @Test
    void ensureJsonPrimitiveKeys_NonStringKey_ReturnsFalse() {
        Map<Object, Object> map = new HashMap<>();
        map.put("stringKey", "value");
        // non‑String key
        map.put(42, "intKey");
        // another non‑String key
        map.put(new Object(), "objKey");
        boolean result = JsonWriter.ensureJsonPrimitiveKeys(map);
        assertFalse(result, "Method should return false when any key is not a String");
    }

    @Test
    void ensureJsonPrimitiveKeys_NullKey_ReturnsFalse() {
        Map<Object, Object> map = new HashMap<>();
        // null is not an instance of String
        map.put(null, "nullKey");
        boolean result = JsonWriter.ensureJsonPrimitiveKeys(map);
        assertFalse(result, "Method should return false when a key is null");
    }

    @Test
    void ensureJsonPrimitiveKeys_MixedKeyTypes_ReturnsFalse() {
        Map<Object, Object> map = new LinkedHashMap<>();
        map.put("a", 1);
        // Integer key
        map.put(2, "b");
        map.put("c", 3);
        boolean result = JsonWriter.ensureJsonPrimitiveKeys(map);
        assertFalse(result, "Method should return false when map contains mixed key types");
    }

    @Test
    void ensureJsonPrimitiveKeys_NullMap_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> JsonWriter.ensureJsonPrimitiveKeys(null), "Passing a null map reference should throw NullPointerException");
    }

    @Test
    void ensureJsonPrimitiveKeys_MapKeySetThrowsRuntimeException_Propagates() {
        // Mock a Map whose keySet() method throws a RuntimeException
        @SuppressWarnings("unchecked")
        Map<Object, Object> mockMap = mock(Map.class);
        when(mockMap.keySet()).thenThrow(new RuntimeException("keySet failure"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> JsonWriter.ensureJsonPrimitiveKeys(mockMap), "The RuntimeException from keySet() should be propagated");
        assertEquals("keySet failure", ex.getMessage());
    }

    @Test
    void ensureJsonPrimitiveKeys_IteratorThrowsConcurrentModificationException_Propagates() {
        // Mock a Map whose keySet().iterator() throws CME on the first next() call
        @SuppressWarnings("unchecked")
        Map<Object, Object> mockMap = mock(Map.class);
        Set<Object> mockSet = mock(Set.class);
        Iterator<Object> mockIter = mock(Iterator.class);
        when(mockMap.keySet()).thenReturn(mockSet);
        when(mockSet.iterator()).thenReturn(mockIter);
        when(mockIter.hasNext()).thenReturn(true);
        when(mockIter.next()).thenThrow(new ConcurrentModificationException("CME"));
        assertThrows(ConcurrentModificationException.class, () -> JsonWriter.ensureJsonPrimitiveKeys(mockMap), "The ConcurrentModificationException from the iterator should be propagated");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideJsonCases")
    void ensureJsonPrimitiveKeys_Parameterized(Map<Object, Object> map, boolean expected, String description) {
        boolean result = JsonWriter.ensureJsonPrimitiveKeys(map);
        assertEquals(expected, result, description);
    }
}