package com.cedarsoftware.io;

import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class JsonObjectTest {

    /* ----------------------------------------------------------------------
     * Helper constants – they are defined in JsonValue, we just reference them.
     * ---------------------------------------------------------------------- */
    private static final String KEYS = JsonValue.KEYS;
    private static final String ITEMS = JsonValue.ITEMS;
    private static final String VALUE = JsonValue.VALUE;

    /* ----------------------------------------------------------------------
     * 1.  toString()
     * ---------------------------------------------------------------------- */
    @Test
    public void testToStringProvidesAllInfo() {
        JsonObject jo = new JsonObject();
        jo.setId(123L);
        jo.setJavaType(String.class);
        jo.setTarget("targetObject");
        jo.setLine(10);
        jo.setCol(20);
        jo.put("a", 1);
        jo.put("b", 2);

        String s = jo.toString();

        assertThat(s, containsString("id:123"));
        assertThat(s, containsString("type:" + String.class.getName()));
        assertThat(s, containsString("target:" + String.class.getName()));
        assertThat(s, containsString("line:10"));
        assertThat(s, containsString("col:20"));
        assertThat(s, containsString("size:2"));
    }

    /* ----------------------------------------------------------------------
     * 2.  setFinishedTarget()
     * ---------------------------------------------------------------------- */
    @Test
    public void testSetFinishedTargetSetsTargetAndFinishedFlag() {
        JsonObject jo = new JsonObject();
        Object payload = new Object();

        Object returned = jo.setFinishedTarget(payload, true);

        assertSame(payload, returned);
        assertSame(payload, jo.getTarget());
        assertTrue(jo.isFinished());
    }

    /* ----------------------------------------------------------------------
     * 3.  isMap()
     * ---------------------------------------------------------------------- */
    @Test
    public void testIsMapDetectsTargetMap() {
        JsonObject jo = new JsonObject();
        Map<String, Integer> map = new HashMap<>();
        map.put("x", 1);
        jo.setTarget(map);
        assertTrue(jo.isMap());
    }

    @Test
    public void testIsMapDetectsKeyValueFlip() {
        JsonObject jo = new JsonObject();
        // put KEYS first then ITEMS – the internal flag should become true
        jo.put(KEYS, new Object[] {"k1"});
        jo.put(ITEMS, new Object[] {"v1"});
        assertTrue(jo.isMap());
    }

    /* ----------------------------------------------------------------------
     * 4.  isCollection()
     * ---------------------------------------------------------------------- */
    @Test
    public void testIsCollectionDetectsTargetCollection() {
        JsonObject jo = new JsonObject();
        List<String> list = new ArrayList<>();
        jo.setTarget(list);
        assertTrue(jo.isCollection());
    }

    @Test
    public void testIsCollectionDetectsItemsWithoutKeysWhenNotArray() {
        JsonObject jo = new JsonObject();
        jo.put(ITEMS, new Object[] {"one", "two"});
        jo.setJavaType(ArrayList.class); // not an array type
        assertTrue(jo.isCollection());
    }

    @Test
    public void testIsCollectionFalseWhenArrayType() {
        JsonObject jo = new JsonObject();
        jo.put(ITEMS, new Object[] {"one"});
        jo.setJavaType(String[].class);
        assertFalse(jo.isCollection());
    }

    /* ----------------------------------------------------------------------
     * 5.  isArray()
     * ---------------------------------------------------------------------- */
    @Test
    public void testIsArrayDetectsTargetArray() {
        JsonObject jo = new JsonObject();
        jo.setTarget(new int[]{1, 2, 3});
        assertTrue(jo.isArray());
    }

    @Test
    public void testIsArrayDetectsJavaTypeArrayWhenTargetNull() {
        JsonObject jo = new JsonObject();
        jo.setJavaType(Integer[].class);
        assertTrue(jo.isArray());
    }

    @Test
    public void testIsArrayDetectsItemsWithoutKeysWhenTargetNull() {
        JsonObject jo = new JsonObject();
        jo.put(ITEMS, new Object[] {"a", "b"});
        assertTrue(jo.isArray());
    }

    /* ----------------------------------------------------------------------
     * 6.  getJsonArray / setJsonArray
     * ---------------------------------------------------------------------- */
    @Test
    public void testSetAndGetJsonArrayRoundTrip() {
        JsonObject jo = new JsonObject();
        Object[] arr = new Object[] {"x", 42, true};
        jo.setJsonArray(arr);
        assertArrayEquals(arr, jo.getJsonArray());
    }

    /* ----------------------------------------------------------------------
     * 7.  getLength() – normal and exceptional paths
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetLengthOnArrayTarget() {
        JsonObject jo = new JsonObject();
        jo.setTarget(new String[]{"a", "b", "c"});
        assertEquals(3, jo.getLength());
    }

    @Test
    public void testGetLengthOnJsonArrayWhenTargetIsNull() {
        JsonObject jo = new JsonObject();
        jo.setJsonArray(new Object[] {1, 2, 3, 4});
        assertEquals(4, jo.getLength());
    }

    @Test(expected = JsonIoException.class)
    public void testGetLengthThrowsOnNonCollection() {
        JsonObject jo = new JsonObject();
        jo.put("just", "a scalar");
        jo.getLength(); // should throw
    }

    /* ----------------------------------------------------------------------
     * 8.  setValue / getValue / hasValue
     * ---------------------------------------------------------------------- */
    @Test
    public void testValueMethods() {
        JsonObject jo = new JsonObject();
        assertFalse(jo.hasValue());

        jo.setValue("myValue");
        assertTrue(jo.hasValue());
        assertEquals("myValue", jo.getValue());
    }

    /* ----------------------------------------------------------------------
     * 9.  size()
     * ---------------------------------------------------------------------- */
    @Test
    public void testSizeUsesJsonArrayWhenItemsPresent() {
        JsonObject jo = new JsonObject();
        jo.put(ITEMS, new Object[] {1, 2, 3});
        assertEquals(3, jo.size());

        jo.put(ITEMS, null);
        assertEquals(0, jo.size());
    }

    @Test
    public void testSizeFallsBackToStoreSize() {
        JsonObject jo = new JsonObject();
        jo.put("a", 1);
        jo.put("b", 2);
        assertEquals(2, jo.size());
    }

    /* ----------------------------------------------------------------------
     * 10.  hashCode() caching and invalidation
     * ---------------------------------------------------------------------- */
    @Test
    public void testHashCodeCachingForArray() {
        JsonObject jo = new JsonObject();
        jo.setJsonArray(new Object[] {"a", "b"});
        int first = jo.hashCode();
        int second = jo.hashCode();
        assertEquals(first, second); // cached

        // mutate store – hash should be recomputed
        jo.put("newKey", "newVal");
        int afterMutation = jo.hashCode();
        assertNotEquals(first, afterMutation);
    }

    @Test
    public void testHashCodeUsesStoreWhenNotArrayOrCollection() {
        JsonObject jo = new JsonObject();
        jo.put("x", 10);
        jo.put("y", 20);
        int expected = jo.jsonStore.hashCode(); // internal store (accessible because test is in same package)
        assertEquals(expected, jo.hashCode());
    }

    /* ----------------------------------------------------------------------
     * 11.  isEmpty, containsKey, containsValue, get, remove
     * ---------------------------------------------------------------------- */
    @Test
    public void testBasicMapOperations() {
        JsonObject jo = new JsonObject();
        assertTrue(jo.isEmpty());

        jo.put("k1", "v1");
        assertFalse(jo.isEmpty());
        assertTrue(jo.containsKey("k1"));
        assertTrue(jo.containsValue("v1"));
        assertEquals("v1", jo.get("k1"));

        jo.remove("k1");
        assertTrue(jo.isEmpty());
    }

    /* ----------------------------------------------------------------------
     * 12.  put flips isMap flag when both KEYS and ITEMS are present
     * ---------------------------------------------------------------------- */
    @Test
    public void testPutFlipsIsMapFlag() {
        JsonObject jo = new JsonObject();
        jo.put(ITEMS, new Object[] {"val"});
        jo.put(KEYS, new Object[] {"key"});
        assertTrue(jo.isMap());
    }

    /* ----------------------------------------------------------------------
     * 13.  putAll()
     * ---------------------------------------------------------------------- */
    @Test
    public void testPutAllCopiesAllEntries() {
        JsonObject jo = new JsonObject();
        Map<String, Integer> src = new HashMap<>();
        src.put("a", 1);
        src.put("b", 2);
        jo.putAll(src);
        assertEquals(2, jo.size());
        assertEquals(Integer.valueOf(1), jo.get("a"));
        assertEquals(Integer.valueOf(2), jo.get("b"));
    }

    /* ----------------------------------------------------------------------
     * 14.  clear()
     * ---------------------------------------------------------------------- */
    @Test
    public void testClearResetsState() {
        JsonObject jo = new JsonObject();
        jo.put("x", "y");
        jo.setJsonArray(new Object[] {1, 2});
        jo.clear();

        assertTrue(jo.isEmpty());
        assertNull(jo.getJsonArray());
        assertEquals(0, jo.size());
        assertEquals(0, jo.hashCode()); // hash recomputed after clear (empty store -> 0)
    }

    /* ----------------------------------------------------------------------
     * 15.  asTwoArrays() – conversion from map to parallel arrays
     * ---------------------------------------------------------------------- */
    @Test
    public void testAsTwoArraysCreatesParallelArrays() {
        JsonObject jo = new JsonObject();
        jo.put("first", 1);
        jo.put("second", 2);

        // Ensure no KEYS present and not a reference
        assertFalse(jo.containsKey(KEYS));
        assertFalse(jo.isReference());

        Map.Entry<Object[], Object[]> entry = jo.asTwoArrays();

        assertArrayEquals(new Object[] {"first", "second"}, entry.getKey());
        assertArrayEquals(new Object[] {1, 2}, entry.getValue());

        // The internal store must now contain KEYS and ITEMS entries
        assertTrue(jo.containsKey(KEYS));
        assertTrue(jo.containsKey(ITEMS));
        assertArrayEquals(entry.getKey(), (Object[]) jo.get(KEYS));
        assertArrayEquals(entry.getValue(), (Object[]) jo.get(ITEMS));
    }

    /* ----------------------------------------------------------------------
     * 16.  rehashMaps – useMapsLocal = true (move from arrays back to map)
     * ---------------------------------------------------------------------- */
    @Test
    public void testRehashMapsLocalTrueMovesArraysIntoMap() {
        JsonObject jo = new JsonObject();
        Object[] keys = new Object[] {"k1", "k2"};
        Object[] items = new Object[] {"v1", "v2"};
        jo.put(KEYS, keys);
        jo.put(ITEMS, items);

        // before rehash, jsonStore holds the two arrays
        assertEquals(keys, jo.get(KEYS));
        assertEquals(items, jo.get(ITEMS));

        jo.rehashMaps(true, null, null);

        // After rehash, jsonStore should be empty, map entries present
        assertTrue(jo.jsonStore.isEmpty());
        assertEquals("v1", jo.get("k1"));
        assertEquals("v2", jo.get("k2"));
    }

    /* ----------------------------------------------------------------------
     * 17.  rehashMaps – useMapsLocal = false (populate external target map)
     * ---------------------------------------------------------------------- */
    @Test
    public void testRehashMapsLocalFalsePopulatesTargetMap() {
        JsonObject jo = new JsonObject();
        Map<String, String> external = new HashMap<>();
        jo.setTarget(external); // set the peer map as target

        Object[] keys = new Object[] {"alpha", "beta"};
        Object[] items = new Object[] {"A", "B"};

        jo.rehashMaps(false, keys, items);

        // Target map should now contain the supplied entries
        assertEquals("A", external.get("alpha"));
        assertEquals("B", external.get("beta"));
        // JsonObject's internal store should remain empty
        assertTrue(jo.jsonStore.isEmpty());
    }

    /* ----------------------------------------------------------------------
     * 18.  Edge case: empty arrays for asTwoArrays and rehashMaps
     * ---------------------------------------------------------------------- */
    @Test
    public void testAsTwoArraysWithEmptyStore() {
        JsonObject jo = new JsonObject(); // empty object
        Map.Entry<Object[], Object[]> entry = jo.asTwoArrays();
        assertArrayEquals(new Object[0], entry.getKey());
        assertArrayEquals(new Object[0], entry.getValue());
    }

    @Test
    public void testRehashMapsWithEmptyArrays() {
        JsonObject jo = new JsonObject();
        jo.put(KEYS, new Object[0]);
        jo.put(ITEMS, new Object[0]);

        jo.rehashMaps(true, null, null);
        assertTrue(jo.isEmpty());
    }

    /* ----------------------------------------------------------------------
     * 19.  Edge case: put null key/value (LinkedHashMap permits null key)
     * ---------------------------------------------------------------------- */
    @Test
    public void testPutNullKeyAndValue() {
        JsonObject jo = new JsonObject();
        jo.put(null, null);
        assertTrue(jo.containsKey(null));
        assertNull(jo.get(null));
        assertTrue(jo.hasValue() == false); // hasValue only true for VALUE key with size 1
    }

    /* ----------------------------------------------------------------------
     * 20.  Verify that hashCode for char[] target returns 1 as per getLenientSize()
     * ---------------------------------------------------------------------- */
    @Test
    public void testCharArrayTargetLengthOne() {
        JsonObject jo = new JsonObject();
        jo.setTarget(new char[]{'a', 'b', 'c'});
        // getLength should return 1 because of the special case for char[]
        assertEquals(1, jo.getLength());
    }
}
