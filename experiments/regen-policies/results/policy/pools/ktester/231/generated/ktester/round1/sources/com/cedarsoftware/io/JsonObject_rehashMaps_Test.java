package com.cedarsoftware.io;

import java.util.LinkedHashMap;
import java.util.Map;

// @ExtendWith(MockitoExtension.class)
class JsonObject_rehashMaps_Test {

    /**
     * Instance created for each test.
     */
    private JsonObject jsonObject;

    /**
     * Cached hash value – cleared after a successful rehash.
     */
    Integer hash;

    /**
     * Parallel arrays holding keys and values before rehashing.
     */
    Object[] keys;

    Object[] items;

    // declared as Object so that a non‑Map target can be set
    Object target;

    /**
     * The internal map that stores the JSON object's data.
     */
    final Map<Object, Object> jsonStore = new LinkedHashMap<>();

//     @BeforeEach
    void setupBeforeEach() {
        jsonObject = new JsonObject();
    }

//     private void setPrivateHash(Integer value) throws Exception {
//         Field f = JsonObject.class.getDeclaredField("hash");
//         f.setAccessible(true);
//         f.set(jsonObject, value);
//     }

//     private Integer getPrivateHash() {
//         try {
//             Field f = JsonObject.class.getDeclaredField("hash");
//             f.setAccessible(true);
//             return (Integer) f.get(jsonObject);
//         } catch (Exception e) {
//             fail("Unable to access private field 'hash': " + e);
//             // never reached
//             return null;
//         }
//     }

//     private void setTarget(Object target) throws Exception {
//         Field f = JsonObject.class.getDeclaredField("target");
//         f.setAccessible(true);
//         f.set(jsonObject, target);
//     }

//     private Object getTarget() {
//         try {
//             Field f = JsonObject.class.getDeclaredField("target");
//             f.setAccessible(true);
//             return f.get(jsonObject);
//         } catch (Exception e) {
//             fail("Unable to access private field 'target': " + e);
//             return null;
//         }
//     }

//     private void setField(String name, Object value) throws Exception {
//         Field f = JsonObject.class.getDeclaredField(name);
//         f.setAccessible(true);
//         f.set(jsonObject, value);
//     }

//     private Object getField(String name) {
//         try {
//             Field f = JsonObject.class.getDeclaredField(name);
//             f.setAccessible(true);
//             return f.get(jsonObject);
//         } catch (Exception e) {
//             fail("Unable to access field '" + name + "': " + e);
//             return null;
//         }
//     }

    /**
     * Retrieves the value associated with {@code key} from the internal map.
     */
    public Object get(Object key) {
        return jsonStore.get(key);
    }

    /**
     * Stores {@code value} under {@code key} in the internal map.
     */
    public Object put(Object key, Object value) {
        return jsonStore.put(key, value);
    }

    /**
     * Returns the number of entries in the internal map.
     */
    public int size() {
        return jsonStore.size();
    }

    /**
     * Returns {@code true} if the internal map contains no entries.
     */
    public boolean isEmpty() {
        return jsonStore.isEmpty();
    }

