package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonValue;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;

import java.lang.reflect.Type;
import java.util.*;

import static org.junit.Assert.*;

public class JsonObjectTest {

    /* --------------------------------------------------------------
     * Helper methods
     * -------------------------------------------------------------- */
    private JsonObject createEmptyObject() {
        return new JsonObject();
    }

    private JsonObject withStoreEntries(Object... keyValues) {
        JsonObject jo = new JsonObject();
        for (int i = 0; i < keyValues.length; i += 2) {
            jo.put(keyValues[i], keyValues[i + 1]);
        }
        return jo;
    }

    /* --------------------------------------------------------------
     * toString()
     * -------------------------------------------------------------- */
    @Test
    public void testToStringContainsAllFields() {
        JsonObject jo = new JsonObject();
        jo.setId(123);
        jo.setType(String.class);
        jo.setTarget("target");
        jo.setReferenceId(456L);
        // line/col default to 0 (from JsonValue) – we just verify they appear
        String s = jo.toString();
        assertTrue(s.contains("id:123"));
        assertTrue(s.contains("type:java.lang.String"));
        assertTrue(s.contains("target:java.lang.String"));
        assertTrue(s.contains("line:0"));
        assertTrue(s.contains("col:0"));
        assertTrue(s.contains("size:0"));
    }

    /* --------------------------------------------------------------
     * isMap()
     * -------------------------------------------------------------- */
    @Test
    public void testIsMapWithTargetMap() {
        JsonObject jo = new JsonObject();
        Map<String, Integer> map = new HashMap<>();
        jo.setTarget(map);
        assertTrue(jo.isMap());
    }

    @Test
    public void testIsMapWithTypeAssignable() {
        JsonObject jo = new JsonObject();
        jo.setType(Map.class);
        assertTrue(jo.isMap());
    }

    @Test
    public void testIsMapNegative() {
        JsonObject jo = new JsonObject();
        jo.setType(String.class);
        assertFalse(jo.isMap());
    }

    /* --------------------------------------------------------------
     * isCollection()
     * -------------------------------------------------------------- */
    @Test
    public void testIsCollectionWithTargetCollection() {
        JsonObject jo = new JsonObject();
        List<String> list = new ArrayList<>();
        jo.setTarget(list);
        assertTrue(jo.isCollection());
    }

    @Test
    public void testIsCollectionWithItemsAndNonArrayType() {
        JsonObject jo = new JsonObject();
        jo.setItems(new Object[]{"a", "b"});
        jo.setType(ArrayList.class); // non‑array type
        assertTrue(jo.isCollection());
    }

    @Test
    public void testIsCollectionNegativeWhenMap() {
        JsonObject jo = new JsonObject();
        jo.setType(Map.class);
        jo.setItems(new Object[]{"x"});
        assertFalse(jo.isCollection());
    }

    /* --------------------------------------------------------------
     * isArray()
     * -------------------------------------------------------------- */
    @Test
    public void testIsArrayWithTargetArray() {
        JsonObject jo = new JsonObject();
        jo.setTarget(new int[]{1, 2, 3});
        assertTrue(jo.isArray());
    }

    @Test
    public void testIsArrayWithItemsAndNoKeys() {
        JsonObject jo = new JsonObject();
        jo.setItems(new Object[]{"one", "two"});
        assertTrue(jo.isArray());
    }

    @Test
    public void testIsArrayWithTypeArrayWhenTargetNull() {
        JsonObject jo = new JsonObject();
        jo.setType(String[].class);
        assertTrue(jo.isArray());
    }

    /* --------------------------------------------------------------
     * get/set Items
     * -------------------------------------------------------------- */
    @Test
    public void testSetItemsAndGetItems() {
        JsonObject jo = new JsonObject();
        Object[] arr = new Object[]{"a", "b"};
        jo.setItems(arr);
        assertArrayEquals(arr, jo.getItems());
    }

    @Test(expected = JsonIoException.class)
    public void testSetItemsNullThrows() {
        JsonObject jo = new JsonObject();
        jo.setItems(null);
    }

    @Test(expected = JsonIoException.class)
    public void testSetItemsNonArrayThrows() {
        JsonObject jo = new JsonObject();
        jo.setItems(new Object()); // not an array
    }

    /* --------------------------------------------------------------
     * get/set Keys
     * -------------------------------------------------------------- */
    @Test
    public void testSetKeysAndGetKeys() {
        JsonObject jo = new JsonObject();
        Object[] ks = new Object[]{"k1", "k2"};
        jo.setKeys(ks);
        assertArrayEquals(ks, jo.getKeys());
    }

