package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonValue;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;

import java.lang.reflect.Type;
import java.util.*;

import static org.junit.Assert.*;

public class JsonObjectTest {

    /* -------------------------------------------------------------
     *  1.  List of public methods (signatures) in JsonObject
     * -------------------------------------------------------------
     *
     *  public String toString()
     *  public boolean isMap()
     *  public boolean isCollection()
     *  public boolean isArray()
     *  public Object[] getItems()
     *  public void setItems(Object[] array)
     *  public Object[] getKeys()
     *  public int size()
     *  @Deprecated public int getLength()
     *  public void setValue(Object o)
     *  public Object getValue()
     *  public boolean hasValue()
     *  public int hashCode()
     *  public boolean equals(Object obj)
     *  public boolean isEmpty()
     *  public Object remove(Object key)
     *  public Object put(Object key, Object value)
     *  public void putAll(Map<?, ?> map)
     *  public void clear()
     *  public boolean containsKey(Object key)
     *  public boolean containsValue(Object value)
     *  public Object get(Object key)
     *  public Set<Object> keySet()
     *  public Collection<Object> values()
     *  public Set<Map.Entry<Object, Object>> entrySet()
     */

    /* -------------------------------------------------------------
     *  Helper – creates a fresh JsonObject with no internal state.
     * ------------------------------------------------------------- */
    private JsonObject newJsonObject() {
        JsonObject jo = new JsonObject();
        // initialise the JsonValue fields that affect behaviour
        jo.setId(123L);
        jo.setType(String.class); // any non‑null type
        return jo;
    }

    /* -------------------------------------------------------------
     *  Basic functional tests for each public method
     * ------------------------------------------------------------- */

    @Test
    public void testToStringContainsAllMetaInfo() {
        JsonObject jo = newJsonObject();
        jo.setTarget(new HashMap<>()); // target is a Map
        String s = jo.toString();
        assertTrue(s.contains("id:123"));
        assertTrue(s.contains("type:" + String.class.getTypeName()));
        assertTrue(s.contains("target:java.util.HashMap"));
        assertTrue(s.contains("size:0"));
    }

    @Test
    public void testIsMapWhenTargetIsMap() {
        JsonObject jo = newJsonObject();
        jo.setTarget(new TreeMap<>());
        assertTrue(jo.isMap());
    }

    @Test
    public void testIsMapWhenTypeIsMap() {
        JsonObject jo = newJsonObject();
        jo.setTarget(null);               // no concrete target
        jo.setType(Map.class);            // raw type is a Map
        assertTrue(jo.isMap());
    }

    @Test
    public void testIsCollectionWhenTargetIsCollection() {
        JsonObject jo = newJsonObject();
        jo.setTarget(new ArrayList<>());
        assertTrue(jo.isCollection());
    }

    @Test
    public void testIsCollectionWhenItemsPresentAndNoKeys() {
        JsonObject jo = newJsonObject();
        jo.setTarget(null);
        jo.setItems(new Object[] { "a", "b" });
        // keys == null, items != null => collection semantics (non‑array)
        assertTrue(jo.isCollection());
    }

    @Test
    public void testIsArrayWhenTargetIsArray() {
        JsonObject jo = newJsonObject();
        jo.setTarget(new int[] {1,2,3});
        assertTrue(jo.isArray());
    }

    @Test
    public void testIsArrayWhenItemsPresentAndNoKeys() {
        JsonObject jo = newJsonObject();
        jo.setTarget(null);
        jo.setItems(new Object[] { "x", "y" });
        // keys == null, items != null => array semantics
        assertTrue(jo.isArray());
    }

    @Test
    public void testGetSetItemsNormal() {
        JsonObject jo = newJsonObject();
        Object[] arr = new Object[] { "one", "two" };
        jo.setItems(arr);
        assertArrayEquals(arr, jo.getItems());
    }

    @Test(expected = JsonIoException.class)
    public void testSetItemsNullThrows() {
        JsonObject jo = newJsonObject();
        jo.setItems(null);
    }

    @Test(expected = JsonIoException.class)
    public void testSetItemsNonArrayThrows() {
        JsonObject jo = newJsonObject();
        jo.setItems((Object[]) (Object) "not-an-array");
    }

