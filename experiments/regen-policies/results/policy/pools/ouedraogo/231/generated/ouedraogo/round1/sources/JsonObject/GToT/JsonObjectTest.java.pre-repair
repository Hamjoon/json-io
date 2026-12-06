package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class JsonObjectTest {

    /* -------------------------------------------------
     * Helper methods
     * ------------------------------------------------- */
    private JsonObject createEmpty() {
        return new JsonObject();
    }

    private JsonObject withMapEntries(Object... kv) {
        JsonObject jo = new JsonObject();
        for (int i = 0; i < kv.length; i += 2) {
            jo.put(kv[i], kv[i + 1]);
        }
        return jo;
    }

    /* -------------------------------------------------
     * 1. toString()
     * ------------------------------------------------- */
    @Test
    public void testToStringBasic() {
        JsonObject jo = createEmpty();
        jo.setId(123);
        jo.setTypeString("MyType");
        jo.setTarget(new Object()); // non‑null target
        String s = jo.toString();
        assertTrue(s.contains("id:123"));
        assertTrue(s.contains("type:MyType"));
        assertTrue(s.contains("target:MyType"));
        assertTrue(s.contains("size:0"));
    }

    /* -------------------------------------------------
     * 2. isMap()
     * ------------------------------------------------- */
    @Test
    public void testIsMapWithTargetMap() {
        JsonObject jo = createEmpty();
        Map<String, Integer> map = new LinkedHashMap<>();
        jo.setTarget(map);
        assertTrue(jo.isMap());
        assertFalse(jo.isCollection());
    }

    @Test
    public void testIsMapWithTypeAssignable() {
        JsonObject jo = createEmpty();
        // Simulate a JsonValue type that is a Map subclass
        jo.setJavaType(LinkedHashMap.class);
        assertTrue(jo.isMap());
    }

    /* -------------------------------------------------
     * 3. isCollection()
     * ------------------------------------------------- */
    @Test
    public void testIsCollectionWithTargetCollection() {
        JsonObject jo = createEmpty();
        List<String> list = new ArrayList<>();
        jo.setTarget(list);
        assertTrue(jo.isCollection());
        assertFalse(jo.isMap());
    }

    @Test
    public void testIsCollectionWhenItemsSet() {
        JsonObject jo = createEmpty();
        jo.setItems(new Object[]{"a", "b"});
        // keys are null, raw type is null -> should be a collection (non‑array)
        assertTrue(jo.isCollection());
        assertFalse(jo.isArray()); // because keys == null but items != null makes isArray true only when target null and type null, which is the case; however isCollection also true per logic when items != null && keys == null && raw type not array.
    }

    /* -------------------------------------------------
     * 4. isArray()
     * ------------------------------------------------- */
    @Test
    public void testIsArrayWhenItemsSetAndKeysNull() {
        JsonObject jo = createEmpty();
        jo.setItems(new Object[]{1, 2, 3});
        assertTrue(jo.isArray());
    }

    @Test
    public void testIsArrayWhenTargetIsArray() {
        JsonObject jo = createEmpty();
        String[] arr = new String[]{"x", "y"};
        jo.setTarget(arr);
        assertTrue(jo.isArray());
    }

    /* -------------------------------------------------
     * 5. get/set Items
     * ------------------------------------------------- */
    @Test
    public void testSetItemsAndGetItems() {
        JsonObject jo = createEmpty();
        Object[] data = new Object[]{"one", 2};
        jo.setItems(data);
        assertArrayEquals(data, jo.getItems());
    }

    @Test
    public void testSetItemsNullThrows() {
        JsonObject jo = createEmpty();
        try {
            jo.setItems(null);
            fail("Expected JsonIoException");
        } catch (JsonIoException e) {
            assertEquals("Argument array cannot be null", e.getMessage());
        }
    }

    /* -------------------------------------------------
     * 6. get/set Keys (package‑private)
     * ------------------------------------------------- */
    @Test
    public void testSetKeysAndGetKeys() {
        JsonObject jo = createEmpty();
        Object[] ks = new Object[]{"k1", "k2"};
        jo.setKeys(ks); // package‑private, same package test can call
        assertArrayEquals(ks, jo.getKeys());
    }

    @Test
    public void testSetKeysNullThrows() {
        JsonObject jo = createEmpty();
        try {
            jo.setKeys(null);
            fail("Expected JsonIoException");
        } catch (JsonIoException e) {
            assertEquals("Argument 'keys' cannot be null", e.getMessage());
        }
    }

    /* -------------------------------------------------
     * 7. get/set TypeString (package‑private)
     * ------------------------------------------------- */
    @Test
    public void testTypeStringRoundTrip() {
        JsonObject jo = createEmpty();
        jo.setTypeString("com.example.Foo");
        assertEquals("com.example.Foo", jo.getTypeString());
    }

    /* -------------------------------------------------
     * 8. size() and getLength()
     * ------------------------------------------------- */
    @Test
    public void testSizeWithItems() {
        JsonObject jo = createEmpty();
        jo.setItems(new Object[]{1, 2, 3, 4});
        assertEquals(4, jo.size());
        assertEquals(4, jo.getLength());
    }

    @Test
    public void testSizeWithMapEntries() {
        JsonObject jo = withMapEntries("a", 1, "b", 2);
        assertEquals(2, jo.size());
    }

    /* -------------------------------------------------
     * 9. set/get Value, hasValue()
     * ------------------------------------------------- */
    @Test
    public void testValueHandling() {
        JsonObject jo = createEmpty();
        jo.setValue("theValue");
        assertEquals("theValue", jo.getValue());
        assertTrue(jo.hasValue());
    }

    @Test
    public void testHasValueWhenNotSingleEntry() {
        JsonObject jo = withMapEntries("x", 10, "y", 20);
        assertFalse(jo.hasValue());
    }

    /* -------------------------------------------------
     * 10. hashCode() caching and invalidation
     * ------------------------------------------------- */
    @Test
    public void testHashCodeCaching() {
        JsonObject jo = createEmpty();
        jo.put("a", 1);
        int h1 = jo.hashCode();
        int h2 = jo.hashCode(); // should be cached
        assertEquals(h1, h2);

        // modify the object => cache must be cleared
        jo.put("b", 2);
        int h3 = jo.hashCode();
        assertNotEquals(h1, h3);
    }

    /* -------------------------------------------------
     * 11. equals()
     * ------------------------------------------------- */
    @Test
    public void testEqualsSameInstance() {
        JsonObject jo = createEmpty();
        assertTrue(jo.equals(jo));
    }

    @Test
    public void testEqualsDifferentClass() {
        JsonObject jo = createEmpty();
        assertFalse(jo.equals("string"));
    }

    @Test
    public void testEqualsWithSameMapContent() {
        JsonObject jo1 = withMapEntries("k", "v");
        JsonObject jo2 = withMapEntries("k", "v");
        assertTrue(jo1.equals(jo2));
        assertTrue(jo2.equals(jo1));
    }

    @Test
    public void testEqualsWithDifferentItemsArrays() {
        JsonObject jo1 = createEmpty();
        JsonObject jo2 = createEmpty();
        jo1.setItems(new Object[]{1, 2});
        jo2.setItems(new Object[]{1, 3});
        assertFalse(jo1.equals(jo2));
    }

    /* -------------------------------------------------
     * 12. isEmpty()
     * ------------------------------------------------- */
    @Test
    public void testIsEmptyWhenNoData() {
        JsonObject jo = createEmpty();
        assertTrue(jo.isEmpty());
    }

    @Test
    public void testIsEmptyWhenHasEntries() {
        JsonObject jo = withMapEntries("a", 1);
        assertFalse(jo.isEmpty());
    }

    /* -------------------------------------------------
     * 13. Map interface methods (put, get, remove, containsKey/Value, keySet, values, entrySet)
     * ------------------------------------------------- */
    @Test
    public void testMapPutGetRemove() {
        JsonObject jo = createEmpty();
        jo.put("one", 1);
        assertEquals(1, jo.get("one"));
        assertTrue(jo.containsKey("one"));
        assertTrue(jo.containsValue(1));

        Object removed = jo.remove("one");
        assertEquals(1, removed);
        assertFalse(jo.containsKey("one"));
        assertTrue(jo.isEmpty());
    }

    @Test
    public void testKeySetAndValuesWhenUsingArrays() {
        JsonObject jo = createEmpty();
        jo.setKeys(new Object[]{"k1", "k2"});
        jo.setItems(new Object[]{"v1", "v2"});

        Set<Object> ks = jo.keySet();
        assertEquals(new LinkedHashSet<>(Arrays.asList("k1", "k2")), ks);

        Collection<Object> vals = jo.values();
        assertEquals(new LinkedHashSet<>(Arrays.asList("v1", "v2")), vals);
    }

    @Test
    public void testEntrySetWhenUsingArrays() {
        JsonObject jo = createEmpty();
        jo.setKeys(new Object[]{"a", "b"});
        jo.setItems(new Object[]{10, 20});

        Set<Map.Entry<Object, Object>> entries = jo.entrySet();
        assertEquals(2, entries.size());

        Map<Object, Object> expected = new LinkedHashMap<>();
        expected.put("a", 10);
        expected.put("b", 20);

        for (Map.Entry<Object, Object> e : entries) {
            assertTrue(expected.containsKey(e.getKey()));
            assertEquals(expected.get(e.getKey()), e.getValue());

            // test setValue updates the underlying items array
            Object old = e.setValue("new-" + e.getValue());
            assertEquals(expected.get(e.getKey()), old);
            assertEquals("new-" + old, jo.get(e.getKey()));
        }
    }

    /* -------------------------------------------------
     * 14. asTwoArrays() – normal conversion
     * ------------------------------------------------- */
    @Test
    public void testAsTwoArraysConversion() {
        JsonObject jo = withMapEntries("x", 100, "y", 200);
        // ensure keys/items are still null
        assertNull(jo.getKeys());
        assertNull(jo.getItems());

        Map.Entry<Object[], Object[]> entry = jo.asTwoArrays();

        assertArrayEquals(new Object[]{"x", "y"}, entry.getKey());
        assertArrayEquals(new Object[]{100, 200}, entry.getValue());

        // after conversion jsonStore must be empty, keys/items populated
        assertTrue(jo.jsonStore.isEmpty());
        assertArrayEquals(entry.getKey(), jo.getKeys());
        assertArrayEquals(entry.getValue(), jo.getItems());
    }

    @Test
    public void testAsTwoArraysWhenKeysItemsAlreadySet() {
        JsonObject jo = createEmpty();
        jo.setKeys(new Object[]{"k"});
        jo.setItems(new Object[]{"v"});
        Map.Entry<Object[], Object[]> entry = jo.asTwoArrays();
        assertArrayEquals(new Object[]{"k"}, entry.getKey());
        assertArrayEquals(new Object[]{"v"}, entry.getValue());
    }

    @Test
    public void testAsTwoArraysUnbalancedThrows() {
        JsonObject jo = createEmpty();
        jo.setKeys(new Object[]{"k"});
        // items left null
        try {
            jo.asTwoArrays();
            fail("Expected JsonIoException for unbalanced keys/items");
        } catch (JsonIoException e) {
            assertEquals("@keys or @items cannot be empty if the other is not empty", e.getMessage());
        }

        jo = createEmpty();
        jo.setItems(new Object[]{"v"});
        // keys left null
        try {
            jo.asTwoArrays();
            fail("Expected JsonIoException for unbalanced keys/items");
        } catch (JsonIoException e) {
            assertEquals("@keys or @items cannot be empty if the other is not empty", e.getMessage());
        }
    }

    @Test
    public void testAsTwoArraysMismatchedLengthsThrows() {
        JsonObject jo = createEmpty();
        jo.setKeys(new Object[]{"k1", "k2"});
        jo.setItems(new Object[]{"v1"});
        try {
            jo.asTwoArrays();
            fail("Expected JsonIoException for mismatched lengths");
        } catch (JsonIoException e) {
            assertEquals("@keys and @items must be same length", e.getMessage());
        }
    }

    /* -------------------------------------------------
     * 15. rehashMaps()
     * ------------------------------------------------- */
    @Test
    public void testRehashMapsTransfersData() {
        JsonObject jo = createEmpty();
        jo.setKeys(new Object[]{"a", "b"});
        jo.setItems(new Object[]{1, 2});
        // set a target map to verify that it also receives the entries
        Map<String, Integer> target = new LinkedHashMap<>();
        jo.setTarget(target);

        jo.rehashMaps();

        // After rehash, jsonStore should contain the entries
        assertEquals(2, jo.jsonStore.size());
        assertEquals(1, jo.jsonStore.get("a"));
        assertEquals(2, jo.jsonStore.get("b"));

        // Target map should also contain the entries
        assertEquals(Integer.valueOf(1), target.get("a"));
        assertEquals(Integer.valueOf(2), target.get("b"));

        // keys and items must be cleared
        assertNull(jo.getKeys());
        assertNull(jo.getItems());
    }

    @Test
    public void testRehashMapsWhenNoArraysDoesNothing() {
        JsonObject jo = withMapEntries("x", 10);
        // No keys/items set
        jo.rehashMaps(); // should not throw
        assertEquals(1, jo.size());
        assertEquals(10, jo.get("x"));
    }

    /* -------------------------------------------------
     * 16. clear()
     * ------------------------------------------------- */
    @Test
    public void testClearResetsAllState() {
        JsonObject jo = createEmpty();
        jo.put("k", "v");
        jo.setItems(new Object[]{"i1"});
        jo.setKeys(new Object[]{"k1"});
        jo.setValue("val");
        jo.clear();

        assertTrue(jo.isEmpty());
        assertNull(jo.getKeys());
        assertNull(jo.getItems());
        assertNull(jo.getValue());
        assertTrue(jo.jsonStore.isEmpty());
    }
}
