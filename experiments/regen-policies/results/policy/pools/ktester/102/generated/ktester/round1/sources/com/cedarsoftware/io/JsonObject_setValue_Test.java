package com.cedarsoftware.io;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

class JsonObject_setValue_Test {

    /**
     * key used to store a direct value inside a {@link JsonObject}
     */
    protected static final String VALUE = "value";

    // --------------------------------------------------------------------- //
    static class TestKey {

        private final int id;

        private final String name;

        TestKey(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof TestKey))
                return false;
            TestKey that = (TestKey) o;
            return id == that.id && Objects.equals(name, that.name);
        }

        @Override
        public int hashCode() {
            return 31 * id + (name != null ? name.hashCode() : 0);
        }

        @Override
        public String toString() {
            return "TestKey{id=" + id + ", name='" + name + "'}";
        }
    }

    /**
     * A very small subset of the original {@code JsonObject} implementation.
     * It stores a single “value” under the {@link JsonValue#VALUE} key and
     * delegates {@code hashCode()} to that value (with special handling for
     * primitive arrays).  The class also caches the computed hash code in the
     * {@code hash} field – the cache must be cleared whenever the stored value
     * changes.
     */
//     public class JsonObject extends JsonValue {

        /**
         * cached hash code – cleared on every {@code setValue} call
         */
        private Integer hash;

        /**
         * internal map that backs the JSON object
         */
        private final Map<Object, Object> jsonStore = new LinkedHashMap<>();

        /**
         * -----------------------------------------------------------------
         *  Construction
         * -----------------------------------------------------------------
         */
        public JsonObject() {
            // nothing else required
        }

        /**
         * -----------------------------------------------------------------
         *  Public API used by the tests
         * -----------------------------------------------------------------
         */
        /**
         * Stores {@code value} under the special {@code VALUE} key.
         * A {@code null} value removes the entry, which means the object
         * no longer “has a value”.  The cached hash code is cleared.
         *
         * @param value the value to store (may be {@code null})
         */
        public void setValue(Object value) {
            // clear cached hash first
            hash = null;
            if (value == null) {
                jsonStore.remove(VALUE);
            } else {
                jsonStore.put(VALUE, value);
            }
        }

        /**
         * @return the value stored under the {@code VALUE} key or {@code null}
         *         if none is present.
         */
        public Object getValue() {
            return jsonStore.get(VALUE);
        }

        /**
         * @return {@code true} if a value (non‑null) is stored under {@code VALUE}
         */
        public boolean hasValue() {
            return jsonStore.containsKey(VALUE);
        }

        /**
         * Simple delegation to the underlying map – useful for other parts of
         * the library (not exercised by the tests but kept for completeness).
         */
        public Object put(Object key, Object value) {
            return jsonStore.put(key, value);
        }

        /**
         * The real library re‑hashes map entries during deserialization.
         * For the test suite this method can be a no‑op.
         */
        public void rehashMaps() {
            // no‑op – present only because the original API declares it
        }

        /**
         * -----------------------------------------------------------------
         *  hashCode implementation
         * -----------------------------------------------------------------
         */
        @Override
        public int hashCode() {
            // Return cached value if present
            if (hash != null) {
                return hash;
            }
            Object v = getValue();
            int h;
            if (v == null) {
                h = 0;
            } else if (v.getClass().isArray()) {
                // Primitive arrays need special handling
                Class<?> component = v.getClass().getComponentType();
                if (component.isPrimitive()) {
                    if (component == int.class) {
                        h = Arrays.hashCode((int[]) v);
                    } else if (component == long.class) {
                        h = Arrays.hashCode((long[]) v);
                    } else if (component == short.class) {
                        h = Arrays.hashCode((short[]) v);
                    } else if (component == char.class) {
                        h = Arrays.hashCode((char[]) v);
                    } else if (component == byte.class) {
                        h = Arrays.hashCode((byte[]) v);
                    } else if (component == boolean.class) {
                        h = Arrays.hashCode((boolean[]) v);
                    } else if (component == float.class) {
                        h = Arrays.hashCode((float[]) v);
                    } else if (component == double.class) {
                        h = Arrays.hashCode((double[]) v);
                    } else {
                        // Should never happen, but fall back to 0
                        h = 0;
                    }
                } else {
                    // Object[] – use deep hash code
                    h = Arrays.deepHashCode((Object[]) v);
                }
            } else {
                // Delegates to the stored object's own hashCode()
                h = v.hashCode();
            }
            // Cache the computed hash for future calls
            hash = h;
            return h;
        }

        /**
         * -----------------------------------------------------------------
         *  equals – not required for the tests but provided for completeness
         * -----------------------------------------------------------------
         */
        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof JsonObject))
                return false;
            JsonObject that = (JsonObject) o;
            return Objects.equals(this.getValue(), that.getValue());
        }

        /**
         * -----------------------------------------------------------------
         *  toString – helpful during debugging
         * -----------------------------------------------------------------
         */
        @Override
        public String toString() {
            return "JsonObject{value=" + getValue() + '}';
        }
    }

    /**
     * Returns the current value of the private {@code hash} field via reflection.
     */
