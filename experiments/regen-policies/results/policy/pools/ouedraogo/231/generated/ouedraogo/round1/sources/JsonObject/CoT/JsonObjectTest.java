package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonValue;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;

import java.lang.reflect.Type;
import java.util.*;

import static org.junit.Assert.*;

public class JsonObjectTest {

    /* ----------------------------------------------------------------------
     *  List of public methods (extracted from JsonObject)
     * ---------------------------------------------------------------------- */
    // public String toString()
    // public boolean isMap()
    // public boolean isCollection()
    // public boolean isArray()
    // public Object[] getItems()
    // public void setItems(Object[] array)
    // public Object[] getKeys()
    // public String getTypeString()
    // public int size()
    // @Deprecated public int getLength()
    // public void setValue(Object o)
    // public Object getValue()
    // public boolean hasValue()
    // public int hashCode()
    // public boolean equals(Object obj)
    // public boolean isEmpty()
    // public Object remove(Object key)
    // public Object put(Object key, Object value)
    // public void putAll(Map<?, ?> map)
    // public void clear()
    // public boolean containsKey(Object key)
    // public boolean containsValue(Object value)
    // public Object get(Object key)
    // public Set<Object> keySet()
    // public Collection<Object> values()
    // public Set<Entry<Object, Object>> entrySet()

    /* ----------------------------------------------------------------------
     *  Helper to create a fresh JsonObject with minimal initialization
     * ---------------------------------------------------------------------- */
    private JsonObject newJsonObject() {
        JsonObject jo = new JsonObject();
        // set a deterministic id so that toString can be verified
        jo.setId(123L);
        return jo;
    }

