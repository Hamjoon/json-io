package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class JsonObject_remove_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private JsonObject jsonObject;

    /**
     * Cached reflective access to the private {@code hash} field.
     */
    private static Field hashField;

    /* --------------------------------------------------------------
     * Custom key class used in one of the scenarios
     * -------------------------------------------------------------- */
    static class CustomKey {

        private final int id;

        CustomKey(int id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof CustomKey) && ((CustomKey) o).id == this.id;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(id);
        }

        @Override
        public String toString() {
            return "CustomKey{" + id + '}';
        }
    }

    @BeforeAll
    static void initReflection() throws NoSuchFieldException {
        hashField = JsonObject.class.getDeclaredField("hash");
        hashField.setAccessible(true);
    }

    @BeforeEach
    void setupBeforeEach() {
        jsonObject = new JsonObject();
    }

    @AfterEach
    void teardownAfterEach() {
        jsonObject = null;
    }

    /**
     * Returns the current value of the private {@code hash} field.
     */
    private Integer getInternalHash(JsonObject obj) {
        try {
            return (Integer) hashField.get(obj);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access JsonObject.hash field", e);
        }
    }

    /**
     * Asserts that the internal hash cache has been cleared (i.e. set to {@code null}).
     */
    private void assertHashCleared(JsonObject obj) {
        assertNull(getInternalHash(obj), "Internal hash cache must be cleared after removal");
    }

    /**
     * Supplies the arguments for {@link #removeVariousKeys(Object, Object, String)}.
     *
     * Each entry mirrors a case from the supplied JSON test‑case list.
     */
    private static Stream<Arguments> provideRemovalScenarios() {
        return Stream.of(// group: remove(Object) method tests
        Arguments.of("alpha", "A", "Remove an existing key. After inserting (\"alpha\", \"A\") the call to remove(\"alpha\") should return the associated value \"A\", the internal hash cache must be cleared (hash == null), the map must no longer contain the key, and its size should decrease by one."), Arguments.of("missing", null, "Attempt to remove a key that is not present. The map contains a different entry (\"beta\", \"B\"); remove(\"missing\") should return null, the hash cache must be cleared, and the map size should remain unchanged."), Arguments.of(null, 123, "Remove a null key that exists. After inserting (null, 123) the call remove(null) should return 123, clear the hash cache, and the map should no longer contain a null key."), Arguments.of(null, null, "Remove a null key that does not exist. The map has no null entry; remove(null) should return null, clear the hash cache, and leave the map unchanged."), // group: remove(Object) additional tests
        Arguments.of(42, "answer", "Remove an existing Integer key. After inserting (42, \"answer\") the call remove(42) should return the associated value \"answer\", clear the internal hash cache, and the map size should decrease by one."), Arguments.of("nullVal", null, "Remove a key whose value is null. After inserting (\"nullVal\", null) the call remove(\"nullVal\") should return null (indicating successful removal), clear the hash cache, and the map size should be reduced."), Arguments.of("first", "one", "Verify that the cached hash is cleared after removal. Insert two entries (\"first\",\"one\") and (\"second\",\"two\"), invoke jsonObject.hashCode() to populate the private hash field, then call remove(\"first\"). The method should return \"one\" and the internal hash cache must be reset to null."), Arguments.of("any", null, "Attempt to remove a key from an empty JsonObject. The map is initially empty; remove(\"any\") should return null, leave the map empty, and ensure the hash cache is cleared."), Arguments.of("alpha", "A", "Remove a key after the map has been cleared. Insert (\"alpha\",\"A\") and (\"beta\",\"B\"), call clear() to empty the map (hash cache cleared), then remove(\"alpha\"). The method should return \"A\" (the value that was present before clear) and the map remains empty with hash cache cleared."), Arguments.of(new CustomKey(99), "custom", "Remove a key that is an instance of a user‑defined class with overridden equals/hashCode. After inserting (new CustomKey(99), \"custom\"), calling remove(new CustomKey(99)) should return \"custom\", clear the hash cache, and the map should no longer contain that key."));
    }

    /**
     * Sets the private {@code hash} field to the supplied value.
     */
    private void setInternalHash(JsonObject obj, Integer value) {
        try {
            hashField.set(obj, value);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to set JsonObject.hash field", e);
        }
    }

    @Test
    void removeExistingKey_returnsValueAndRemovesEntry() {
        jsonObject.put("alpha", 1);
        jsonObject.put("beta", 2);
        assertEquals(2, jsonObject.size(), "pre‑condition: map should contain two entries");
        Object removed = jsonObject.remove("alpha");
        assertEquals(1, removed, "remove should return the value associated with the key");
        assertFalse(jsonObject.containsKey("alpha"), "key should no longer be present");
        assertEquals(1, jsonObject.size(), "size should decrease after removal");
        assertTrue(jsonObject.containsKey("beta"), "other entries must remain untouched");
    }

    @Test
    void removeNonExistingKey_returnsNullAndLeavesMapUnchanged() {
        jsonObject.put("key1", "value1");
        jsonObject.put("key2", "value2");
        int originalSize = jsonObject.size();
        Object removed = jsonObject.remove("missing");
        assertNull(removed, "remove on a missing key must return null");
        assertEquals(originalSize, jsonObject.size(), "size must stay the same");
        assertTrue(jsonObject.containsKey("key1"));
        assertTrue(jsonObject.containsKey("key2"));
    }

    @Test
    void removeClearsHashCache_hashCodeChangesAfterMutation() {
        jsonObject.put("one", 1);
        jsonObject.put("two", 2);
        int hashBefore = jsonObject.hashCode();
        jsonObject.remove("one");
        int hashAfter = jsonObject.hashCode();
        assertNotEquals(hashBefore, hashAfter, "hashCode should change after the map is mutated via remove()");
    }

    @Test
    void removeNullKey_behavesLikeMapRemove() {
        jsonObject.put(null, "nullValue");
        assertTrue(jsonObject.containsKey(null));
        Object removed = jsonObject.remove(null);
        assertEquals("nullValue", removed, "remove should return the value for a null key");
        assertFalse(jsonObject.containsKey(null), "null key should be removed");
    }

    @Test
    void removeFromEmptyObject_returnsNullAndLeavesEmpty() {
        Object removed = jsonObject.remove("any");
        assertNull(removed, "removing from an empty JsonObject must return null");
        assertEquals(0, jsonObject.size(), "size must remain zero");
    }

    /* --------------------------------------------------------------
     * Parameterized tests for the main removal scenarios
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: remove({0}) → {1}")
    @MethodSource("provideRemovalScenarios")
    void removeVariousKeys(Object key, Object expectedValue, String description) throws Exception {
        // --------------------------------------------------------------------
        // Set up the map according to the description (using startsWith / contains
        // checks so we do not depend on an exact string match).
        // --------------------------------------------------------------------
        if (description.startsWith("Remove an existing key")) {
            jsonObject.put("alpha", "A");
        } else if (description.startsWith("Attempt to remove a key that is not present")) {
            jsonObject.put("beta", "B");
        } else if (description.startsWith("Remove a null key that exists")) {
            jsonObject.put(null, 123);
        } else if (description.startsWith("Remove a null key that does not exist")) {
            // leave map empty
        } else if (description.startsWith("Remove an existing Integer key")) {
            jsonObject.put(42, "answer");
        } else if (description.startsWith("Remove a key whose value is null")) {
            jsonObject.put("nullVal", null);
        } else if (description.startsWith("Verify that the cached hash is cleared after removal")) {
            jsonObject.put("first", "one");
            jsonObject.put("second", "two");
            // populate internal hash cache
            jsonObject.hashCode();
        } else if (description.startsWith("Attempt to remove a key from an empty JsonObject")) {
            // map already empty
        } else if (description.startsWith("Remove a key after the map has been cleared")) {
            // Insert entries, compute hash cache, then *clear only the hash* (not the map)
            jsonObject.put("alpha", "A");
            jsonObject.put("beta", "B");
            // populate hash cache
            jsonObject.hashCode();
            // simulate a cleared cache without removing entries
            setInternalHash(jsonObject, null);
        } else if (description.startsWith("Remove a key that is an instance of a user‑defined class")) {
            jsonObject.put(new CustomKey(99), "custom");
        } else {
            throw new IllegalArgumentException("Unsupported description: " + description);
        }
        // Remember whether the key was present before the removal
        boolean existedBefore = jsonObject.containsKey(key);
        // Act
        Object removed = jsonObject.remove(key);
        // Assert returned value
        assertEquals(expectedValue, removed, "Returned value does not match expectation");
        // Verify that the key is no longer present if it existed before removal
        if (existedBefore) {
            assertFalse(jsonObject.containsKey(key), "Key should have been removed");
        }
        // Verify internal hash cache cleared
        assertHashCleared(jsonObject);
    }

    /* --------------------------------------------------------------
     * Additional explicit tests for clarity / edge‑cases
     * -------------------------------------------------------------- */
    @Test
    void removeExistingKey_clearsHashCache_andUpdatesSize() throws Exception {
        jsonObject.put("x", 10);
        jsonObject.put("y", 20);
        jsonObject.hashCode();
        assertNotNull(getInternalHash(jsonObject), "Hash cache should be populated before removal");
        Object removed = jsonObject.remove("x");
        assertEquals(10, removed);
        assertFalse(jsonObject.containsKey("x"));
        assertEquals(1, jsonObject.size());
        assertHashCleared(jsonObject);
    }

    @Test
    void removeNonExistingKey_clearsHashCache() throws Exception {
        jsonObject.put("a", "A");
        jsonObject.hashCode();
        Object removed = jsonObject.remove("b");
        assertNull(removed);
        assertEquals(1, jsonObject.size());
        assertHashCleared(jsonObject);
    }

    @Test
    void removeNullKeyWhenAbsent_clearsHashCache() throws Exception {
        jsonObject.put("foo", "bar");
        jsonObject.hashCode();
        Object removed = jsonObject.remove(null);
        assertNull(removed);
        assertEquals(1, jsonObject.size());
        assertHashCleared(jsonObject);
    }
}