    @Test(expected = JsonIoException.class)
    public void testSetKeysNullThrows() {
        JsonObject jo = new JsonObject();
        jo.setKeys(null);
    }

    @Test(expected = JsonIoException.class)
    public void testSetKeysNonArrayThrows() {
        JsonObject jo = new JsonObject();
        jo.setKeys(new Object()); // not an array
    }

    /* --------------------------------------------------------------
     * size() and getLength()
     * -------------------------------------------------------------- */
    @Test
    public void testSizeReflectsItems() {
        JsonObject jo = new JsonObject();
        jo.setItems(new Object[]{"x", "y", "z"});
        assertEquals(3, jo.size());
        assertEquals(3, jo.getLength());
    }

    @Test
    public void testSizeReflectsStoreWhenNoItems() {
        JsonObject jo = withStoreEntries("a", 1, "b", 2);
        assertEquals(2, jo.size());
        assertEquals(2, jo.getLength());
    }

    /* --------------------------------------------------------------
     * setValue / getValue / hasValue
     * -------------------------------------------------------------- */
    @Test
    public void testValueHandling() {
        JsonObject jo = new JsonObject();
        jo.setValue("myValue");
        assertEquals("myValue", jo.getValue());
        assertTrue(jo.hasValue());
    }

    @Test
    public void testHasValueNegative() {
        JsonObject jo = new JsonObject();
        jo.put("x", 10);
        assertFalse(jo.hasValue());
    }

    /* --------------------------------------------------------------
     * hashCode() caching and array handling
     * -------------------------------------------------------------- */
    @Test
    public void testHashCodeWithKeysAndItems() {
        JsonObject jo = new JsonObject();
        jo.setKeys(new Object[]{"k1", "k2"});
        jo.setItems(new Object[]{"v1", "v2"});
        int first = jo.hashCode();
        int second = jo.hashCode();
        assertEquals(first, second);
        // mutate and verify hash changes
        jo.put("newKey", "newVal");
        assertNotEquals(first, jo.hashCode());
    }

    @Test
    public void testHashCodeEmptyObject() {
        JsonObject jo = new JsonObject();
        assertEquals(1, jo.hashCode()); // result = 1 when nothing set
    }

    /* --------------------------------------------------------------
     * equals()
     * -------------------------------------------------------------- */
    @Test
    public void testEqualsSameReference() {
        JsonObject jo = new JsonObject();
        assertTrue(jo.equals(jo));
    }

    @Test
    public void testEqualsDifferentTypes() {
        JsonObject jo = new JsonObject();
        assertFalse(jo.equals("not a JsonObject"));
    }