    /* ----------------------------------------------------------------------
     *  Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testToStringContainsIdAndTypeInfo() {
        JsonObject jo = newJsonObject();
        jo.setTypeString("MyType");
        jo.setTarget("targetObject");
        String s = jo.toString();
        assertTrue(s.contains("id:123"));
        assertTrue(s.contains("type:MyType"));
        assertTrue(s.contains("target:MyType"));
    }

    @Test
    public void testIsMapWithTargetMap() {
        JsonObject jo = newJsonObject();
        Map<String, String> map = new HashMap<>();
        jo.setTarget(map);
        assertTrue(jo.isMap());
    }

    @Test
    public void testIsMapWithDeclaredType() {
        JsonObject jo = newJsonObject();
        jo.setTarget(null);
        jo.setType(Map.class);
        assertTrue(jo.isMap());
    }

    @Test
    public void testIsCollectionWithTargetCollection() {
        JsonObject jo = newJsonObject();
        List<String> list = new ArrayList<>();
        jo.setTarget(list);
        assertTrue(jo.isCollection());
    }

    @Test
    public void testIsCollectionWithItemsArrayAndNoKeys() {
        JsonObject jo = newJsonObject();
        jo.setItems(new Object[] { "a", "b" });
        // keys stay null
        assertTrue(jo.isCollection());
    }

    @Test
    public void testIsArrayWhenTargetIsArray() {
        JsonObject jo = newJsonObject();
        String[] arr = new String[] { "x", "y" };
        jo.setTarget(arr);
        assertTrue(jo.isArray());
    }

    @Test
    public void testIsArrayWhenTargetNullButTypeIsArray() {
        JsonObject jo = newJsonObject();
        jo.setTarget(null);
        jo.setType(String[].class);
        assertTrue(jo.isArray());
    }

    @Test
    public void testIsArrayWhenItemsPresentAndKeysNull() {
        JsonObject jo = newJsonObject();
        jo.setItems(new Object[] {1,2,3});
        // keys still null
        assertTrue(jo.isArray());
    }

    @Test
    public void testSetItemsAndGetItems() {
        JsonObject jo = newJsonObject();
        Object[] data = new Object[] { "one", 2, true };
        jo.setItems(data);
        assertArrayEquals(data, jo.getItems());
    }

    @Test(expected = JsonIoException.class)
    public void testSetItemsNullThrows() {
        JsonObject jo = newJsonObject();
        jo.setItems(null);
    }

    @Test
    public void testGetKeysAndSetKeys() {
        JsonObject jo = newJsonObject();
        Object[] ks = new Object[] { "k1", "k2" };
        jo.setKeys(ks);
        assertArrayEquals(ks, jo.getKeys());
    }

    @Test(expected = JsonIoException.class)
    public void testSetKeysNullThrows() {
        JsonObject jo = newJsonObject();
        jo.setKeys(null);
    }

    @Test
    public void testGetTypeString() {
        JsonObject jo = newJsonObject();
        jo.setTypeString("custom.Type");
        assertEquals("custom.Type", jo.getTypeString());
    }

    @Test
    public void testSizeWithItemsArray() {
        JsonObject jo = newJsonObject();
        jo.setItems(new Object[] { "a", "b", "c" });
        assertEquals(3, jo.size());
    }

    @Test
    public void testSizeWithJsonStore() {
        JsonObject jo = newJsonObject();
        jo.put("one", 1);
        jo.put("two", 2);
        assertEquals(2, jo.size());
    }

    @Test
    public void testGetLengthDeprecated() {
        JsonObject jo = newJsonObject();
        jo.put("x", 10);
        assertEquals(jo.size(), jo.getLength());
    }

    @Test
    public void testSetGetValueAndHasValue() {
        JsonObject jo = newJsonObject();
        jo.setValue("value");
        assertEquals("value", jo.getValue());
        assertTrue(jo.hasValue());
    }

    @Test
    public void testHashCodeCaching() {
        JsonObject jo = newJsonObject();
        jo.put("a", 1);
        int first = jo.hashCode();
        // add another entry – hash should change
        jo.put("b", 2);
        int second = jo.hashCode();
        assertNotEquals(first, second);
        // calling again should return cached value (same as second)
        int third = jo.hashCode();
        assertEquals(second, third);
    }

    @Test
    public void testEqualsSelfAndNullAndOtherClass() {
        JsonObject jo = newJsonObject();
        assertTrue(jo.equals(jo));
        assertFalse(jo.equals(null));
        assertFalse(jo.equals("some string"));
    }

    @Test
    public void testEqualsWithSameContent() {
        JsonObject a = newJsonObject();
        JsonObject b = newJsonObject();

        a.put("k1", "v1");
        a.put("k2", "v2");

        b.put("k1", "v1");
        b.put("k2", "v2");

        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void testEqualsWithDifferentItemsArray() {
        JsonObject a = newJsonObject();
        JsonObject b = newJsonObject();

        a.setItems(new Object[] { "x", "y" });
        a.setKeys(new Object[] { "k1", "k2" });

        b.setItems(new Object[] { "x", "different" });
        b.setKeys(new Object[] { "k1", "k2" });

        assertFalse(a.equals(b));
    }

    @Test
    public void testIsEmpty() {
        JsonObject jo = newJsonObject();
        assertTrue(jo.isEmpty());
        jo.put("a", 1);
        assertFalse(jo.isEmpty());
    }

    @Test
    public void testPutRemoveAndClear() {
        JsonObject jo = newJsonObject();
        jo.put("one", 1);
        assertEquals(1, jo.get("one"));
        Object removed = jo.remove("one");
        assertEquals(1, removed);
        assertNull(jo.get("one"));
        jo.put("x", 10);
        jo.clear();
        assertTrue(jo.isEmpty());
        assertTrue(jo.getItems() == null && jo.getKeys() == null);
    }

    @Test
    public void testContainsKeyWithKeysArray() {
        JsonObject jo = newJsonObject();
        jo.setKeys(new Object[] { "a", "b" });
        jo.setItems(new Object[] { 1, 2 });
        assertTrue(jo.containsKey("a"));
        assertFalse(jo.containsKey("c"));
    }

    @Test
    public void testContainsValueWithItemsArray() {
        JsonObject jo = newJsonObject();
        jo.setItems(new Object[] { "val1", "val2" });
        assertTrue(jo.containsValue("val2"));
        assertFalse(jo.containsValue("missing"));
    }

    @Test
    public void testGetWithKeysAndItems() {
        JsonObject jo = newJsonObject();
        jo.setKeys(new Object[] { "key1", "key2" });
        jo.setItems(new Object[] { "v1", "v2" });
        assertEquals("v2", jo.get("key2"));
        assertNull(jo.get("unknown"));
    }

    @Test
    public void testKeySetWithKeysArray() {
        JsonObject jo = newJsonObject();
        Object[] ks = new Object[] { "k1", "k2", "k3" };
        jo.setKeys(ks);
        Set<Object> set = jo.keySet();
        assertEquals(new LinkedHashSet<>(Arrays.asList(ks)), set);
    }

    @Test
    public void testValuesWithItemsArray() {
        JsonObject jo = newJsonObject();
        Object[] vals = new Object[] { "v1", "v2" };
        jo.setItems(vals);
        Collection<Object> col = jo.values();
        assertTrue(col.containsAll(Arrays.asList(vals)));
        assertEquals(2, col.size());
    }

    @Test
    public void testEntrySetWithKeysItems() {
        JsonObject jo = newJsonObject();
        Object[] ks = new Object[] { "k1", "k2" };
        Object[] vs = new Object[] { 10, 20 };
        jo.setKeys(ks);
        jo.setItems(vs);
        Set<Map.Entry<Object, Object>> entries = jo.entrySet();

        Map<Object, Object> expected = new LinkedHashMap<>();
        expected.put("k1", 10);
        expected.put("k2", 20);

        assertEquals(expected.size(), entries.size());
        for (Map.Entry<Object, Object> e : entries) {
            assertTrue(expected.containsKey(e.getKey()));
            assertEquals(expected.get(e.getKey()), e.getValue());
        }
    }

    /* ----------------------------------------------------------------------
     *  Tests for asTwoArrays() edge cases (package‑private – accessible from same package)
     * ---------------------------------------------------------------------- */