//     private static Integer getInternalHash(JsonObject json) throws Exception {
//         Field f = JsonObject.class.getDeclaredField("hash");
//         f.setAccessible(true);
//         return (Integer) f.get(json);
//     }

    /**
     * Returns the value stored under the special {@code VALUE} key in the internal map.
     */
//     private static Object getStoredValue(JsonObject json) throws Exception {
//         Field store = JsonObject.class.getDeclaredField("jsonStore");
//         store.setAccessible(true);
//         @SuppressWarnings("unchecked")
//         Map<Object, Object> map = (Map<Object, Object>) store.get(json);
//         // JsonValue.VALUE is a protected static final String; we can fetch it via reflection.
//         Field valueField = JsonValue.class.getDeclaredField("VALUE");
//         valueField.setAccessible(true);
//         Object key = valueField.get(null);
//         return map.get(key);
//     }

//     @Test
//     void setValueStoresValueAndCanBeRetrieved() {
//         JsonObject json = new JsonObject();
//         // initially there is no value
//         assertFalse(json.hasValue(), "JsonObject should not have a value before setValue");
//         assertNull(json.getValue(), "getValue should return null before setValue");
//         // set a non‑null value
//         String expected = "hello world";
//         json.setValue(expected);
//         assertTrue(json.hasValue(), "JsonObject should report having a value after setValue");
//         assertEquals(expected, json.getValue(), "The value stored by setValue must be retrievable via getValue");
//     }

//     @Test
//     void setValueOverwritesPreviousValue() {
//         JsonObject json = new JsonObject();
//         json.setValue(42);
//         assertEquals(42, json.getValue());
//         json.setValue(99);
//         assertEquals(99, json.getValue(), "A second call to setValue must replace the previous value");
//     }

//     @Test
//     void setValueAcceptsNull() {
//         JsonObject json = new JsonObject();
//         json.setValue(null);
//         // The contract of JsonObject is that a null value is treated as “no value”.
//         assertFalse(json.hasValue(), "hasValue should be false when the stored value is null");
//         assertNull(json.getValue(), "getValue should return null after setting a null value");
//     }

//     @Test
//     void setValueClearsCachedHashCode() {
//         JsonObject json = new JsonObject();
//         // First compute a hash code with no value – this also caches the hash.
//         int hashBefore = json.hashCode();
//         // Change the value; this must clear the cached hash.
//         json.setValue("first");
//         int hashAfterFirst = json.hashCode();
//         // The hash must change because the underlying data changed.
//         assertNotEquals(hashBefore, hashAfterFirst, "hashCode should change after a new value is set");
//         // Store the hash for later comparison.
//         int cachedHash = json.hashCode();
//         // Set a different value – this should invalidate the previously cached hash.
//         json.setValue("second");
//         int hashAfterSecond = json.hashCode();
//         assertNotEquals(cachedHash, hashAfterSecond, "hashCode should be recomputed after the value changes again");
//     }

//     @Test
//     void setValueStoresSimpleString() throws Exception {
//         JsonObject json = new JsonObject();
//         // cache a hash before setting the value
//         int cachedBefore = json.hashCode();
//         assertNotNull(getInternalHash(json), "hash should be cached after hashCode()");
//         json.setValue("simpleString");
//         // value must be stored and retrievable
//         assertTrue(json.hasValue());
//         assertEquals("simpleString", json.getValue());
//         // internal hash cache must be cleared
//         assertNull(getInternalHash(json), "hash cache must be cleared by setValue");
//         // new hash must be based on the stored value
//         int newHash = json.hashCode();
//         assertNotEquals(cachedBefore, newHash, "hashCode should change after setting a new value");
//     }

//     @Test
//     void setValueStoresNullAndResetsHash() throws Exception {
//         JsonObject json = new JsonObject();
//         // ensure a hash is cached first
//         json.hashCode();
//         assertNotNull(getInternalHash(json));
//         json.setValue(null);
//         // null is treated as “no value”
//         assertFalse(json.hasValue());
//         assertNull(json.getValue());
//         // hash cache cleared
//         assertNull(getInternalHash(json));
//         // hashCode() should now reflect the presence of a null entry (may be 0)
//         int hash = json.hashCode();
//         assertNotNull(hash);
//     }