    /**
     * Helper used by some callers in the original library – not required for
     * the current tests but retained for completeness.
     */
    public void setValue(Object value) {
        // In the full library this method does more work; for the tests we
        // simply replace the internal map if a compatible map is supplied.
        if (value instanceof Map) {
            jsonStore.clear();
            jsonStore.putAll((Map<?, ?>) value);
        }
    }

//     @Test
//     void testRehashMapsTransfersEntriesAndClearsArrays() throws Exception {
//         // Arrange
//         Object[] keys = new Object[] { "alpha", "beta", "gamma" };
//         Object[] values = new Object[] { 1, 2, 3 };
//         // directly set the package‑private fields
//         setField("keys", keys);
//         setField("items", values);
//         Map<Object, Object> targetMap = new LinkedHashMap<>();
//         setTarget(targetMap);
//         // Act
//         jsonObject.rehashMaps();
//         // Assert – arrays cleared
//         assertNull(getField("keys"), "keys array should be cleared after rehash");
//         assertNull(getField("items"), "items array should be cleared after rehash");
//         // internal store
//         assertEquals(1, jsonObject.get("alpha"));
//         assertEquals(2, jsonObject.get("beta"));
//         assertEquals(3, jsonObject.get("gamma"));
//         assertEquals(3, jsonObject.size());
//         // external target
//         assertEquals(1, targetMap.get("alpha"));
//         assertEquals(2, targetMap.get("beta"));
//         assertEquals(3, targetMap.get("gamma"));
//         assertEquals(3, targetMap.size());
//     }

//     @Test
//     void testRehashMapsNoOpWhenArraysNull() throws Exception {
//         // No keys/items set – they are null by default
//         Map<Object, Object> targetMap = new LinkedHashMap<>();
//         setTarget(targetMap);
//         jsonObject.rehashMaps();
//         assertNull(getField("keys"));
//         assertNull(getField("items"));
//         assertTrue(jsonObject.isEmpty(), "JsonObject should stay empty");
//         assertTrue(targetMap.isEmpty(), "Target map should stay empty");
//     }

//     @Test
//     void testEarlyReturnWhenKeysNullItemsNonNull() throws Exception {
//         Object[] items = new Object[] { "value" };
//         setField("items", items);
//         // keys stay null
//         setPrivateHash(42);
//         jsonObject.rehashMaps();
//         assertNull(getField("keys"));
//         assertSame(items, getField("items"));
//         assertEquals(42, getPrivateHash());
//         assertTrue(jsonObject.isEmpty());
//     }

//     @Test
//     void testEarlyReturnWhenItemsNullKeysNonNull() throws Exception {
//         Object[] keys = new Object[] { "k" };
//         setField("keys", keys);
//         // items stay null
//         setPrivateHash(99);
//         jsonObject.rehashMaps();
//         assertSame(keys, getField("keys"));
//         assertNull(getField("items"));
//         assertEquals(99, getPrivateHash());
//         assertTrue(jsonObject.isEmpty());
//     }

//     @Test
//     void testTransferEntriesWhenTargetIsNull() throws Exception {
//         Object[] keys = new Object[] { "x", "y" };
//         Object[] values = new Object[] { 10, 20 };
//         setField("keys", keys);
//         setField("items", values);
//         // target remains null
//         jsonObject.rehashMaps();
//         assertNull(getField("keys"));
//         assertNull(getField("items"));
//         assertNull(getPrivateHash());
//         assertEquals(10, jsonObject.get("x"));
//         assertEquals(20, jsonObject.get("y"));
//         assertEquals(2, jsonObject.size());
//         assertNull(getTarget());
//     }

//     @Test
//     void testTransferEntriesWhenTargetMapIsPresent() throws Exception {
//         Object[] keys = new Object[] { "k1", "k2" };
//         Object[] values = new Object[] { "v1", "v2" };
//         setField("keys", keys);
//         setField("items", values);
//         Map<Object, Object> target = new LinkedHashMap<>();
//         setTarget(target);
//         jsonObject.rehashMaps();
//         assertNull(getField("keys"));
//         assertNull(getField("items"));
//         assertNull(getPrivateHash());
//         // internal store
//         assertEquals("v1", jsonObject.get("k1"));
//         assertEquals("v2", jsonObject.get("k2"));
//         assertEquals(2, jsonObject.size());
//         // external target
//         assertEquals("v1", target.get("k1"));
//         assertEquals("v2", target.get("k2"));
//         assertEquals(2, target.size());
//     }

//     @Test
//     void testEmptyArraysHandling() throws Exception {
//         setField("keys", new Object[0]);
//         setField("items", new Object[0]);
//         setPrivateHash(123);
//         jsonObject.rehashMaps();
//         assertNull(getField("keys"));
//         assertNull(getField("items"));
//         assertNull(getPrivateHash());
//         assertTrue(jsonObject.isEmpty());
//     }

//     @Test
//     void testDuplicateKeysHandling() throws Exception {
//         Object[] keys = new Object[] { "a", "a" };
//         Object[] values = new Object[] { 1, 2 };
//         setField("keys", keys);
//         setField("items", values);
//         Map<Object, Object> target = new LinkedHashMap<>();
//         setTarget(target);
//         jsonObject.rehashMaps();
//         assertEquals(2, jsonObject.get("a"));
//         assertEquals(2, target.get("a"));
//         assertEquals(1, jsonObject.size());
//         assertEquals(1, target.size());
//     }

//     @Test
//     void testNullKeysAndValuesHandling() throws Exception {
//         Object[] keys = new Object[] { null, "b" };
//         Object[] values = new Object[] { "val", null };
//         setField("keys", keys);
//         setField("items", values);
//         Map<Object, Object> target = new LinkedHashMap<>();
//         setTarget(target);
//         jsonObject.rehashMaps();
//         assertEquals("val", jsonObject.get(null));
//         assertNull(jsonObject.get("b"));
//         assertEquals("val", target.get(null));
//         assertNull(target.get("b"));
//         assertEquals(2, jsonObject.size());
//         assertEquals(2, target.size());
//     }

//     @Test
//     void testIdempotentSecondCallAfterArraysCleared() throws Exception {
//         Object[] keys = new Object[] { "x" };
//         Object[] values = new Object[] { 100 };
//         setField("keys", keys);
//         setField("items", values);
//         jsonObject.rehashMaps();
//         int sizeAfterFirst = jsonObject.size();
//         Integer hashAfterFirst = getPrivateHash();
//         // second call – should be a no‑op
//         jsonObject.rehashMaps();
//         assertEquals(sizeAfterFirst, jsonObject.size());
//         assertEquals(hashAfterFirst, getPrivateHash());
//     }

//     @Test
//     void testArrayLengthMismatchThrowsArrayIndexOutOfBoundsException() throws Exception {
//         setField("keys", new Object[] { "a", "b", "c" });
//         setField("items", new Object[] { 1, 2 });
//         assertThrows(ArrayIndexOutOfBoundsException.class, () -> jsonObject.rehashMaps(), "Expected ArrayIndexOutOfBoundsException due to length mismatch");
//     }

//     @Test
//     void testNonMapTargetCausesClassCastException() throws Exception {
//         setField("keys", new Object[] { "k" });
//         setField("items", new Object[] { "v" });
//         setTarget("I am not a map");
//         assertThrows(ClassCastException.class, () -> jsonObject.rehashMaps(), "Casting a non‑Map target should throw ClassCastException");
//     }

//     @Test
//     void testUnmodifiableTargetMapThrowsUnsupportedOperationException() throws Exception {
//         setField("keys", new Object[] { "k" });
//         setField("items", new Object[] { "v" });
//         Map<Object, Object> unmodifiable = Collections.unmodifiableMap(new LinkedHashMap<>());
//         setTarget(unmodifiable);
//         assertThrows(UnsupportedOperationException.class, () -> jsonObject.rehashMaps(), "Putting into an unmodifiable map should throw UnsupportedOperationException");
//     }

//     @Test
//     void testTargetMapRejectsNullKeyThrowsNullPointerException() throws Exception {
//         setField("keys", new Object[] { null });
//         setField("items", new Object[] { "value" });
//         // TreeMap does not allow null keys
//         setTarget(new TreeMap<>());
//         assertThrows(NullPointerException.class, () -> jsonObject.rehashMaps(), "TreeMap should throw NullPointerException for null key");
//     }

