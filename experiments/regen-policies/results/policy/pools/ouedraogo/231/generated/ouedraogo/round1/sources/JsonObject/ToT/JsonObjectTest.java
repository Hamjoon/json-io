package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Type;
import java.util.*;

public class JsonObjectTest {

    /* ----------------------------------------------------------------------
     * Helper to create a fresh JsonObject with no meta-data set.
     * ---------------------------------------------------------------------- */
    private JsonObject newObject() {
        return new JsonObject();
    }

    /* ----------------------------------------------------------------------
     * toString()
     * ---------------------------------------------------------------------- */
    @Test
    public void testToStringWithDefaults() {
        JsonObject jo = newObject();
        // default id is 0, type is null, target is null, line/col are 0
        String s = jo.toString();
        assertTrue(s.startsWith("JsonObject(id:0, type:not set, target:null"));
        assertTrue(s.contains("size:0)"));
    }

    @Test
    public void testToStringWithTypeAndTarget() {
        JsonObject jo = newObject();
        jo.setType(new Type() {
            @Override public String getTypeName() { return "my.Type"; }
        });
        jo.setTarget(new ArrayList<>());
        String s = jo.toString();
        assertTrue(s.contains("type:my.Type"));
        assertTrue(s.contains("target:my.Type"));
    }

    /* ----------------------------------------------------------------------
     * isMap()
     * ---------------------------------------------------------------------- */
    @Test
    public void testIsMapWhenTargetIsMap() {
        JsonObject jo = newObject();
        Map<String, String> map = new HashMap<>();
        jo.setTarget(map);
        assertTrue(jo.isMap());
    }

    @Test
    public void testIsMapWhenTargetIsNotMapButTypeIsMap() {
        JsonObject jo = newObject();
        // Simulate a declared type of Map without a concrete target
        jo.setType(new Type() {
            @Override public String getTypeName() { return "java.util.Map"; }
        });
        // getRawType() in JsonValue resolves the class from Type; we assume it works.
        assertTrue(jo.isMap());
    }

    @Test
    public void testIsMapWhenNeitherTargetNorTypeIsMap() {
        JsonObject jo = newObject();
        assertFalse(jo.isMap());
    }

    /* ----------------------------------------------------------------------
     * isCollection()
     * ---------------------------------------------------------------------- */
    @Test
    public void testIsCollectionWithTargetCollection() {
        JsonObject jo = newObject();
        jo.setTarget(new LinkedHashSet<>());
        assertTrue(jo.isCollection());
    }

    @Test
    public void testIsCollectionWithItemsAndNoKeys() {
        JsonObject jo = newObject();
        jo.setItems(new Object[] {1, 2, 3});
        // keys == null, items != null, raw type is not an array (null -> false)
        assertTrue(jo.isCollection());
    }

    @Test
    public void testIsCollectionFalseWhenMap() {
        JsonObject jo = newObject();
        jo.setTarget(new HashMap<>());
        assertFalse(jo.isCollection());
    }

    /* ----------------------------------------------------------------------
     * isArray()
     * ---------------------------------------------------------------------- */
    @Test
    public void testIsArrayWhenTargetIsArray() {
        JsonObject jo = newObject();
        jo.setTarget(new int[]{1, 2});
        assertTrue(jo.isArray());
    }

    @Test
    public void testIsArrayWhenTypeIsArray() {
        JsonObject jo = newObject();
        jo.setType(new Type() {
            @Override public String getTypeName() { return "int[]"; }
        });
        // JsonValue#getRawType() would return int[].class; we assume it works.
        assertTrue(jo.isArray());
    }

    @Test
    public void testIsArrayWhenItemsPresentAndNoKeys() {
        JsonObject jo = newObject();
        jo.setItems(new Object[] {"a", "b"});
        assertTrue(jo.isArray());
    }

    @Test
    public void testIsArrayFalseOtherwise() {
        JsonObject jo = newObject();
        assertFalse(jo.isArray());
    }

    /* ----------------------------------------------------------------------
     * setItems / getItems
     * ---------------------------------------------------------------------- */
    @Test
    public void testSetItemsAndGetItems() {
        JsonObject jo = newObject();
        Object[] arr = new Object[] {"x", "y"};
        jo.setItems(arr);
        assertArrayEquals(arr, jo.getItems());
    }

