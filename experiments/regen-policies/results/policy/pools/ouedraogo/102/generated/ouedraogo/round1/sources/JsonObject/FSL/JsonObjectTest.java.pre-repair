package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonValue;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;

import java.lang.reflect.Type;
import java.util.*;

import static org.junit.Assert.*;

public class JsonObjectTest {

    // ----------------------------------------------------------------------
    // Helper methods
    // ----------------------------------------------------------------------
    private JsonObject newJsonObject() {
        return new JsonObject();
    }

    // ----------------------------------------------------------------------
    // toString()
    // ----------------------------------------------------------------------
    @Test
    public void testToStringContainsAllFields() {
        JsonObject jo = newJsonObject();
        jo.setId(123L);
        jo.setType(String.class);               // type name = java.lang.String
        jo.setTarget(new HashMap<>());           // target not null -> targetInfo = type name
        // line/col default to 0, size = 0
        String s = jo.toString();

        assertTrue(s.contains("id:123"));
        assertTrue(s.contains("type:java.lang.String"));
        assertTrue(s.contains("target:java.lang.String"));
        assertTrue(s.contains("line:0"));
        assertTrue(s.contains("col:0"));
        assertTrue(s.contains("size:0"));
    }

    // ----------------------------------------------------------------------
    // isMap()
    // ----------------------------------------------------------------------
    @Test
    public void testIsMapWhenTargetIsMap() {
        JsonObject jo = newJsonObject();
        jo.setTarget(new LinkedHashMap<>());
        assertTrue(jo.isMap());
    }

    @Test
    public void testIsMapWhenTargetIsNullButTypeIsMap() {
        JsonObject jo = newJsonObject();
        jo.setType(Map.class);
        assertTrue(jo.isMap());
    }

    @Test
    public void testIsMapIsFalseOtherwise() {
        JsonObject jo = newJsonObject();
        jo.setTarget(new ArrayList<>());
        assertFalse(jo.isMap());
    }

    // ----------------------------------------------------------------------
    // isCollection()
    // ----------------------------------------------------------------------
    @Test
    public void testIsCollectionWhenTargetIsCollection() {
        JsonObject jo = newJsonObject();
        jo.setTarget(new ArrayList<>());
        assertTrue(jo.isCollection());
    }

    @Test
    public void testIsCollectionWhenIsMapShouldBeFalse() {
        JsonObject jo = newJsonObject();
        jo.setTarget(new HashMap<>());
        assertFalse(jo.isCollection());
    }

    @Test
    public void testIsCollectionWhenItemsSetAndKeysNullAndRawTypeNotArray() {
        JsonObject jo = newJsonObject();
        jo.setItems(new Object[]{"a", "b"});
        jo.setType(List.class);
        // keys are null
        assertTrue(jo.isCollection());
    }

    @Test
    public void testIsCollectionFalseWhenItemsSetButRawTypeIsArray() {
        JsonObject jo = newJsonObject();
        jo.setItems(new Object[]{"a"});
        jo.setType(String[].class);
        assertFalse(jo.isCollection());
    }

    // ----------------------------------------------------------------------
    // isArray()
    // ----------------------------------------------------------------------
    @Test
    public void testIsArrayWhenTargetIsArray() {
        JsonObject jo = newJsonObject();
        jo.setTarget(new String[]{"x", "y"});
        assertTrue(jo.isArray());
    }

    @Test
    public void testIsArrayWhenTargetNullAndTypeIsArray() {
        JsonObject jo = newJsonObject();
        jo.setType(Integer[].class);
        assertTrue(jo.isArray());
    }

    @Test
    public void testIsArrayWhenItemsNotNullAndKeysNull() {
        JsonObject jo = newJsonObject();
        jo.setItems(new Object[]{"a", "b"});
        assertTrue(jo.isArray());
    }

    @Test
    public void testIsArrayFalseOtherwise() {
        JsonObject jo = newJsonObject();
        jo.setTarget(new HashMap<>());
        assertFalse(jo.isArray());
    }

