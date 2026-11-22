package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class JsonObjectTest {

    /* ----------------------------------------------------------------------
     * Helper constants from JsonValue (they are static final strings)
     * ---------------------------------------------------------------------- */
    private static final String KEYS = JsonValue.KEYS;
    private static final String ITEMS = JsonValue.ITEMS;
    private static final String VALUE = JsonValue.VALUE;

    /* ----------------------------------------------------------------------
     * 1. toString()
     * ---------------------------------------------------------------------- */
    @Test
    public void testToStringContainsAllFields() {
        JsonObject jo = new JsonObject();
        jo.setId(123L);
        jo.setJavaType(String.class);
        jo.setTarget("target");
        String s = jo.toString();

        assertThat(s, containsString("id:123"));
        assertThat(s, containsString("type:" + String.class.getName()));
        assertThat(s, containsString("target:" + String.class.getName()));
        assertThat(s, containsString("size:" + jo.size()));
    }

    /* ----------------------------------------------------------------------
     * 2. setFinishedTarget()
     * ---------------------------------------------------------------------- */
    @Test
    public void testSetFinishedTarget() {
        JsonObject jo = new JsonObject();
        Object payload = new Object();
        Object returned = jo.setFinishedTarget(payload, true);
        assertSame(payload, returned);
        assertTrue(jo.isFinished());
    }

    /* ----------------------------------------------------------------------
     * 3. isMap()
     * ---------------------------------------------------------------------- */
    @Test
    public void testIsMapWhenTargetIsMap() {
        JsonObject jo = new JsonObject();
        Map<String, Integer> map = new HashMap<>();
        jo.setTarget(map);
        assertTrue(jo.isMap());
    }

    @Test
    public void testIsMapWhenItemsAndKeysPresent() {
        JsonObject jo = new JsonObject();
        jo.put(ITEMS, new Object[]{"val"});
        jo.put(KEYS, new Object[]{"key"});
        // the put method should set the internal flag
        assertTrue(jo.isMap());
    }

    /* ----------------------------------------------------------------------
     * 4. isCollection()
     * ---------------------------------------------------------------------- */
    @Test
    public void testIsCollectionWhenTargetIsCollection() {
        JsonObject jo = new JsonObject();
        List<String> list = new ArrayList<>();
        jo.setTarget(list);
        assertTrue(jo.isCollection());
    }

    @Test
    public void testIsCollectionWhenItemsNoKeysAndJavaTypeNotArray() {
        JsonObject jo = new JsonObject();
        jo.put(ITEMS, new Object[]{"a", "b"});
        // No KEYS entry, javaType is not an array
        jo.setJavaType(String.class);
        assertTrue(jo.isCollection());
    }

    @Test
    public void testIsCollectionFalseWhenArrayJavaType() {
        JsonObject jo = new JsonObject();
        jo.put(ITEMS, new Object[]{"a"});
        jo.setJavaType(int[].class); // array type -> should be false
        assertFalse(jo.isCollection());
    }

    /* ----------------------------------------------------------------------
     * 5. isArray()
     * ---------------------------------------------------------------------- */
    @Test
    public void testIsArrayWhenTargetIsArray() {
        JsonObject jo = new JsonObject();
        String[] arr = new String[]{"x", "y"};
        jo.setTarget(arr);
        assertTrue(jo.isArray());
    }

    @Test
    public void testIsArrayWhenJavaTypeIsArrayAndTargetNull() {
        JsonObject jo = new JsonObject();
        jo.setJavaType(int[].class);
        jo.setTarget(null);
        assertTrue(jo.isArray());
    }

    @Test
    public void testIsArrayWhenItemsWithoutKeys() {
        JsonObject jo = new JsonObject();
        jo.put(ITEMS, new Object[]{"x"});
        // no KEYS, javaType not set -> should be true (array representation)
        assertTrue(jo.isArray());
    }

    @Test
    public void testIsArrayFalseWhenItemsAndKeysPresent() {
        JsonObject jo = new JsonObject();
        jo.put(ITEMS, new Object[]{"v"});
        jo.put(KEYS, new Object[]{"k"});
        assertFalse(jo.isArray());
    }

    /* ----------------------------------------------------------------------
     * 6. getJsonArray / setJsonArray
     * ---------------------------------------------------------------------- */
    @Test
    public void testSetAndGetJsonArray() {
        JsonObject jo = new JsonObject();
        Object[] arr = new Object[]{"one", "two"};
        jo.setJsonArray(arr);
        assertArrayEquals(arr, jo.getJsonArray());
    }

    /* ----------------------------------------------------------------------
     * 7. getLength()
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetLengthFromArrayTarget() {
        JsonObject jo = new JsonObject();
        jo.setTarget(new int[]{1, 2, 3});
        assertEquals(3, jo.getLength());
    }

    @Test
    public void testGetLengthFromJsonArray() {
        JsonObject jo = new JsonObject();
        jo.put(ITEMS, new Object[]{"a", "b", "c"});
        assertEquals(3, jo.getLength());
    }

    @Test(expected = JsonIoException.class)
    public void testGetLengthThrowsOnNonCollection() {
        JsonObject jo = new JsonObject();
        jo.setTarget("not a collection");
        jo.getLength(); // should throw
    }

    @Test
    public void testGetLengthReturnsZeroWhenArrayIsNull() {
        JsonObject jo = new JsonObject();
        jo.put(ITEMS, null);
        // isArray() true because items present, but array is null -> size 0
        assertEquals(0, jo.getLength());
    }

    /* ----------------------------------------------------------------------
     * 8. setValue / getValue / hasValue
     * ---------------------------------------------------------------------- */
    @Test
    public void testValueMethods() {
        JsonObject jo = new JsonObject();
        String payload = "payload";
        jo.setValue(payload);
        assertEquals(payload, jo.getValue());
        assertTrue(jo.hasValue());
    }

    @Test
    public void testHasValueFalseWhenOtherEntriesExist() {
        JsonObject jo = new JsonObject();
        jo.setValue("v");
        jo.put("other", 1);
        assertFalse(jo.hasValue()); // size > 1
    }

    /* ----------------------------------------------------------------------
     * 9. size()
     * ---------------------------------------------------------------------- */
    @Test
    public void testSizeWithItemsArray() {
        JsonObject jo = new JsonObject();
        Object[] arr = new Object[]{"a", "b"};
        jo.put(ITEMS, arr);
        assertEquals(2, jo.size());
    }

    @Test
    public void testSizeWhenItemsNull() {
        JsonObject jo = new JsonObject();
        jo.put(ITEMS, null);
        assertEquals(0, jo.size());
    }

    @Test
    public void testSizeDefaultMapSize() {
        JsonObject jo = new JsonObject();
        jo.put("k1", "v1");
        jo.put("k2", "v2");
        assertEquals(2, jo.size());
    }

    /* ----------------------------------------------------------------------
     * 10. hashCode()
     * ---------------------------------------------------------------------- */
    @Test
    public void testHashCodeForArrayBasedJsonObject() {
        JsonObject jo = new JsonObject();
        jo.put(ITEMS, new Object[]{"x", "y"});
        int h1 = jo.hashCode();
        int h2 = jo.hashCode(); // cached value
        assertEquals(h1, h2);
    }

    @Test
    public void testHashCodeForMapBasedJsonObject() {
        JsonObject jo = new JsonObject();
        jo.put("a", 1);
        jo.put("b", 2);
        int expected = new LinkedHashMap<Object, Object>() {{
            put("a", 1);
            put("b", 2);
        }}.hashCode();
        assertEquals(expected, jo.hashCode());
    }

    @Test
    public void testHashCodeCacheInvalidatedOnModification() {
        JsonObject jo = new JsonObject();
        jo.put("a", 1);
        int first = jo.hashCode();
        jo.put("b", 2); // should clear cache
        int second = jo.hashCode();
        assertNotEquals(first, second);
    }

    /* ----------------------------------------------------------------------
     * 11. isEmpty()
     * ---------------------------------------------------------------------- */
    @Test
    public void testIsEmpty() {
        JsonObject jo = new JsonObject();
        assertTrue(jo.isEmpty());
        jo.put("k", "v");
        assertFalse(jo.isEmpty());
    }

    /* ----------------------------------------------------------------------
     * 12. containsKey / containsValue / get / remove
     * ---------------------------------------------------------------------- */
    @Test
    public void testContainsKeyAndValue() {
        JsonObject jo = new JsonObject();
        jo.put("k", "v");
        assertTrue(jo.containsKey("k"));
        assertTrue(jo.containsValue("v"));
        assertFalse(jo.containsKey("no"));
        assertFalse(jo.containsValue("no"));
    }

    @Test
    public void testRemoveClearsHashCache() {
        JsonObject jo = new JsonObject();
        jo.put("k", "v");
        int h1 = jo.hashCode();
        jo.remove("k");
        int h2 = jo.hashCode(); // recomputed
        assertNotEquals(h1, h2);
    }

    @Test
    public void testGetReturnsStoredValue() {
        JsonObject jo = new JsonObject();
        jo.put("x", 42);
        assertEquals(42, jo.get("x"));
    }

    /* ----------------------------------------------------------------------
     * 13. put() flag for map detection
     * ---------------------------------------------------------------------- */
    @Test
    public void testPutSetsIsMapFlagWhenBothKeysAndItemsPresent() {
        JsonObject jo = new JsonObject();
        jo.put(ITEMS, new Object[]{"v"});
        jo.put(KEYS, new Object[]{"k"});
        assertTrue(jo.isMap());
    }

    /* ----------------------------------------------------------------------
     * 14. putAll()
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
     * 15. clear()
     * ---------------------------------------------------------------------- */
    @Test
    public void testClearResetsState() {
        JsonObject jo = new JsonObject();
        jo.put("k", "v");
        jo.setJsonArray(new Object[]{"x"});
        jo.clear();
        assertTrue(jo.isEmpty());
        assertEquals(0, jo.size());
        assertNull(jo.getJsonArray());
    }

    /* ----------------------------------------------------------------------
     * 16. keySet / values / entrySet
     * ---------------------------------------------------------------------- */
    @Test
    public void testKeySetValuesEntrySet() {
        JsonObject jo = new JsonObject();
        jo.put("a", 10);
        jo.put("b", 20);
        Set<Object> keys = jo.keySet();
        Collection<Object> values = jo.values();
        Set<Map.Entry<Object, Object>> entries = jo.entrySet();

        assertThat(keys, containsInAnyOrder("a", "b"));
        assertThat(values, containsInAnyOrder(10, 20));
        assertEquals(2, entries.size());
        for (Map.Entry<Object, Object> e : entries) {
            if (e.getKey().equals("a")) {
                assertEquals(10, e.getValue());
            } else if (e.getKey().equals("b")) {
                assertEquals(20, e.getValue());
            } else {
                fail("Unexpected key: " + e.getKey());
            }
        }
    }

    /* ----------------------------------------------------------------------
     * 17. asTwoArrays()
     * ---------------------------------------------------------------------- */
    @Test
    public void testAsTwoArraysCreatesParallelArrays() {
        JsonObject jo = new JsonObject();
        jo.put("k1", "v1");
        jo.put("k2", "v2");

        Map.Entry<Object[], Object[]> entry = jo.asTwoArrays();

        Object[] keys = entry.getKey();
        Object[] values = entry.getValue();

        assertArrayEquals(new Object[]{"k1", "k2"}, keys);
        assertArrayEquals(new Object[]{"v1", "v2"}, values);

        // internal storage should now contain KEYS and ITEMS
        assertTrue(jo.containsKey(KEYS));
        assertTrue(jo.containsKey(ITEMS));
    }

    /* ----------------------------------------------------------------------
     * 18. rehashMaps()
     * ---------------------------------------------------------------------- */
    @Test
    public void testRehashMapsFromArraysToLocalMap() {
        JsonObject jo = new JsonObject();
        // Prepare object in two‑array form
        jo.put(KEYS, new Object[]{"alpha", "beta"});
        jo.put(ITEMS, new Object[]{100, 200});

        // Re‑hash back to map representation (useMapsLocal = true)
        jo.rehashMaps(true, null, null);

        // After rehash, the internal jsonStore should contain the original entries
        assertEquals(2, jo.size());
        assertEquals(100, jo.get("alpha"));
        assertEquals(200, jo.get("beta"));
        // The temporary KEYS/ITEMS entries must be gone
        assertFalse(jo.containsKey(KEYS));
        assertFalse(jo.containsKey(ITEMS));
    }

    @Test
    public void testRehashMapsIntoTargetMap() {
        JsonObject jo = new JsonObject();
        // target will be an external Map that we populate
        Map<String, Integer> external = new HashMap<>();
        jo.setTarget(external);

        Object[] keys = new Object[]{"x", "y"};
        Object[] items = new Object[]{1, 2};

        // Populate the target map (useMapsLocal = false)
        jo.rehashMaps(false, keys, items);

        assertEquals(Integer.valueOf(1), external.get("x"));
        assertEquals(Integer.valueOf(2), external.get("y"));
        // JsonObject itself should still be empty
        assertTrue(jo.isEmpty());
    }
}
