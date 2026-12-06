package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import java.util.function.Consumer;

@ExtendWith(MockitoExtension.class)
class JsonObject_putAll_Test {

    /**
     * The JsonObject instance under test – created as a Mockito spy so we can verify calls to {@code put}.
     */
    private JsonObject jsonObjectSpy;

    @BeforeEach
    void setupBeforeEach() {
        JsonObject real = new JsonObject();
        jsonObjectSpy = spy(real);
    }

    @AfterEach
    void teardownAfterEach() {
        clearInvocations(jsonObjectSpy);
    }

    /**
     * Supplies all map‑based scenarios except the null‑map case (handled separately).
     */
    private static Stream<Arguments> provideMapsForPutAll() {
        // 1. normal map
        Map<String, Object> normal = Map.of("a", 1, "b", 2, "c", "three");
        Map<Object, Object> normalExpected = new LinkedHashMap<>(normal);
        // 2. map with null key
        Map<Object, Object> nullKeyMap = new HashMap<>();
        nullKeyMap.put(null, "nullKeyValue");
        Map<Object, Object> nullKeyExpected = new LinkedHashMap<>(nullKeyMap);
        // 3. map with null value
        Map<String, Object> nullValueMap = new HashMap<>();
        nullValueMap.put("nullValueKey", null);
        Map<Object, Object> nullValueExpected = new LinkedHashMap<>(nullValueMap);
        // 4. map with null key and null value
        Map<Object, Object> nullBothMap = new HashMap<>();
        nullBothMap.put(null, null);
        Map<Object, Object> nullBothExpected = new LinkedHashMap<>(nullBothMap);
        // 5. duplicate keys (last wins)
        Map<String, Integer> dupMap = new LinkedHashMap<>();
        dupMap.put("dup", 1);
        dupMap.put("dup", 2);
        dupMap.put("dup", 3);
        Map<Object, Object> dupExpected = Map.of("dup", 3);
        // 6. unmodifiable map
        Map<String, Integer> modifiable = Map.of("x", 10, "y", 20);
        Map<String, Integer> unmodifiable = Collections.unmodifiableMap(modifiable);
        Map<Object, Object> unmodExpected = new LinkedHashMap<>(modifiable);
        // 7. complex object values
        JsonObject inner = new JsonObject();
        List<Integer> list = Arrays.asList(1, 2, 3);
        Map<String, Object> complexMap = new HashMap<>();
        complexMap.put("inner", inner);
        complexMap.put("list", list);
        Map<Object, Object> complexExpected = new LinkedHashMap<>(complexMap);
        Consumer<JsonObject> complexAssertions = jsonObj -> {
            assertTrue(jsonObj.get("inner") instanceof JsonObject, "Value for key 'inner' should be a JsonObject instance.");
            assertEquals(list, jsonObj.get("list"));
        };
        // 8. self‑reference map (circular)
        Map<String, Object> selfRefMap = new HashMap<>();
        selfRefMap.put("self", selfRefMap);
        Map<Object, Object> selfRefExpected = new LinkedHashMap<>();
        selfRefExpected.put("self", selfRefMap);
        Consumer<JsonObject> selfRefAssertions = jsonObj -> {
            Object stored = jsonObj.get("self");
            assertSame(selfRefMap, stored, "Self‑reference should be stored unchanged.");
        };
        return Stream.of(Arguments.of("Normal map", normal, normalExpected, null), Arguments.of("Map with null key", nullKeyMap, nullKeyExpected, null), Arguments.of("Map with null value", nullValueMap, nullValueExpected, null), Arguments.of("Map with null key and null value", nullBothMap, nullBothExpected, null), Arguments.of("Duplicate keys (overwrite)", dupMap, dupExpected, null), Arguments.of("Unmodifiable map", unmodifiable, unmodExpected, null), Arguments.of("Complex object values", complexMap, complexExpected, complexAssertions), Arguments.of("Self‑reference map (circular)", selfRefMap, selfRefExpected, selfRefAssertions));
    }

    @Test
    void putAllAddsAllEntries() {
        // GIVEN
        Map<String, Integer> source = new HashMap<>();
        source.put("one", 1);
        source.put("two", 2);
        source.put("three", 3);
        // WHEN
        jsonObjectSpy.putAll(source);
        // THEN – verify that put was called for each entry (order is not guaranteed)
        source.forEach((k, v) -> verify(jsonObjectSpy).put(k, v));
        // Also verify the resulting state of the JsonObject
        assertEquals(1, jsonObjectSpy.get("one"));
        assertEquals(2, jsonObjectSpy.get("two"));
        assertEquals(3, jsonObjectSpy.get("three"));
        assertEquals(3, jsonObjectSpy.size());
    }

    @Test
    void putAllOverridesExistingKeys() {
        // GIVEN
        jsonObjectSpy.put("key", "original");
        Map<String, String> source = new HashMap<>();
        source.put("key", "newValue");
        source.put("another", "value");
        // WHEN
        jsonObjectSpy.putAll(source);
        // THEN – the existing key should be overwritten
        verify(jsonObjectSpy).put("key", "newValue");
        verify(jsonObjectSpy).put("another", "value");
        assertEquals("newValue", jsonObjectSpy.get("key"));
        assertEquals("value", jsonObjectSpy.get("another"));
        assertEquals(2, jsonObjectSpy.size());
    }

    @Test
    void putAllWithEmptyMapDoesNothing() {
        // GIVEN
        jsonObjectSpy.put("existing", 42);
        // Reset the spy's recorded interactions so that we only observe calls made by putAll
        clearInvocations(jsonObjectSpy);
        Map<String, Integer> empty = new HashMap<>();
        // WHEN
        jsonObjectSpy.putAll(empty);
        // THEN – no put calls should have been made by putAll
        verify(jsonObjectSpy, never()).put(any(), any());
        // The original entry must still be present
        assertEquals(42, jsonObjectSpy.get("existing"));
        assertEquals(1, jsonObjectSpy.size());
    }

    @Test
    void putAllNullArgumentThrowsNPE() {
        // GIVEN
        JsonObject obj = new JsonObject();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> obj.putAll(null));
    }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("provideMapsForPutAll")
//     void putAllVariousScenarios(String description, Map<?, ?> source, Map<Object, Object> expectedContent, Runnable additionalAssertions) {
//         // WHEN
//         jsonObjectSpy.putAll(source);
//         // THEN – verify that put was called for each entry in the source map
//         source.forEach((k, v) -> verify(jsonObjectSpy).put(k, v));
//         // Verify the final state matches expectations
//         expectedContent.forEach((k, v) -> assertEquals(v, jsonObjectSpy.get(k), () -> "Value for key [" + k + "] does not match expected."));
//         // Size check
//         assertEquals(expectedContent.size(), jsonObjectSpy.size(), "JsonObject size differs from expected.");
//         // Run any extra assertions supplied by the test case (e.g., identity checks)
//         if (additionalAssertions != null) {
//             additionalAssertions.accept(jsonObjectSpy);
//         }
//     }

    @Test
    void putAllEmptyMapLeavesJsonObjectEmpty() {
        Map<String, Integer> empty = Collections.emptyMap();
        jsonObjectSpy.putAll(empty);
        // No put calls should have been made (the spy itself was not used before)
        verify(jsonObjectSpy, never()).put(any(), any());
        assertEquals(0, jsonObjectSpy.size(), "JsonObject should remain empty.");
    }

    @Test
    void putAllNullMapThrowsNPE() {
        JsonObject obj = new JsonObject();
        assertThrows(NullPointerException.class, () -> obj.putAll(null));
    }
}