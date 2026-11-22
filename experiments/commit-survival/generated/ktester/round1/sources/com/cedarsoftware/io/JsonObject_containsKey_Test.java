import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import static org.junit.jupiter.api.Assertions.*;

class JsonObject_containsKey_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
//     private JsonObject jsonObject;

    class Key {

        private final int id;

        Key(int id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof Key) && (((Key) o).id == this.id);
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }
    }

    /**
     * Simple key class used in a few tests.
     */
//     class Key {

        private final int id;

        Key(int id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof Key) && (((Key) o).id == this.id);
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }
    }

    /**
     * Key with constant hashCode but proper equals implementation.
     */
    static class CollidingKey {

        private final String name;

        CollidingKey(String name) {
            this.name = name;
        }

        // constant to force collision
        @Override
        public int hashCode() {
            return 42;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof JsonObject_containsKey_Test.CollidingKey) && Objects.equals(name, ((JsonObject_containsKey_Test.CollidingKey) o).name);
        }
    }

    @Nested
    class EmptyJsonObjectTests {

        @Test
        void empty_containsKey_anyNonNullKey_returnsFalse() {
            assertFalse(jsonObject.containsKey("anyKey"));
        }

        @Test
        void empty_containsKey_nullKey_returnsFalse() {
            assertFalse(jsonObject.containsKey(null));
        }
    }

    @Nested
    class KeyPresenceTests {

        @Test
        void afterPut_keyIsPresent() {
            jsonObject.put("username", "john");
            assertTrue(jsonObject.containsKey("username"));
        }

        @Test
        void keyNeverAdded_isAbsent() {
            assertFalse(jsonObject.containsKey("missingKey"));
        }
    }

    @Nested
    class NullKeyHandlingTests {

        @Test
        void afterPuttingNullKey_containsKeyNull_isTrue() {
            jsonObject.put(null, "value");
            assertTrue(jsonObject.containsKey(null));
        }

        @Test
        void withoutNullKey_containsKeyNull_isFalse() {
            assertFalse(jsonObject.containsKey(null));
        }
    }

    @Nested
    class RemovalAndClearTests {

        @Test
        void afterRemoval_keyIsAbsent() {
            jsonObject.put("tempKey", "temp");
            jsonObject.remove("tempKey");
            assertFalse(jsonObject.containsKey("tempKey"));
        }

        @Test
        void afterClear_allKeysAbsent() {
            jsonObject.put("first", 1);
            jsonObject.put("second", 2);
            jsonObject.clear();
            assertFalse(jsonObject.containsKey("first"));
            assertFalse(jsonObject.containsKey("second"));
        }
    }

    @Nested
    class DuplicateKeyInsertionTests {

        @Test
        void duplicateKeyOverwrite_stillPresent() {
            jsonObject.put("dupKey", "first");
            // overwrite
            jsonObject.put("dupKey", "second");
            assertTrue(jsonObject.containsKey("dupKey"));
            assertEquals("second", jsonObject.get("dupKey"));
        }
    }

    @Nested
    class EqualButDistinctStringInstanceTests {

        @Test
        void distinctStringInstancesWithSameContent_areEqual() {
            String key1 = new String("equalKey");
            String key2 = new String("equalKey");
            jsonObject.put(key1, "value");
            assertTrue(jsonObject.containsKey(key2));
        }
    }

    @Nested
    class NonStringKeyTypesTests {

        @Test
        void integerKey_isRecognised() {
            jsonObject.put(42, "the answer");
            assertTrue(jsonObject.containsKey(42));
        }

        @Test
        void booleanKey_isRecognised() {
            jsonObject.put(Boolean.TRUE, "yes");
            assertTrue(jsonObject.containsKey(Boolean.TRUE));
        }
    }

    @Nested
    class CollidingKeyTests {

        /**
         * Key with constant hashCode but proper equals implementation.
         */
        static class CollidingKey {

            private final String name;

            CollidingKey(String name) {
                this.name = name;
            }

            // constant to force collision
            @Override
            public int hashCode() {
                return 42;
            }

            @Override
            public boolean equals(Object o) {
                return (o instanceof CollidingKey) && Objects.equals(name, ((CollidingKey) o).name);
            }
        }

        @Test
        void sameHashCodeDifferentEquality_returnsFalse() {
            CollidingKey a = new CollidingKey("A");
            CollidingKey b = new CollidingKey("B");
            jsonObject.put(a, "valueA");
            assertFalse(jsonObject.containsKey(b));
        }
    }

    /**
     * Key with constant hashCode but proper equals implementation.
     */
//     static class CollidingKey {

        private final String name;

        CollidingKey(String name) {
            this.name = name;
        }

        // constant to force collision
        @Override
        public int hashCode() {
            return 42;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof CollidingKey) && Objects.equals(name, ((CollidingKey) o).name);
        }
    }

    /**
     * Key with constant hashCode but proper equals implementation.
     */