    @Test
    public void testAsTwoArraysConversionFromJsonStore() {
        JsonObject jo = newJsonObject();
        jo.put("a", 1);
        jo.put("b", 2);

        // Ensure keys/items are null before conversion
        assertNull(jo.getKeys());
        assertNull(jo.getItems());

        Map.Entry<Object[], Object[]> entry = jo.asTwoArrays();

        // Verify returned arrays
        Object[] keys = entry.getKey();
        Object[] values = entry.getValue();

        assertArrayEquals(new Object[] { "a", "b" }, keys);
        assertArrayEquals(new Object[] { 1, 2 }, values);

        // After conversion jsonStore must be empty, keys/items populated
        assertTrue(jo.jsonStore.isEmpty());
        assertArrayEquals(keys, jo.getKeys());
        assertArrayEquals(values, jo.getItems());
    }

    @Test(expected = JsonIoException.class)
    public void testAsTwoArraysUnbalancedKeysThrows() {
        JsonObject jo = newJsonObject();
        jo.setKeys(new Object[] { "k1" });
        // items left null -> unbalanced
        jo.asTwoArrays();
    }

    @Test(expected = JsonIoException.class)
    public void testAsTwoArraysUnbalancedItemsThrows() {
        JsonObject jo = newJsonObject();
        jo.setItems(new Object[] { "v1" });
        // keys left null -> unbalanced
        jo.asTwoArrays();
    }

    @Test(expected = JsonIoException.class)
    public void testAsTwoArraysLengthMismatchThrows() {
        JsonObject jo = newJsonObject();
        jo.setKeys(new Object[] { "k1", "k2" });
        jo.setItems(new Object[] { "v1" }); // different length
        jo.asTwoArrays();
    }

    @Test
    public void testAsTwoArraysWhenAlreadySetReturnsSameArrays() {
        JsonObject jo = newJsonObject();
        Object[] ks = new Object[] { "x" };
        Object[] vs = new Object[] { "y" };
        jo.setKeys(ks);
        jo.setItems(vs);
        Map.Entry<Object[], Object[]> entry = jo.asTwoArrays();
        assertSame(ks, entry.getKey());
        assertSame(vs, entry.getValue());
    }

    /* ----------------------------------------------------------------------
     *  Tests for rehashMaps()
     * ---------------------------------------------------------------------- */

    @Test
    public void testRehashMapsTransfersToJsonStoreAndTarget() {
        JsonObject jo = newJsonObject();
        Object[] ks = new Object[] { "k1", "k2" };
        Object[] vs = new Object[] { "v1", "v2" };
        jo.setKeys(ks);
        jo.setItems(vs);

        Map<String, String> targetMap = new LinkedHashMap<>();
        jo.setTarget(targetMap); // set the underlying target map

        jo.rehashMaps();

        // jsonStore should now contain the entries
        assertEquals("v1", jo.getValue()); // not relevant; just check store via get()
        assertEquals("v1", jo.get("k1"));
        assertEquals("v2", jo.get("k2"));
        assertTrue(jo.jsonStore.isEmpty() == false); // internal store holds entries

        // target map must also contain them
        assertEquals("v1", targetMap.get("k1"));
        assertEquals("v2", targetMap.get("k2"));

        // keys and items arrays must be cleared
        assertNull(jo.getKeys());
        assertNull(jo.getItems());
    }

    @Test
    public void testRehashMapsNoOpWhenArraysMissing() {
        JsonObject jo = newJsonObject();
        // No keys/items set – should simply return without exception
        jo.rehashMaps();
        // Ensure internal state unchanged
        assertTrue(jo.isEmpty());
    }
}