    @Test
    public void testSetItemsNullThrows() {
        JsonObject jo = newObject();
        try {
            jo.setItems(null);
            fail("Expected JsonIoException");
        } catch (JsonIoException ex) {
            assertEquals("Argument array cannot be null", ex.getMessage());
        }
    }

    /* ----------------------------------------------------------------------
     * setKeys / getKeys
     * ---------------------------------------------------------------------- */
    @Test
    public void testSetKeysAndGetKeys() {
        JsonObject jo = newObject();
        Object[] ks = new Object[] {"k1", "k2"};
        jo.setKeys(ks);
        assertArrayEquals(ks, jo.getKeys());
    }

    @Test
    public void testSetKeysNullThrows() {
        JsonObject jo = newObject();
        try {
            jo.setKeys(null);
            fail("Expected JsonIoException");
        } catch (JsonIoException ex) {
            assertEquals("Argument 'keys' cannot be null", ex.getMessage());
        }
    }

    /* ----------------------------------------------------------------------
     * typeString getters / setters
     * ---------------------------------------------------------------------- */
    @Test
    public void testTypeStringRoundTrip() {
        JsonObject jo = newObject();
        jo.setTypeString("my.Type");
        assertEquals("my.Type", jo.getTypeString());
    }

    /* ----------------------------------------------------------------------
     * size() and getLength()
     * ---------------------------------------------------------------------- */
    @Test
    public void testSizeAndLengthWithItems() {
        JsonObject jo = newObject();
        jo.setItems(new Object[] {1, 2, 3});
        assertEquals(3, jo.size());
        assertEquals(3, jo.getLength());
    }

    @Test
    public void testSizeAndLengthWithJsonStore() {
        JsonObject jo = newObject();
        jo.put("a", 10);
        jo.put("b", 20);
        assertEquals(2, jo.size());
        assertEquals(2, jo.getLength());
    }

    /* ----------------------------------------------------------------------
     * value handling (setValue/getValue/hasValue)
     * ---------------------------------------------------------------------- */
    @Test
    public void testValueMethods() {
        JsonObject jo = newObject();
        jo.setValue("theValue");
        assertEquals("theValue", jo.getValue());
        assertTrue(jo.hasValue());
        // Adding a second entry should make hasValue false
        jo.put("other", 123);
        assertFalse(jo.hasValue());
    }

    /* ----------------------------------------------------------------------
     * hashCode caching
     * ---------------------------------------------------------------------- */
    @Test
    public void testHashCodeCaching() {
        JsonObject jo = newObject();
        jo.put("x", 1);
        jo.put("y", 2);
        int first = jo.hashCode();
        int second = jo.hashCode(); // should be cached, same result
        assertEquals(first, second);
        // Mutate and ensure hash is recomputed
        jo.put("z", 3);
        assertNotEquals(first, jo.hashCode());
    }