//     static class CollidingKey {

        private final String name;

        CollidingKey(String name) {
            this.name = name;
        }

        // constant to force collision
        @Override
        public int hashCode() {
            return 42;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof CollidingKey) && Objects.equals(name, ((CollidingKey) o).name);
        }
    }

    @Nested
    class PutAllMixedKeysTests {

        @Test
        void putAll_includesNullAndRegularKey() {
            Map<Object, Object> source = new LinkedHashMap<>();
            source.put(null, "nullVal");
            source.put("fromMap", 123);
            jsonObject.putAll(source);
            assertTrue(jsonObject.containsKey(null));
            assertTrue(jsonObject.containsKey("fromMap"));
            assertEquals("nullVal", jsonObject.get(null));
            assertEquals(123, jsonObject.get("fromMap"));
        }
    }

    @Nested
    class NullValueKeyTests {

        @Test
        void keyWithNullValue_isStillPresent() {
            jsonObject.put("nullValueKey", null);
            assertTrue(jsonObject.containsKey("nullValueKey"));
            assertNull(jsonObject.get("nullValueKey"));
        }
    }

    @Nested
    class CollectionAsKeyTests {

        @Test
        void sameListInstance_isRecognised() {
            List<Integer> list = Arrays.asList(1, 2, 3);
            jsonObject.put(list, "listValue");
            assertTrue(jsonObject.containsKey(list));
        }

        @Test
        void equalListContent_isRecognised() {
            List<Integer> stored = Arrays.asList(1, 2, 3);
            jsonObject.put(stored, "listValue");
            // different instance but equal content
            List<Integer> query = Arrays.asList(1, 2, 3);
            assertTrue(jsonObject.containsKey(query));
        }
    }

    @Nested
    class JsonObjectAsKeyTests {

//         @Test
//         void sameJsonObjectInstance_isRecognised() {
//             JsonObject inner = new JsonObject();
//             jsonObject.put(inner, "innerValue");
//             assertTrue(jsonObject.containsKey(inner));
//         }

//         @Test
//         void differentJsonObjectInstance_isNotRecognised() {
//             JsonObject stored = new JsonObject();
//             jsonObject.put(stored, "innerValue");
//             // different instance, empty
//             JsonObject other = new JsonObject();
//             assertFalse(jsonObject.containsKey(other));
//         }
    }

//     class Key {

        private final int id;

        Key(int id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof Key) && (((Key) o).id == this.id);
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }
    }

    // constant to force collision
    @BeforeEach
    void setupBeforeEach() {
//         jsonObject = new JsonObject();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference for GC; not strictly necessary.
        jsonObject = null;
    }

    @Test
    void containsKey_returnsTrueWhenKeyIsPresent() {
        jsonObject.put("alpha", 1);
        jsonObject.put(42, "answer");
        jsonObject.put(Boolean.TRUE, "yes");
        assertTrue(jsonObject.containsKey("alpha"));
        assertTrue(jsonObject.containsKey(42));
        assertTrue(jsonObject.containsKey(Boolean.TRUE));
    }

    @Test
    void containsKey_returnsFalseWhenKeyIsAbsent() {
        jsonObject.put("present", "value");
        assertFalse(jsonObject.containsKey("missing"));
        assertFalse(jsonObject.containsKey(123));
        assertFalse(jsonObject.containsKey(null));
    }

    @Test
    void containsKey_handlesNullKeyCorrectly() {
        // Case 1: null key not present
        assertFalse(jsonObject.containsKey(null));
        // Case 2: null key present
        jsonObject.put(null, "nullValue");
        assertTrue(jsonObject.containsKey(null));
    }

    @Test
    void containsKey_respectsKeyEquality() {
        // Use a custom key that overrides equals/hashCode
        class Key {

            private final int id;

            Key(int id) {
                this.id = id;
            }

            @Override
            public boolean equals(Object o) {
                return (o instanceof Key) && (((Key) o).id == this.id);
            }

            @Override
            public int hashCode() {
                return Objects.hash(id);
            }
        }
        Key keyA = new Key(1);
        // equal to keyA but a different instance
        Key keyB = new Key(1);
        jsonObject.put(keyA, "value");
        assertTrue(jsonObject.containsKey(keyA));
        assertTrue(jsonObject.containsKey(keyB), "containsKey must use equals(), not reference equality");
    }

    @Test
    void containsKey_isConsistentAfterRemoval() {
        jsonObject.put("temp", "toBeRemoved");
        assertTrue(jsonObject.containsKey("temp"));
        jsonObject.remove("temp");
        assertFalse(jsonObject.containsKey("temp"));
    }

    @Test
    void containsKey_doesNotAffectMapState() {
        jsonObject.put("x", 10);
        jsonObject.put("y", 20);
        // Capture size before the call
        int sizeBefore = jsonObject.size();
        // Call containsKey with an existing and a non‑existing key
        jsonObject.containsKey("x");
        jsonObject.containsKey("nonexistent");
        // Verify that size and contents are unchanged
        assertEquals(sizeBefore, jsonObject.size());
        assertEquals(10, jsonObject.get("x"));
        assertEquals(20, jsonObject.get("y"));
    }
}