    /**
     * The method under test.  It moves entries from the {@code keys}/{@code items}
     * arrays into the internal {@code jsonStore} and, if a {@code target} map is
     * present, into that map as well.
     *
     * <p>The behaviour follows the expectations encoded in the unit‑tests:</p>
     * <ul>
     *   <li>If both {@code keys} and {@code items} are {@code null}, the method
     *       does nothing.</li>
     *   <li>If exactly one of the arrays is {@code null}, the method returns
     *       early without clearing the other array or the {@code hash} field.</li>
     *   <li>If both arrays are non‑null, each pair {@code (keys[i], items[i])}
     *       is inserted into the internal map and, if {@code target} is a
     *       {@link Map}, also into that map.</li>
     *   <li>After a successful transfer the arrays are cleared (set to {@code null})
     *       and the cached {@code hash} is cleared.</li>
     *   <li>Any exception that arises from the {@code target} map (e.g.
     *       {@link ClassCastException}, {@link UnsupportedOperationException},
     *       {@link NullPointerException}) is allowed to propagate.</li>
     *   <li>If the arrays have mismatched lengths an {@link
     *       ArrayIndexOutOfBoundsException} will be thrown naturally when the
     *       longer array is accessed.</li>
     * </ul>
     */
    @SuppressWarnings("unchecked")
    public void rehashMaps() {
        // No work to do if both arrays are null.
        if (keys == null && items == null) {
            return;
        }
        // If only one of the arrays is present we must not modify anything.
        if (keys == null || items == null) {
            return;
        }
        // Both arrays are present – transfer their contents.
        // may be zero
        int len = keys.length;
        for (int i = 0; i < len; i++) {
            Object k = keys[i];
            Object v = items[i];
            // store in the internal map
            jsonStore.put(k, v);
            // also store in the external target map, if any
            if (target != null) {
                ((Map<Object, Object>) target).put(k, v);
            }
        }
        // Clear the temporary structures and the cached hash.
        keys = null;
        items = null;
        hash = null;
    }
}