    /* ----------------------------------------------------------------------
     * equals()
     * ---------------------------------------------------------------------- */
    @Test
    public void testEqualsWithSameContent() {
        JsonObject a = newObject();
        JsonObject b = newObject();

        a.setItems(new Object[] {"a", "b"});
        b.setItems(new Object[] {"a", "b"});
        a.setKeys(new Object[] {1, 2});
        b.setKeys(new Object[] {1, 2});
        a.put("extra", "val");
        b.put("extra", "val");

        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void testEqualsWithDifferentItems() {
        JsonObject a = newObject();
        JsonObject b = newObject();

        a.setItems(new Object[] {"a"});
        b.setItems(new Object[] {"b"});
        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsWithDifferentMaps() {
        JsonObject a = newObject();
        JsonObject b = newObject();

        a.put("k", "v1");
        b.put("k", "v2");
        assertFalse(a.equals(b));
    }

    /* ----------------------------------------------------------------------
     * isEmpty()
     * ---------------------------------------------------------------------- */
    @Test
    public void testIsEmptyWhenEmpty() {
        JsonObject jo = newObject();
        assertTrue(jo.isEmpty());
        jo.put("k", "v");
        assertFalse(jo.isEmpty());
    }

    /* ----------------------------------------------------------------------
     * remove(), put(), putAll()
     * ---------------------------------------------------------------------- */
    @Test
    public void testPutAndRemove() {
        JsonObject jo = newObject();
        jo.put("a", 1);
        jo.put("b", 2);
        assertEquals(2, jo.size());
        Object removed = jo.remove("a");
        assertEquals(1, removed);
        assertNull(jo.get("a"));
        assertEquals(1, jo.size());
    }

    @Test
    public void testPutAll() {
        JsonObject jo = newObject();
        Map<String, Integer> src = new HashMap<>();
        src.put("x", 10);
        src.put("y", 20);
        jo.putAll(src);
        assertEquals(2, jo.size());
        assertEquals(Integer.valueOf(10), jo.get("x"));
        assertEquals(Integer.valueOf(20), jo.get("y"));
    }

    /* ----------------------------------------------------------------------
     * clear()
     * ---------------------------------------------------------------------- */
    @Test
    public void testClearResetsAllState() {
        JsonObject jo = newObject();
        jo.put("k", "v");
        jo.setItems(new Object[] {1, 2});
        jo.setKeys(new Object[] {"a", "b"});
        jo.clear();

        assertTrue(jo.isEmpty());
        assertNull(jo.getItems());
        assertNull(jo.getKeys());
        assertNull(jo.getValue());
    }

    /* ----------------------------------------------------------------------
     * containsKey / containsValue
     * ---------------------------------------------------------------------- */
    @Test
    public void testContainsKeyWithKeysArray() {
        JsonObject jo = newObject();
        jo.setKeys(new Object[] {"foo", "bar"});
        jo.setItems(new Object[] {1, 2});
        assertTrue(jo.containsKey("foo"));
        assertFalse(jo.containsKey("baz"));
    }

    @Test
    public void testContainsValueWithItemsArray() {
        JsonObject jo = newObject();
        jo.setKeys(new Object[] {"k1", "k2"});
        jo.setItems(new Object[] {"v1", "v2"});
        assertTrue(jo.containsValue("v2"));
        assertFalse(jo.containsValue("v3"));
    }

    /* ----------------------------------------------------------------------
     * get()
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetWithArrays() {
        JsonObject jo = newObject();
        jo.setKeys(new Object[] {"one", "two"});
        jo.setItems(new Object[] {10, 20});
        assertEquals(10, jo.get("one"));
        assertEquals(20, jo.get("two"));
        assertNull(jo.get("three"));
    }

    @Test
    public void testGetWithJsonStore() {
        JsonObject jo = newObject();
        jo.put("alpha", "A");
        assertEquals("A", jo.get("alpha"));
    }

    /* ----------------------------------------------------------------------
     * keySet(), values(), entrySet()
     * ---------------------------------------------------------------------- */
    @Test
    public void testKeySetWithArrayKeys() {
        JsonObject jo = newObject();
        jo.setKeys(new Object[] {"k1", "k2"});
        jo.setItems(new Object[] {1, 2});
        Set<Object> ks = jo.keySet();
        assertEquals(new LinkedHashSet<>(Arrays.asList("k1", "k2")), ks);
    }

    @Test
    public void testValuesWithArrayItems() {
        JsonObject jo = newObject();
        jo.setKeys(new Object[] {"k1", "k2"});
        jo.setItems(new Object[] {"v1", "v2"});
        Collection<Object> vals = jo.values();
        assertEquals(new LinkedHashSet<>(Arrays.asList("v1", "v2")), new LinkedHashSet<>(vals));
    }

    @Test
    public void testEntrySetWithArrays() {
        JsonObject jo = newObject();
        jo.setKeys(new Object[] {"a", "b"});
        jo.setItems(new Object[] {100, 200});
        Set<Map.Entry<Object, Object>> entries = jo.entrySet();

        Map<Object, Object> expected = new LinkedHashMap<>();
        expected.put("a", 100);
        expected.put("b", 200);

        for (Map.Entry<Object, Object> e : entries) {
            assertTrue(expected.containsKey(e.getKey()));
            assertEquals(expected.get(e.getKey()), e.getValue());

            // test setValue mutates the underlying items array
            Object old = e.setValue("new");
            assertEquals(expected.get(e.getKey()), old);
            assertEquals("new", jo.get(e.getKey()));
        }
    }

    @Test
    public void testEntrySetWithJsonStore() {
        JsonObject jo = newObject();
        jo.put("x", "X");
        jo.put("y", "Y");
        Set<Map.Entry<Object, Object>> entries = jo.entrySet();
        Map<Object, Object> copy = new HashMap<>();
        for (Map.Entry<Object, Object> e : entries) {
            copy.put(e.getKey(), e.getValue());
        }
        assertEquals(2, copy.size());
        assertEquals("X", copy.get("x"));
        assertEquals("Y", copy.get("y"));
    }

    /* ----------------------------------------------------------------------
     * asTwoArrays()
     * ---------------------------------------------------------------------- */
    @Test
    public void testAsTwoArraysConvertsJsonStore() {
        JsonObject jo = newObject();
        jo.put("k1", "v1");
        jo.put("k2", "v2");

        Map.Entry<Object[], Object[]> entry = jo.asTwoArrays();
        assertArrayEquals(new Object[] {"k1", "k2"}, entry.getKey());
        assertArrayEquals(new Object[] {"v1", "v2"}, entry.getValue());

        // After conversion internal arrays should be set and jsonStore cleared
        assertArrayEquals(new Object[] {"k1", "k2"}, jo.getKeys());
        assertArrayEquals(new Object[] {"v1", "v2"}, jo.getItems());
        assertTrue(jo.jsonStore.isEmpty());
    }

    @Test
    public void testAsTwoArraysWhenAlreadyArrays() {
        JsonObject jo = newObject();
        jo.setKeys(new Object[] {"a"});
        jo.setItems(new Object[] {1});
        Map.Entry<Object[], Object[]> entry = jo.asTwoArrays();
        assertArrayEquals(new Object[] {"a"}, entry.getKey());
        assertArrayEquals(new Object[] {1}, entry.getValue());
    }

    @Test
    public void testAsTwoArraysUnbalancedThrows() {
        JsonObject jo = newObject();
        jo.setKeys(new Object[] {"a"});
        // items left null
        try {
            jo.asTwoArrays();
            fail("Expected JsonIoException for unbalanced keys/items");
        } catch (JsonIoException ex) {
            assertEquals("@keys or @items cannot be empty if the other is not empty", ex.getMessage());
        }
    }

    @Test
    public void testAsTwoArraysMismatchedLengthsThrows() {
        JsonObject jo = newObject();
        jo.setKeys(new Object[] {"a", "b"});
        jo.setItems(new Object[] {1});
        try {
            jo.asTwoArrays();
            fail("Expected JsonIoException for mismatched array lengths");
        } catch (JsonIoException ex) {
            assertEquals("@keys and @items must be same length", ex.getMessage());
        }
    }

    /* ----------------------------------------------------------------------
     * rehashMaps()
     * ---------------------------------------------------------------------- */
    @Test
    public void testRehashMapsTransfersToJsonStoreAndTarget() {
        JsonObject jo = newObject();

        // Prepare keys/items
        jo.setKeys(new Object[] {"k1", "k2"});
        jo.setItems(new Object[] {"v1", "v2"});

        // Set a concrete target map
        Map<String, String> targetMap = new HashMap<>();
        jo.setTarget(targetMap);

        jo.rehashMaps();

        // jsonStore now contains the entries
        assertEquals("v1", jo.get("k1"));
        assertEquals("v2", jo.get("k2"));
        // target map also contains them
        assertEquals("v1", targetMap.get("k1"));
        assertEquals("v2", targetMap.get("k2"));
        // arrays cleared
        assertNull(jo.getKeys());
        assertNull(jo.getItems());
    }

    @Test
    public void testRehashMapsNoOpWhenArraysMissing() {
        JsonObject jo = newObject();
        jo.put("a", 1);
        // ensure no exception and jsonStore unchanged
        jo.rehashMaps();
        assertEquals(1, jo.size());
        assertEquals(1, jo.get("a"));
    }
}