    @Test
    public void testEqualsWithSameContent() {
        JsonObject a = new JsonObject();
        a.setKeys(new Object[]{"k"});
        a.setItems(new Object[]{"v"});
        a.put("extra", 42);

        JsonObject b = new JsonObject();
        b.setKeys(new Object[]{"k"});
        b.setItems(new Object[]{"v"});
        b.put("extra", 42);

        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void testEqualsDifferentItems() {
        JsonObject a = new JsonObject();
        a.setItems(new Object[]{"a"});
        JsonObject b = new JsonObject();
        b.setItems(new Object[]{"b"});
        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsDifferentKeysLength() {
        JsonObject a = new JsonObject();
        a.setKeys(new Object[]{"k1"});
        a.setItems(new Object[]{"v1"});
        JsonObject b = new JsonObject();
        b.setKeys(new Object[]{"k1", "k2"});
        b.setItems(new Object[]{"v1", "v2"});
        assertFalse(a.equals(b));
    }

    /* --------------------------------------------------------------
     * isEmpty()
     * -------------------------------------------------------------- */
    @Test
    public void testIsEmptyWhenNoData() {
        JsonObject jo = new JsonObject();
        assertTrue(jo.isEmpty());
    }

    @Test
    public void testIsEmptyWhenItemsPresent() {
        JsonObject jo = new JsonObject();
        jo.setItems(new Object[]{"x"});
        assertFalse(jo.isEmpty());
    }

    /* --------------------------------------------------------------
     * remove / put / putAll / clear
     * -------------------------------------------------------------- */
    @Test
    public void testRemoveAndPut() {
        JsonObject jo = withStoreEntries("a", 1, "b", 2);
        Object removed = jo.remove("a");
        assertEquals(1, removed);
        assertNull(jo.get("a"));
        assertEquals(1, jo.size());

        jo.put("c", 3);
        assertEquals(3, jo.get("c"));
        assertEquals(2, jo.size());
    }

    @Test
    public void testPutAllAndClear() {
        JsonObject jo = new JsonObject();
        Map<String, Integer> map = new HashMap<>();
        map.put("x", 10);
        map.put("y", 20);
        jo.putAll(map);
        assertEquals(10, jo.get("x"));
        assertEquals(20, jo.get("y"));
        assertEquals(2, jo.size());

        jo.clear();
        assertTrue(jo.isEmpty());
        assertTrue(jo.getKeys() == null && jo.getItems() == null);
        assertEquals(0, jo.size());
    }

    /* --------------------------------------------------------------
     * containsKey / containsValue
     * -------------------------------------------------------------- */
    @Test
    public void testContainsKeyWhenUsingKeysArray() {
        JsonObject jo = new JsonObject();
        jo.setKeys(new Object[]{"k1", "k2"});
        jo.setItems(new Object[]{"v1", "v2"});
        assertTrue(jo.containsKey("k2"));
        assertFalse(jo.containsKey("k3"));
    }

    @Test
    public void testContainsValueWhenUsingItemsArray() {
        JsonObject jo = new JsonObject();
        jo.setKeys(new Object[]{"k1"});
        jo.setItems(new Object[]{"val"});
        assertTrue(jo.containsValue("val"));
        assertFalse(jo.containsValue("other"));
    }

    @Test
    public void testContainsKeyDelegatesToStore() {
        JsonObject jo = withStoreEntries("a", 1);
        assertTrue(jo.containsKey("a"));
        assertFalse(jo.containsKey("b"));
    }

    @Test
    public void testContainsValueDelegatesToStore() {
        JsonObject jo = withStoreEntries("a", 1);
        assertTrue(jo.containsValue(1));
        assertFalse(jo.containsValue(2));
    }

    /* --------------------------------------------------------------
     * get()
     * -------------------------------------------------------------- */
    @Test
    public void testGetWithKeysAndItems() {
        JsonObject jo = new JsonObject();
        jo.setKeys(new Object[]{"alpha", "beta"});
        jo.setItems(new Object[]{10, 20});
        assertEquals(10, jo.get("alpha"));
        assertEquals(20, jo.get("beta"));
        assertNull(jo.get("gamma"));
    }

    @Test
    public void testGetDelegatesToStore() {
        JsonObject jo = withStoreEntries("x", 99);
        assertEquals(99, jo.get("x"));
    }

    /* --------------------------------------------------------------
     * keySet / values / entrySet
     * -------------------------------------------------------------- */
    @Test
    public void testKeySetFromKeysArray() {
        JsonObject jo = new JsonObject();
        jo.setKeys(new Object[]{"k1", "k2"});
        Set<Object> ks = jo.keySet();
        assertEquals(new LinkedHashSet<>(Arrays.asList("k1", "k2")), ks);
    }

    @Test
    public void testKeySetFromStore() {
        JsonObject jo = withStoreEntries("a", 1, "b", 2);
        Set<Object> ks = jo.keySet();
        assertEquals(new LinkedHashSet<>(Arrays.asList("a", "b")), ks);
    }

    @Test
    public void testValuesFromItemsArray() {
        JsonObject jo = new JsonObject();
        jo.setItems(new Object[]{"v1", "v2"});
        Collection<Object> vals = jo.values();
        assertEquals(new LinkedHashSet<>(Arrays.asList("v1", "v2")), vals);
    }

    @Test
    public void testValuesFromStore() {
        JsonObject jo = withStoreEntries("a", 1, "b", 2);
        Collection<Object> vals = jo.values();
        assertTrue(vals.containsAll(Arrays.asList(1, 2)));
        assertEquals(2, vals.size());
    }

    @Test
    public void testEntrySetFromKeysItems() {
        JsonObject jo = new JsonObject();
        jo.setKeys(new Object[]{"k1", "k2"});
        jo.setItems(new Object[]{"v1", "v2"});
        Set<Map.Entry<Object, Object>> entries = jo.entrySet();

        Map<Object, Object> expected = new LinkedHashMap<>();
        expected.put("k1", "v1");
        expected.put("k2", "v2");

        for (Map.Entry<Object, Object> e : entries) {
            assertTrue(expected.containsKey(e.getKey()));
            assertEquals(expected.get(e.getKey()), e.getValue());

            // test setValue on the entry
            Object old = e.setValue("new-" + e.getValue());
            assertEquals(old, expected.get(e.getKey()));
            expected.put(e.getKey(), "new-" + old);
        }

        // after mutation the JsonObject should reflect the new values
        assertEquals("new-v1", jo.get("k1"));
        assertEquals("new-v2", jo.get("k2"));
    }

    @Test
    public void testEntrySetFromStore() {
        JsonObject jo = withStoreEntries("x", 5);
        Set<Map.Entry<Object, Object>> entries = jo.entrySet();
        assertEquals(1, entries.size());
        Map.Entry<Object, Object> e = entries.iterator().next();
        assertEquals("x", e.getKey());
        assertEquals(5, e.getValue());
    }

    /* --------------------------------------------------------------
     * asTwoArrays()
     * -------------------------------------------------------------- */
    @Test
    public void testAsTwoArraysConvertsStoreToArrays() {
        JsonObject jo = withStoreEntries("one", 1, "two", 2);
        assertNull(jo.getKeys());
        assertNull(jo.getItems());

        Map.Entry<Object[], Object[]> entry = jo.asTwoArrays();

        assertArrayEquals(new Object[]{"one", "two"}, entry.getKey());
        assertArrayEquals(new Object[]{1, 2}, entry.getValue());

        // after conversion jsonStore must be empty and keys/items set
        assertTrue(jo.jsonStore.isEmpty());
        assertArrayEquals(entry.getKey(), jo.getKeys());
        assertArrayEquals(entry.getValue(), jo.getItems());
    }

    @Test
    public void testAsTwoArraysWhenAlreadyArrays() {
        JsonObject jo = new JsonObject();
        Object[] ks = new Object[]{"k"};
        Object[] vs = new Object[]{"v"};
        jo.setKeys(ks);
        jo.setItems(vs);
        Map.Entry<Object[], Object[]> entry = jo.asTwoArrays();
        assertSame(ks, entry.getKey());
        assertSame(vs, entry.getValue());
    }

    @Test
    public void testAsTwoArraysUnbalancedThrows() {
        JsonObject jo = new JsonObject();
        jo.setKeys(new Object[]{"k1"});
        // items left null -> should throw
        try {
            jo.asTwoArrays();
            fail("Expected JsonIoException due to unbalanced keys/items");
        } catch (JsonIoException ex) {
            assertTrue(ex.getMessage().contains("@keys or @items cannot be empty"));
        }
    }

    @Test
    public void testAsTwoArraysMismatchedLengthThrows() {
        JsonObject jo = new JsonObject();
        jo.setKeys(new Object[]{"k1", "k2"});
        jo.setItems(new Object[]{"v1"});
        try {
            jo.asTwoArrays();
            fail("Expected JsonIoException due to length mismatch");
        } catch (JsonIoException ex) {
            assertTrue(ex.getMessage().contains("@keys and @items must be same length"));
        }
    }

    /* --------------------------------------------------------------
     * rehashMaps()
     * -------------------------------------------------------------- */
    @Test
    public void testRehashMapsTransfersToStoreAndTarget() {
        JsonObject jo = new JsonObject();
        jo.setKeys(new Object[]{"a", "b"});
        jo.setItems(new Object[]{10, 20});

        // set a target map to receive the entries
        Map<Object, Object> targetMap = new LinkedHashMap<>();
        jo.setTarget(targetMap);

        jo.rehashMaps();

        // jsonStore should now contain the entries
        assertEquals(10, jo.get("a"));
        assertEquals(20, jo.get("b"));
        assertEquals(2, jo.size());

        // target map should also have the entries
        assertEquals(10, targetMap.get("a"));
        assertEquals(20, targetMap.get("b"));

        // keys and items cleared
        assertNull(jo.getKeys());
        assertNull(jo.getItems());
    }

    @Test
    public void testRehashMapsNoOpWhenNoArrays() {
        JsonObject jo = withStoreEntries("x", 1);
        jo.rehashMaps(); // should not throw
        assertEquals(1, jo.size());
        assertEquals(1, jo.get("x"));
    }

    /* --------------------------------------------------------------
     * Additional edge cases for hashCode/equality after mutation
     * -------------------------------------------------------------- */
    @Test
    public void testHashCodeChangesAfterArrayMutation() {
        JsonObject jo = new JsonObject();
        jo.setKeys(new Object[]{"k"});
        jo.setItems(new Object[]{"v"});
        int before = jo.hashCode();

        // mutate the underlying array directly
        jo.getItems()[0] = "changed";
        // force recompute
        jo.put("new", "val");
        int after = jo.hashCode();

        assertNotEquals(before, after);
    }

    @Test
    public void testEqualsConsidersMutableArrays() {
        JsonObject a = new JsonObject();
        a.setKeys(new Object[]{"k"});
        a.setItems(new Object[]{"v"});
        JsonObject b = new JsonObject();
        b.setKeys(new Object[]{"k"});
        b.setItems(new Object[]{"v"});
        assertTrue(a.equals(b));

        // change one array in 'a'
        a.getItems()[0] = "different";
        assertFalse(a.equals(b));
    }
}