    @Test
    public void testGetSetKeysNormal() {
        JsonObject jo = newJsonObject();
        Object[] keys = new Object[] { "k1", "k2" };
        // setKeys is package‑private; use reflection to invoke it
        try {
            java.lang.reflect.Method m = JsonObject.class.getDeclaredMethod("setKeys", Object[].class);
            m.setAccessible(true);
            m.invoke(jo, (Object) keys);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
        assertArrayEquals(keys, jo.getKeys());
    }

    @Test(expected = JsonIoException.class)
    public void testSetKeysNullThrows() throws Exception {
        JsonObject jo = newJsonObject();
        java.lang.reflect.Method m = JsonObject.class.getDeclaredMethod("setKeys", Object[].class);
        m.setAccessible(true);
        m.invoke(jo, (Object) null);
    }

    @Test(expected = JsonIoException.class)
    public void testSetKeysNonArrayThrows() throws Exception {
        JsonObject jo = newJsonObject();
        java.lang.reflect.Method m = JsonObject.class.getDeclaredMethod("setKeys", Object[].class);
        m.setAccessible(true);
        m.invoke(jo, (Object) "not-an-array");
    }

    @Test
    public void testSizeWithItemsArray() {
        JsonObject jo = newJsonObject();
        jo.setItems(new Object[] { "a", "b", "c" });
        assertEquals(3, jo.size());
        assertEquals(3, jo.getLength()); // deprecated alias
    }

    @Test
    public void testSizeWithJsonStore() {
        JsonObject jo = newJsonObject();
        jo.put("x", 10);
        jo.put("y", 20);
        assertEquals(2, jo.size());
    }

    @Test
    public void testSetGetValueAndHasValue() {
        JsonObject jo = newJsonObject();
        jo.setValue("myValue");
        assertEquals("myValue", jo.getValue());
        // size() is 1 because only VALUE entry exists
        assertTrue(jo.hasValue());
    }

    @Test
    public void testHashCodeCachingAndInvalidation() {
        JsonObject jo = newJsonObject();
        jo.put("a", 1);
        int first = jo.hashCode();
        int second = jo.hashCode(); // cached
        assertEquals(first, second);

        jo.put("b", 2); // mutates -> hash cleared
        int afterChange = jo.hashCode();
        assertNotEquals(first, afterChange);
    }

    @Test
    public void testEqualsSameContent() {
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
    public void testEqualsDifferentContent() {
        JsonObject a = newJsonObject();
        JsonObject b = newJsonObject();

        a.put("k1", "v1");
        b.put("k1", "different");
        assertFalse(a.equals(b));
    }

    @Test
    public void testIsEmptyAndClear() {
        JsonObject jo = newJsonObject();
        assertTrue(jo.isEmpty());

        jo.put("foo", "bar");
        assertFalse(jo.isEmpty());

        jo.clear();
        assertTrue(jo.isEmpty());
    }

    @Test
    public void testRemoveAndPutAll() {
        JsonObject jo = newJsonObject();
        jo.put("a", 1);
        jo.put("b", 2);
        assertEquals(2, jo.size());

        Object removed = jo.remove("a");
        assertEquals(1, removed);
        assertNull(jo.get("a"));
        assertEquals(1, jo.size());

        Map<String,Integer> extra = new HashMap<>();
        extra.put("c", 3);
        extra.put("d", 4);
        jo.putAll(extra);
        assertEquals(3, jo.get("c"));
        assertEquals(4, jo.get("d"));
        assertEquals(3, jo.size()); // b, c, d
    }

    @Test
    public void testContainsKeyAndValueWithMapMode() {
        JsonObject jo = newJsonObject();
        jo.put("k", "v");
        assertTrue(jo.containsKey("k"));
        assertTrue(jo.containsValue("v"));
        assertFalse(jo.containsKey("missing"));
        assertFalse(jo.containsValue("missing"));
    }

    @Test
    public void testContainsKeyAndValueWithArrayMode() throws Exception {
        JsonObject jo = newJsonObject();
        // set keys & items via reflection
        Object[] keys = new Object[] { "k1", "k2" };
        Object[] items = new Object[] { "v1", "v2" };
        java.lang.reflect.Method setKeys = JsonObject.class.getDeclaredMethod("setKeys", Object[].class);
        java.lang.reflect.Method setItems = JsonObject.class.getDeclaredMethod("setItems", Object[].class);
        setKeys.setAccessible(true);
        setItems.setAccessible(true);
        setKeys.invoke(jo, (Object) keys);
        setItems.invoke(jo, (Object) items);

        assertTrue(jo.containsKey("k2"));
        assertFalse(jo.containsKey("no"));
        assertTrue(jo.containsValue("v1"));
        assertFalse(jo.containsValue("no"));
    }

    @Test
    public void testGetWithArrayMode() throws Exception {
        JsonObject jo = newJsonObject();
        Object[] keys = new Object[] { "alpha", "beta" };
        Object[] items = new Object[] { 10, 20 };
        java.lang.reflect.Method setKeys = JsonObject.class.getDeclaredMethod("setKeys", Object[].class);
        java.lang.reflect.Method setItems = JsonObject.class.getDeclaredMethod("setItems", Object[].class);
        setKeys.setAccessible(true);
        setItems.setAccessible(true);
        setKeys.invoke(jo, (Object) keys);
        setItems.invoke(jo, (Object) items);

        assertEquals(10, jo.get("alpha"));
        assertEquals(20, jo.get("beta"));
        assertNull(jo.get("gamma"));
    }

    @Test
    public void testKeySetValuesEntrySetInMapMode() {
        JsonObject jo = newJsonObject();
        jo.put("one", 1);
        jo.put("two", 2);

        Set<Object> ks = jo.keySet();
        assertTrue(ks.containsAll(Arrays.asList("one", "two")));
        Collection<Object> vals = jo.values();
        assertTrue(vals.containsAll(Arrays.asList(1, 2)));

        Set<Map.Entry<Object, Object>> entries = jo.entrySet();
        Map<Object, Object> mapFromEntries = new HashMap<>();
        for (Map.Entry<Object, Object> e : entries) {
            mapFromEntries.put(e.getKey(), e.getValue());
        }
        assertEquals(2, mapFromEntries.size());
        assertEquals(Integer.valueOf(1), mapFromEntries.get("one"));
        assertEquals(Integer.valueOf(2), mapFromEntries.get("two"));
    }

    @Test
    public void testKeySetValuesEntrySetInArrayMode() throws Exception {
        JsonObject jo = newJsonObject();
        Object[] keys = new Object[] { "kA", "kB" };
        Object[] items = new Object[] { "vA", "vB" };
        java.lang.reflect.Method setKeys = JsonObject.class.getDeclaredMethod("setKeys", Object[].class);
        java.lang.reflect.Method setItems = JsonObject.class.getDeclaredMethod("setItems", Object[].class);
        setKeys.setAccessible(true);
        setItems.setAccessible(true);
        setKeys.invoke(jo, (Object) keys);
        setItems.invoke(jo, (Object) items);

        Set<Object> ks = jo.keySet();
        assertEquals(new LinkedHashSet<>(Arrays.asList("kA", "kB")), ks);

        Collection<Object> vals = jo.values();
        assertEquals(new LinkedHashSet<>(Arrays.asList("vA", "vB")), new LinkedHashSet<>(vals));

        Set<Map.Entry<Object, Object>> entries = jo.entrySet();
        Iterator<Map.Entry<Object, Object>> it = entries.iterator();
        Map.Entry<Object, Object> e1 = it.next();
        assertEquals("kA", e1.getKey());
        assertEquals("vA", e1.getValue());

        Map.Entry<Object, Object> e2 = it.next();
        assertEquals("kB", e2.getKey());
        assertEquals("vB", e2.getValue());
    }

    /* -------------------------------------------------------------
     *  Tests for asTwoArrays() – normal conversion and edge cases
     * ------------------------------------------------------------- */

    @Test
    public void testAsTwoArraysConvertsMapToArrays() throws Exception {
        JsonObject jo = newJsonObject();
        jo.put("a", 1);
        jo.put("b", 2);

        // invoke the package‑private method via reflection
        java.lang.reflect.Method asTwoArrays = JsonObject.class.getDeclaredMethod("asTwoArrays");
        asTwoArrays.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map.Entry<Object[], Object[]> entry = (Map.Entry<Object[], Object[]>) asTwoArrays.invoke(jo);

        assertArrayEquals(new Object[] { "a", "b" }, entry.getKey());
        assertArrayEquals(new Object[] { 1, 2 }, entry.getValue());

        // after conversion internal jsonStore must be empty and keys/items set
        assertTrue(jo.getKeys().length == 2);
        assertTrue(jo.getItems().length == 2);
        assertTrue(jo.keySet().isEmpty()); // because jsonStore cleared
    }

    @Test(expected = JsonIoException.class)
    public void testAsTwoArraysUnbalancedKeysItemsThrows() throws Exception {
        JsonObject jo = newJsonObject();
        // set only items (keys remain null)
        java.lang.reflect.Method setItems = JsonObject.class.getDeclaredMethod("setItems", Object[].class);
        setItems.setAccessible(true);
        setItems.invoke(jo, (Object) new Object[] { "onlyItem" });

        java.lang.reflect.Method asTwoArrays = JsonObject.class.getDeclaredMethod("asTwoArrays");
        asTwoArrays.setAccessible(true);
        asTwoArrays.invoke(jo); // should throw
    }

    @Test(expected = JsonIoException.class)
    public void testAsTwoArraysMismatchedLengthsThrows() throws Exception {
        JsonObject jo = newJsonObject();
        // set both arrays with different lengths
        java.lang.reflect.Method setKeys = JsonObject.class.getDeclaredMethod("setKeys", Object[].class);
        java.lang.reflect.Method setItems = JsonObject.class.getDeclaredMethod("setItems", Object[].class);
        setKeys.setAccessible(true);
        setItems.setAccessible(true);
        setKeys.invoke(jo, (Object) new Object[] { "k1", "k2" });
        setItems.invoke(jo, (Object) new Object[] { "v1" });

        java.lang.reflect.Method asTwoArrays = JsonObject.class.getDeclaredMethod("asTwoArrays");
        asTwoArrays.setAccessible(true);
        asTwoArrays.invoke(jo); // should throw
    }

    @Test
    public void testAsTwoArraysWhenAlreadyArraysReturnsSameReference() throws Exception {
        JsonObject jo = newJsonObject();
        Object[] keys = new Object[] { "x", "y" };
        Object[] items = new Object[] { 100, 200 };
        java.lang.reflect.Method setKeys = JsonObject.class.getDeclaredMethod("setKeys", Object[].class);
        java.lang.reflect.Method setItems = JsonObject.class.getDeclaredMethod("setItems", Object[].class);
        setKeys.setAccessible(true);
        setItems.setAccessible(true);
        setKeys.invoke(jo, (Object) keys);
        setItems.invoke(jo, (Object) items);

        java.lang.reflect.Method asTwoArrays = JsonObject.class.getDeclaredMethod("asTwoArrays");
        asTwoArrays.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map.Entry<Object[], Object[]> entry = (Map.Entry<Object[], Object[]>) asTwoArrays.invoke(jo);

        assertSame(keys, entry.getKey());
        assertSame(items, entry.getValue());
    }

    /* -------------------------------------------------------------
     *  Tests for rehashMaps()
     * ------------------------------------------------------------- */

    @Test
    public void testRehashMapsTransfersToJsonStoreAndTarget() throws Exception {
        JsonObject jo = newJsonObject();

        // Prepare keys/items arrays
        Object[] keys = new Object[] { "k1", "k2" };
        Object[] items = new Object[] { "v1", "v2" };
        java.lang.reflect.Method setKeys = JsonObject.class.getDeclaredMethod("setKeys", Object[].class);
        java.lang.reflect.Method setItems = JsonObject.class.getDeclaredMethod("setItems", Object[].class);
        setKeys.setAccessible(true);
        setItems.setAccessible(true);
        setKeys.invoke(jo, (Object) keys);
        setItems.invoke(jo, (Object) items);

        // also set a real target map to verify it receives the entries
        Map<String, String> targetMap = new HashMap<>();
        jo.setTarget(targetMap);

        // invoke rehashMaps()
        java.lang.reflect.Method rehash = JsonObject.class.getDeclaredMethod("rehashMaps");
        rehash.setAccessible(true);
        rehash.invoke(jo);

        // arrays must be cleared
        assertNull(jo.getKeys());
        assertNull(jo.getItems());

        // jsonStore must now contain the entries
        assertEquals("v1", jo.get("k1"));
        assertEquals("v2", jo.get("k2"));

        // target map must also contain them
        assertEquals("v1", targetMap.get("k1"));
        assertEquals("v2", targetMap.get("k2"));
    }

    @Test
    public void testRehashMapsNoOpWhenNoArrays() throws Exception {
        JsonObject jo = newJsonObject();
        jo.put("only", "store");
        java.lang.reflect.Method rehash = JsonObject.class.getDeclaredMethod("rehashMaps");
        rehash.setAccessible(true);
        rehash.invoke(jo); // should not throw or change anything
        assertEquals("store", jo.get("only"));
    }
}