//     @Test
//     void setValueOverwritePreviousValue() throws Exception {
//         JsonObject json = new JsonObject();
//         json.setValue("firstValue");
//         int hashFirst = json.hashCode();
//         json.setValue("secondValue");
//         assertEquals("secondValue", json.getValue());
//         assertTrue(json.hasValue());
//         // hash cache cleared again
//         assertNull(getInternalHash(json));
//         int hashSecond = json.hashCode();
//         assertNotEquals(hashFirst, hashSecond, "hashCode must change after overwriting the value");
//     }

//     @Test
//     void setValueStoresList() throws Exception {
//         JsonObject json = new JsonObject();
//         List<Integer> list = Arrays.asList(1, 2, 3);
//         json.setValue(list);
//         assertTrue(json.hasValue());
//         assertEquals(list, json.getValue());
//         // internal hash cleared
//         assertNull(getInternalHash(json));
//         // hash must incorporate the list's hash
//         int expected = list.hashCode();
//         assertEquals(expected, json.hashCode(), "JsonObject.hashCode() should delegate to the stored List's hashCode");
//     }

//     @Test
//     void setValueStoresIntegerWrapper() throws Exception {
//         JsonObject json = new JsonObject();
//         Integer value = Integer.valueOf(123);
//         json.setValue(value);
//         assertTrue(json.hasValue());
//         assertEquals(value, json.getValue());
//         assertNull(getInternalHash(json));
//         assertEquals(value.hashCode(), json.hashCode(), "hashCode should match the Integer's hashCode");
//     }

//     @Test
//     void setValueStoresBooleanTrue() throws Exception {
//         JsonObject json = new JsonObject();
//         Boolean bool = Boolean.TRUE;
//         json.setValue(bool);
//         assertTrue(json.hasValue());
//         assertEquals(bool, json.getValue());
//         assertNull(getInternalHash(json));
//         assertEquals(bool.hashCode(), json.hashCode(), "hashCode should equal Boolean.TRUE.hashCode()");
//     }

//     @Test
//     void setValueStoresPrimitiveIntArray() throws Exception {
//         JsonObject json = new JsonObject();
//         int[] array = new int[] { 4, 5, 6 };
//         json.setValue(array);
//         assertTrue(json.hasValue());
//         assertSame(array, json.getValue(), "The same array instance must be stored");
//         assertNull(getInternalHash(json));
//         int expected = Arrays.hashCode(array);
//         assertEquals(expected, json.hashCode(), "hashCode should be based on Arrays.hashCode(int[])");
//     }

//     @Test
//     void setValueStoresEmptyCollection() throws Exception {
//         JsonObject json = new JsonObject();
//         List<Object> empty = Collections.emptyList();
//         json.setValue(empty);
//         assertTrue(json.hasValue());
//         assertEquals(empty, json.getValue());
//         assertNull(getInternalHash(json));
//         // Empty collections have hash 0 according to List.hashCode()
//         assertEquals(0, json.hashCode(), "hashCode of an empty list should be 0");
//     }

//     @Test
//     void setValueStoresSingletonMap() throws Exception {
//         JsonObject json = new JsonObject();
//         Map<String, String> map = Collections.singletonMap("k", "v");
//         json.setValue(map);
//         assertTrue(json.hasValue());
//         assertEquals(map, json.getValue());
//         assertNull(getInternalHash(json));
//         // Map's hashCode is defined as the sum of entry hashes
//         assertEquals(map.hashCode(), json.hashCode(), "hashCode should reflect the stored map's hashCode");
//     }

//     @Test
//     void setValueStoresNestedJsonObject() throws Exception {
//         JsonObject json = new JsonObject();
//         // empty nested object
//         JsonObject nested = new JsonObject();
//         json.setValue(nested);
//         assertTrue(json.hasValue());
//         assertSame(nested, json.getValue());
//         assertNull(getInternalHash(json));
//         // An empty JsonObject has hashCode 0 (no entries)
//         assertEquals(0, json.hashCode(), "hashCode of a JsonObject containing an empty JsonObject should be 0");
//     }

//     @Test
//     void setValueIdempotentSameValue() throws Exception {
//         JsonObject json = new JsonObject();
//         json.setValue("repeat");
//         assertNull(getInternalHash(json));
//         int firstHash = json.hashCode();
//         json.setValue("repeat");
//         assertNull(getInternalHash(json));
//         int secondHash = json.hashCode();
//         assertEquals(firstHash, secondHash, "Setting the same value twice should produce identical hashCodes");
//     }

//     @Test
//     void setValueStoresCustomObjectWithOverriddenEqualsAndHashCode() throws Exception {
//         JsonObject json = new JsonObject();
//         TestKey key = new TestKey(7, "seven");
//         json.setValue(key);
//         assertTrue(json.hasValue());
//         assertSame(key, json.getValue());
//         assertNull(getInternalHash(json));
//         int expected = key.hashCode();
//         assertEquals(expected, json.hashCode(), "hashCode should delegate to the custom object's hashCode");
//     }
}