    // ----------------------------------------------------------------------
    // setItems / setKeys validation
    // ----------------------------------------------------------------------
    @Test(expected = JsonIoException.class)
    public void testSetItemsNullThrows() {
        JsonObject jo = newJsonObject();
        jo.setItems(null);
    }

    @Test(expected = JsonIoException.class)
    public void testSetItemsNonArrayThrows() {
        JsonObject jo = newJsonObject();
        jo.setItems(new Object()); // not an array
    }

    @Test(expected = JsonIoException.class)
    public void testSetKeysNullThrows() {
        JsonObject jo = newJsonObject();
        jo.setKeys(null);
    }

    @Test(expected = JsonIoException.class)
    public void testSetKeysNonArrayThrows() {
        JsonObject jo = newJsonObject();
        jo.setKeys(new Object()); // not an array
    }

    // ----------------------------------------------------------------------
    // size() / getLength()
    // ----------------------------------------------------------------------
    @Test
    public void testSizeUsesItemsWhenPresent() {
        JsonObject jo = newJsonObject();
        jo.setItems(new Object[]{"a", "b", "c"});
        assertEquals(3, jo.size());
        assertEquals(3, jo.getLength()); // deprecated method
    }

    @Test
    public void testSizeUsesJsonStoreWhenItemsNull() {
        JsonObject jo = newJsonObject();
        jo.put("one", 1);
        jo.put("two", 2);
        assertEquals(2, jo.size());
    }

    // ----------------------------------------------------------------------
    // setValue / getValue / hasValue
    // ----------------------------------------------------------------------
    @Test
    public void testValueMethods() {
        JsonObject jo = newJsonObject();
        jo.setValue("myValue");
        assertEquals("myValue", jo.getValue());
        // hasValue true only when size()==1 and the only key is JsonValue.VALUE
        assertTrue(jo.hasValue());
        // add another entry -> hasValue becomes false
        jo.put("other", 99);
        assertFalse(jo.hasValue());
    }

    // ----------------------------------------------------------------------
    // hashCode caching and array handling
    // ----------------------------------------------------------------------
    @Test
    public void testHashCodeConsidersItemsAndKeys() {
        JsonObject jo = newJsonObject();
        jo.setItems(new Object[]{"x", "y"});
        jo.setKeys(new Object[]{"k1", "k2"});
        jo.put(JsonValue.VALUE, "val"); // add a map entry

        int first = jo.hashCode();
        int second = jo.hashCode(); // cached
        assertEquals(first, second);

        // modify items -> hash should change after next call
        jo.setItems(new Object[]{"x", "z"});
        int afterChange = jo.hashCode();
        assertNotEquals(first, afterChange);
    }

