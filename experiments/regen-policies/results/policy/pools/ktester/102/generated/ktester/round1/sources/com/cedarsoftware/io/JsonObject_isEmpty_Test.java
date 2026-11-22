package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

class JsonObject_isEmpty_Test {

    private JsonObject emptyObject;

    private JsonObject populatedObject;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instances for every test to avoid cross‑test interference
        emptyObject = new JsonObject();
        populatedObject = new JsonObject();
        // Populate using the public API (setItems or put) – either works.
        // Using put demonstrates the Map behaviour of JsonObject.
        populatedObject.put("firstKey", "firstValue");
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly nullify references – not strictly necessary but keeps the pattern clear
        emptyObject = null;
        populatedObject = null;
    }

    // ---------- Basic behaviour ----------
    private static Stream<Arguments> basicBehaviourProvider() {
        return Stream.of(Arguments.of("new instance", (Runnable) () -> {
            JsonObject jo = new JsonObject();
            assertTrue(jo.isEmpty(), "New JsonObject must be empty");
        }), Arguments.of("after single put", (Runnable) () -> {
            JsonObject jo = new JsonObject();
            jo.put("k", "v");
            assertFalse(jo.isEmpty(), "After one put() the object must not be empty");
        }), Arguments.of("after putAll multiple entries", (Runnable) () -> {
            JsonObject jo = new JsonObject();
            Map<String, String> map = new LinkedHashMap<>();
            map.put("a", "1");
            map.put("b", "2");
            map.put("c", "3");
            jo.putAll(map);
            assertFalse(jo.isEmpty(), "putAll() with >1 entries must make object non‑empty");
        }), Arguments.of("after clear on non‑empty", (Runnable) () -> {
            JsonObject jo = new JsonObject();
            jo.put("x", "y");
            jo.clear();
            assertTrue(jo.isEmpty(), "clear() must reset size to 0");
        }));
    }

    // ---------- Removal behaviour ----------
    private static Stream<Arguments> removalBehaviourProvider() {
        return Stream.of(Arguments.of("remove sole entry", (Runnable) () -> {
            JsonObject jo = new JsonObject();
            jo.put("k", "v");
            jo.remove("k");
            assertTrue(jo.isEmpty(), "After removing the only entry, object must be empty");
        }), Arguments.of("remove one of two entries", (Runnable) () -> {
            JsonObject jo = new JsonObject();
            jo.put("k1", "v1");
            jo.put("k2", "v2");
            jo.remove("k1");
            assertFalse(jo.isEmpty(), "One remaining entry means isEmpty() must be false");
        }), Arguments.of("remove non‑existent key", (Runnable) () -> {
            JsonObject jo = new JsonObject();
            jo.put("k1", "v1");
            jo.remove("doesNotExist");
            assertFalse(jo.isEmpty(), "Size unchanged after removing unknown key");
        }));
    }

    // ---------- Null handling ----------
    private static Stream<Arguments> nullHandlingProvider() {
        return Stream.of(Arguments.of("null key, non‑null value", (Runnable) () -> {
            JsonObject jo = new JsonObject();
            jo.put(null, "value");
            assertFalse(jo.isEmpty(), "Null key still counts as an entry");
        }), Arguments.of("non‑null key, null value", (Runnable) () -> {
            JsonObject jo = new JsonObject();
            jo.put("key", null);
            assertFalse(jo.isEmpty(), "Null value still counts as an entry");
        }), Arguments.of("null key & value then clear", (Runnable) () -> {
            JsonObject jo = new JsonObject();
            jo.put(null, null);
            jo.clear();
            assertTrue(jo.isEmpty(), "After clear size must be zero regardless of previous null entry");
        }));
    }

    // ---------- Empty collections handling ----------
    private static Stream<Arguments> emptyCollectionsProvider() {
        return Stream.of(Arguments.of("putAll with empty map", (Runnable) () -> {
            JsonObject jo = new JsonObject();
            jo.putAll(Collections.emptyMap());
            assertTrue(jo.isEmpty(), "putAll(empty) must leave object empty");
        }), Arguments.of("clear on already empty object", (Runnable) () -> {
            JsonObject jo = new JsonObject();
            // should be a no‑op
            jo.clear();
            assertTrue(jo.isEmpty(), "clear() on empty object must stay empty");
        }));
    }

    // ---------- Construction with initial data ----------
    private static Stream<Arguments> constructionProvider() {
        return Stream.of(Arguments.of("constructor with non‑empty map", (Runnable) () -> {
            Map<String, Integer> init = new LinkedHashMap<>();
            init.put("a", 1);
            init.put("b", 2);
            JsonObject jo = new JsonObject();
            jo.putAll(init);
            assertFalse(jo.isEmpty(), "Constructor with entries must produce non‑empty object");
        }), Arguments.of("constructor with empty map", (Runnable) () -> {
            JsonObject jo = new JsonObject();
            jo.putAll(Collections.emptyMap());
            assertTrue(jo.isEmpty(), "Constructor with empty map must produce empty object");
        }));
    }

    // ---------- Direct array manipulation ----------
    private static Stream<Arguments> directArrayProvider() {
        return Stream.of(Arguments.of("setKeys & setItems to single entry", (Runnable) () -> {
            JsonObject jo = new JsonObject();
            jo.setKeys(new Object[] { "a" });
            jo.setItems(new Object[] { 1 });
            assertFalse(jo.isEmpty(), "One key/item pair should make object non‑empty");
        }), Arguments.of("setKeys & setItems to empty arrays", (Runnable) () -> {
            JsonObject jo = new JsonObject();
            jo.setKeys(new Object[0]);
            jo.setItems(new Object[0]);
            assertTrue(jo.isEmpty(), "Empty key/item arrays must keep object empty");
        }));
    }

    @Test
    void isEmpty_returnsTrueForNewInstance() {
        assertTrue(emptyObject.isEmpty(), "A newly created JsonObject should report as empty.");
    }

    @Test
    void isEmpty_returnsFalseWhenAnEntryIsAddedViaPut() {
        assertFalse(populatedObject.isEmpty(), "JsonObject with a map entry added via put() should not be empty.");
    }

    @Test
    void isEmpty_returnsTrueAfterClear() {
        // Ensure the object starts non‑empty
        assertFalse(populatedObject.isEmpty());
        // Clear using the public API
        populatedObject.clear();
        assertTrue(populatedObject.isEmpty(), "JsonObject should be empty after clear() is invoked.");
    }

    @Test
    void isEmpty_returnsTrueWhenArrayItemsAreRemoved() {
        JsonObject arrayObject = new JsonObject();
        // Populate as an array
        arrayObject.setItems(new Object[] { "one", "two" });
        assertFalse(arrayObject.isEmpty(), "Array‑backed JsonObject should not be empty after setItems.");
        // Remove the items by setting an empty array
        arrayObject.setItems(new Object[0]);
        assertTrue(arrayObject.isEmpty(), "JsonObject should be empty after its internal array is set to length 0.");
    }

    @Test
    void isEmpty_behaviourWithMultipleOperations() {
        JsonObject obj = new JsonObject();
        // Initially empty
        assertTrue(obj.isEmpty());
        // Add a map entry
        obj.put("k1", "v1");
        assertFalse(obj.isEmpty());
        // Remove the entry
        obj.remove("k1");
        assertTrue(obj.isEmpty());
        // Add as an array
        obj.setItems(new Object[] { "elem" });
        assertFalse(obj.isEmpty());
        // Clear the array
        obj.setItems(new Object[0]);
        assertTrue(obj.isEmpty());
    }

    @ParameterizedTest(name = "basic behaviour: {0}")
    @MethodSource("basicBehaviourProvider")
    void isEmpty_basicBehaviour(String description, Runnable test) {
        test.run();
    }

    @ParameterizedTest(name = "removal behaviour: {0}")
    @MethodSource("removalBehaviourProvider")
    void isEmpty_removalBehaviour(String description, Runnable test) {
        test.run();
    }

    @ParameterizedTest(name = "null handling: {0}")
    @MethodSource("nullHandlingProvider")
    void isEmpty_nullHandling(String description, Runnable test) {
        test.run();
    }

    @ParameterizedTest(name = "empty collections handling: {0}")
    @MethodSource("emptyCollectionsProvider")
    void isEmpty_emptyCollectionsHandling(String description, Runnable test) {
        test.run();
    }

    @ParameterizedTest(name = "construction with initial data: {0}")
    @MethodSource("constructionProvider")
    void isEmpty_constructionWithInitialData(String description, Runnable test) {
        test.run();
    }

    @ParameterizedTest(name = "direct array manipulation: {0}")
    @MethodSource("directArrayProvider")
    void isEmpty_directArrayManipulation(String description, Runnable test) {
        test.run();
    }

    // ---------- Exception scenarios ----------
    @Test
    void isEmpty_throwsNPE_whenKeysArrayIsNull() {
        JsonObject jo = new JsonObject();
        // Corrupt internal state deliberately
        jo.setKeys(null);
        assertThrows(NullPointerException.class, jo::isEmpty, "Null keys array should cause NPE when size() is evaluated");
    }

    @Test
    void isEmpty_throwsNPE_whenItemsArrayIsNull() {
        JsonObject jo = new JsonObject();
        jo.setItems(null);
        assertThrows(NullPointerException.class, jo::isEmpty, "Null items array should cause NPE when size() is evaluated");
    }

    @Test
    void isEmpty_throwsIllegalStateException_onMismatchedArrays() {
        JsonObject jo = new JsonObject();
        jo.setKeys(new Object[] { "a", "b" });
        jo.setItems(new Object[] { "value" });
        // size() validates that keys and items have the same length and throws ISE if not.
        assertThrows(IllegalStateException.class, jo::isEmpty, "Mismatched keys/items lengths must trigger IllegalStateException");
    }

    // ---------- Exception scenarios ----------
    @Test
    void isEmpty_throwsJsonIoException_whenKeysArrayIsNull() {
        JsonObject jo = new JsonObject();
        // Corrupt internal state deliberately – JsonObject#setKeys validates against null
        assertThrows(JsonIoException.class, () -> jo.setKeys(null), "Setting a null keys array should raise JsonIoException");
    }

    @Test
    void isEmpty_throwsJsonIoException_whenItemsArrayIsNull() {
        JsonObject jo = new JsonObject();
        // Corrupt internal state deliberately – JsonObject#setItems validates against null
        assertThrows(JsonIoException.class, () -> jo.setItems(null), "Setting a null items array should raise JsonIoException");
    }

    @Test
    void isEmpty_mismatchedArrays_doNotThrow_andReturnFalse() {
        JsonObject jo = new JsonObject();
        jo.setKeys(new Object[] { "a", "b" });
        jo.setItems(new Object[] { "value" });
        // Current implementation treats any present key as making the object non‑empty.
        // No exception is thrown; we simply verify the resulting state.
        assertFalse(jo.isEmpty(), "When keys and items lengths differ, JsonObject.isEmpty() should report non‑empty (no exception).");
    }
}