    // ----------------------------------------------------------------------
    // equals()
    // ----------------------------------------------------------------------
    @Test
    public void testEqualsSameContent() {
        JsonObject a = newJsonObject();
        JsonObject b = newJsonObject();

        Object[] keys = new Object[]{"k1", "k2"};
        Object[] items = new Object[]{"v1", "v2"};
        a.setKeys(keys.clone());
        a.setItems(items.clone());
        b.setKeys(keys.clone());
        b.setItems(items.clone());

        a.put("extra", 123);
        b.put("extra", 123);

        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void testEqualsDifferentItems() {
        JsonObject a = newJsonObject();
        JsonObject b = newJsonObject();

        a.setKeys(new Object[]{"k"});
        a.setItems(new Object[]{"v1"});
        b.setKeys(new Object[]{"k"});
        b.setItems(new Object[]{"v2"});

        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsDifferentKeys() {
        JsonObject a = newJsonObject();
        JsonObject b = newJsonObject();

        a.setKeys(new Object[]{"k1"});
        a.setItems(new Object[]{"v"});
        b.setKeys(new Object[]{"k2"});
        b.setItems(new Object[]{"v"});

        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsDifferentMapPortion() {
        JsonObject a = newJsonObject();
        JsonObject b = newJsonObject();

        a.put("a", 1);
        b.put("a", 2); // different value

        assertFalse(a.equals(b));
    }

    // ----------------------------------------------------------------------
    // containsKey / containsValue
    // ----------------------------------------------------------------------
    @Test
    public void testContainsKeyWithKeysArray() {
        JsonObject jo = newJsonObject();
        jo.setKeys(new Object[]{"alpha", "beta"});
        jo.setItems(new Object[]{1, 2});
        assertTrue(jo.containsKey("beta"));
        assertFalse(jo.containsKey("gamma"));
    }

    @Test
    public void testContainsKeyFallsBackToJsonStore() {
        JsonObject jo = newJsonObject();
        jo.put("realKey", 42);
        assertTrue(jo.containsKey("realKey"));
        assertFalse(jo.containsKey("missing"));
    }

    @Test
    public void testContainsValueWithItemsArray() {
        JsonObject jo = newJsonObject();
        jo.setKeys(new Object[]{"k1", "k2"});
        jo.setItems(new Object[]{"v1", "v2"});
        assertTrue(jo.containsValue("v2"));
        assertFalse(jo.containsValue("v3"));
    }

    @Test
    public void testContainsValueFallsBackToJsonStore() {
        JsonObject jo = newJsonObject();
        jo.put("k", "value");
        assertTrue(jo.containsValue("value"));
        assertFalse(jo.containsValue("none"));
    }

    // ----------------------------------------------------------------------
    // get() with arrays and with map
    // ----------------------------------------------------------------------
    @Test
    public void testGetFromArrays() {
        JsonObject jo = newJsonObject();
        jo.setKeys(new Object[]{"first", "second"});
        jo.setItems(new Object[]{10, 20});
        assertEquals(20, jo.get("second"));
        assertNull(jo.get("unknown"));
    }

    @Test
    public void testGetFromJsonStore() {
        JsonObject jo = newJsonObject();
        jo.put("key", "val");
        assertEquals("val", jo.get("key"));
    }

    // ----------------------------------------------------------------------
    // keySet, values, entrySet with arrays
    // ----------------------------------------------------------------------
    @Test
    public void testKeySetFromArrays() {
        JsonObject jo = newJsonObject();
        Object[] ks = new Object[]{"a", "b"};
        jo.setKeys(ks);
        jo.setItems(new Object[]{1, 2});
        Set<Object> ksSet = jo.keySet();
        assertEquals(new LinkedHashSet<>(Arrays.asList(ks)), ksSet);
    }

    @Test
    public void testValuesFromArrays() {
        JsonObject jo = newJsonObject();
        jo.setKeys(new Object[]{"k"});
        Object[] vals = new Object[]{"v"};
        jo.setItems(vals);
        Collection<Object> col = jo.values();
        assertTrue(col instanceof LinkedHashSet);
        assertEquals(new LinkedHashSet<>(Arrays.asList(vals)), new LinkedHashSet<>(col));
    }

    @Test
    public void testEntrySetFromArrays() {
        JsonObject jo = newJsonObject();
        Object[] ks = new Object[]{"k1", "k2"};
        Object[] vs = new Object[]{100, 200};
        jo.setKeys(ks);
        jo.setItems(vs);
        Set<Map.Entry<Object, Object>> entries = jo.entrySet();

        assertEquals(2, entries.size());
        for (Map.Entry<Object, Object> e : entries) {
            if (e.getKey().equals("k1")) {
                assertEquals(100, e.getValue());
                // test setValue updates the underlying items array
                e.setValue(150);
                assertEquals(150, jo.get("k1"));
            }
        }
    }

    // ----------------------------------------------------------------------
    // asTwoArrays conversion and validation
    // ----------------------------------------------------------------------
    @Test
    public void testAsTwoArraysConvertsJsonStoreToArrays() {
        JsonObject jo = newJsonObject();
        jo.put("x", 1);
        jo.put("y", 2);
        // Not a reference
        Map.Entry<Object[], Object[]> entry = jo.asTwoArrays();

        assertArrayEquals(new Object[]{"x", "y"}, entry.getKey());
        assertArrayEquals(new Object[]{1, 2}, entry.getValue());

        // After conversion jsonStore must be empty and keys/items set
        assertTrue(jo.getKeys().length == 2);
        assertTrue(jo.getItems().length == 2);
        assertTrue(jo.jsonStore.isEmpty());
    }

    @Test(expected = JsonIoException.class)
    public void testAsTwoArraysUnbalancedKeysItemsThrows() {
        JsonObject jo = newJsonObject();
        // Manually set only keys
        jo.setKeys(new Object[]{"onlyKey"});
        // items stays null -> should throw on next call
        jo.asTwoArrays();
    }

    @Test(expected = JsonIoException.class)
    public void testAsTwoArraysMismatchedLengthsThrows() {
        JsonObject jo = newJsonObject();
        jo.setKeys(new Object[]{"k1", "k2"});
        jo.setItems(new Object[]{"v1"}); // length 1 vs 2
        jo.asTwoArrays();
    }

    // ----------------------------------------------------------------------
    // rehashMaps
    // ----------------------------------------------------------------------
    @Test
    public void testRehashMapsTransfersToJsonStoreAndTarget() {
        JsonObject jo = newJsonObject();
        Object[] ks = new Object[]{"a", "b"};
        Object[] vs = new Object[]{10, 20};
        jo.setKeys(ks);
        jo.setItems(vs);

        Map<Object, Object> targetMap = new LinkedHashMap<>();
        jo.setTarget(targetMap);

        jo.rehashMaps();

        // Keys and items should be cleared
        assertNull(jo.getKeys());
        assertNull(jo.getItems());

        // jsonStore must contain transferred entries
        assertEquals(2, jo.size());
        assertEquals(10, jo.get("a"));
        assertEquals(20, jo.get("b"));

        // target map must also contain them
        assertEquals(10, targetMap.get("a"));
        assertEquals(20, targetMap.get("b"));
    }

    @Test
    public void testRehashMapsDoesNothingWhenArraysMissing() {
        JsonObject jo = newJsonObject();
        jo.put("x", 5);
        jo.rehashMaps(); // should not throw
        assertEquals(5, jo.get("x"));
    }

    // ----------------------------------------------------------------------
    // clear()
    // ----------------------------------------------------------------------
    @Test
    public void testClearResetsAllState() {
        JsonObject jo = newJsonObject();
        jo.setItems(new Object[]{"i"});
        jo.setKeys(new Object[]{"k"});
        jo.put("extra", "value");
        jo.setValue("val");
        jo.clear();

        assertTrue(jo.isEmpty());
        assertNull(jo.getItems());
        assertNull(jo.getKeys());
        assertNull(jo.getValue());
        assertTrue(jo.jsonStore.isEmpty());
    }

    // ----------------------------------------------------------------------
    // remove, put, putAll
    // ----------------------------------------------------------------------
    @Test
    public void testRemoveUpdatesHashAndStore() {
        JsonObject jo = newJsonObject();
        jo.put("a", 1);
        int before = jo.hashCode();
        jo.remove("a");
        int after = jo.hashCode();
        assertNotEquals(before, after);
        assertNull(jo.get("a"));
    }

    @Test
    public void testPutAndPutAll() {
        JsonObject jo = newJsonObject();
        jo.put("one", 1);
        assertEquals(1, jo.get("one"));

        Map<String, Integer> map = new HashMap<>();
        map.put("two", 2);
        map.put("three", 3);
        jo.putAll(map);

        assertEquals(2, jo.get("two"));
        assertEquals(3, jo.get("three"));
    }

    // ----------------------------------------------------------------------
    // Additional edge cases for hashCode with cyclic arrays (prevent infinite recursion)
    // ----------------------------------------------------------------------
    @Test
    public void testHashCodeHandlesSelfReferencingArrayGracefully() {
        JsonObject jo = newJsonObject();
        Object[] cyclic = new Object[1];
        cyclic[0] = cyclic; // self reference
        jo.setItems(cyclic);
        // Should not stack overflow
        int h = jo.hashCode();
        assertTrue(h != 0);
    }
}
