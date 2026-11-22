package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Type;
import java.util.*;

public class JsonObjectTest {

    /* ------------------------------------------------------------------------
     * Helper methods
     * --------------------------------------------------------------------- */
    private JsonObject createWithMapEntries(Object... keyValues) {
        JsonObject jo = new JsonObject();
        for (int i = 0; i < keyValues.length; i += 2) {
            jo.put(keyValues[i], keyValues[i + 1]);
        }
        return jo;
    }

    /* ------------------------------------------------------------------------
     * 1. toString()
     * --------------------------------------------------------------------- */
    @Test
    public void testToStringBasic() {
        JsonObject jo = new JsonObject();
        jo.setId(123L);
        jo.setType(String.class);
        jo.setTarget(new HashMap<>());
        String s = jo.toString();
        assertThat(s, containsString("JsonObject"));
        assertThat(s, containsString("id:123"));
        assertThat(s, containsString("type:java.lang.String"));
        assertThat(s, containsString("target:java.lang.String"));
        assertThat(s, containsString("size:0"));
    }

    /* ------------------------------------------------------------------------
     * 2. isMap()
     * --------------------------------------------------------------------- */
    @Test
    public void testIsMapWhenTargetIsMap() {
        JsonObject jo = new JsonObject();
        jo.setTarget(new LinkedHashMap<>());
        assertTrue(jo.isMap());
    }

    @Test
    public void testIsMapWhenTargetIsNotMapButTypeIsMap() {
        JsonObject jo = new JsonObject();
        jo.setType(Map.class);
        assertTrue(jo.isMap());
    }

    @Test
    public void testIsMapFalse() {
        JsonObject jo = new JsonObject();
        jo.setTarget(new ArrayList<>());
        assertFalse(jo.isMap());
    }

    /* ------------------------------------------------------------------------
     * 3. isCollection()
     * --------------------------------------------------------------------- */
    @Test
    public void testIsCollectionWhenTargetIsCollection() {
        JsonObject jo = new JsonObject();
        jo.setTarget(new ArrayList<>());
        assertTrue(jo.isCollection());
    }

    @Test
    public void testIsCollectionWhenTargetIsMap() {
        JsonObject jo = new JsonObject();
        jo.setTarget(new HashMap<>());
        assertFalse(jo.isCollection());
    }

    @Test
    public void testIsCollectionWhenItemsPresentAndKeysNull() {
        JsonObject jo = new JsonObject();
        jo.setItems(new Object[] { "a", "b" });
        // No keys -> should be considered a collection if raw type is not an array
        jo.setType(List.class);
        assertTrue(jo.isCollection());
    }

    @Test
    public void testIsCollectionFalseWhenArrayType() {
        JsonObject jo = new JsonObject();
        jo.setItems(new Object[] { "a", "b" });
        jo.setType(String[].class);
        assertFalse(jo.isCollection());
    }

    /* ------------------------------------------------------------------------
     * 4. isArray()
     * --------------------------------------------------------------------- */
    @Test
    public void testIsArrayWhenTargetIsArray() {
        JsonObject jo = new JsonObject();
        jo.setTarget(new int[] {1,2,3});
        assertTrue(jo.isArray());
    }

    @Test
    public void testIsArrayWhenTargetIsNullAndTypeIsArray() {
        JsonObject jo = new JsonObject();
        jo.setType(String[].class);
        assertTrue(jo.isArray());
    }

    @Test
    public void testIsArrayWhenItemsPresentAndKeysNull() {
        JsonObject jo = new JsonObject();
        jo.setItems(new Object[] {"x"});
        assertTrue(jo.isArray());
    }

    @Test
    public void testIsArrayFalseOtherwise() {
        JsonObject jo = new JsonObject();
        jo.setTarget(new HashMap<>());
        assertFalse(jo.isArray());
    }

    /* ------------------------------------------------------------------------
     * 5. getItems / setItems
     * --------------------------------------------------------------------- */
    @Test
    public void testSetAndGetItems() {
        JsonObject jo = new JsonObject();
        Object[] arr = new Object[] { "one", "two" };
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

    /* ------------------------------------------------------------------------
     * 6. getKeys / setKeys (package‑private)
     * --------------------------------------------------------------------- */
    @Test
    public void testSetAndGetKeys() {
        JsonObject jo = new JsonObject();
        Object[] ks = new Object[] { "k1", "k2" };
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
        jo.setKeys("not an array");
    }

    /* ------------------------------------------------------------------------
     * 7. size() and getLength()
     * --------------------------------------------------------------------- */
    @Test
    public void testSizeWithItems() {
        JsonObject jo = new JsonObject();
        jo.setItems(new Object[] {1,2,3,4});
        assertEquals(4, jo.size());
        assertEquals(4, jo.getLength());
    }

    @Test
    public void testSizeWithMapStore() {
        JsonObject jo = createWithMapEntries("a", 1, "b", 2);
        assertEquals(2, jo.size());
    }

    /* ------------------------------------------------------------------------
     * 8. setValue / getValue / hasValue
     * --------------------------------------------------------------------- */
    @Test
    public void testValueMethods() {
        JsonObject jo = new JsonObject();
        jo.setValue("myValue");
        assertEquals("myValue", jo.getValue());
        assertTrue(jo.hasValue());
    }

    @Test
    public void testHasValueFalseWhenOtherEntries() {
        JsonObject jo = createWithMapEntries("x", 10);
        assertFalse(jo.hasValue());
    }

    /* ------------------------------------------------------------------------
     * 9. hashCode() – caching and mutation
     * --------------------------------------------------------------------- */
    @Test
    public void testHashCodeCaching() {
        JsonObject jo = createWithMapEntries("a", 1);
        int first = jo.hashCode();
        int second = jo.hashCode(); // should be cached, same value
        assertEquals(first, second);

        // mutate underlying map – hash must be recomputed
        jo.put("b", 2);
        int afterMutation = jo.hashCode();
        assertNotEquals(first, afterMutation);
    }

    @Test
    public void testHashCodeWithArrays() {
        JsonObject jo = new JsonObject();
        jo.setKeys(new Object[] {"k"});
        jo.setItems(new Object[] {"v"});
        int h = jo.hashCode();
        // Ensure no exception and deterministic value
        assertTrue(h != 0);
    }

    /* ------------------------------------------------------------------------
     * 10. equals()
     * --------------------------------------------------------------------- */
    @Test
    public void testEqualsSameInstance() {
        JsonObject jo = new JsonObject();
        assertTrue(jo.equals(jo));
    }

    @Test
    public void testEqualsDifferentClass() {
        JsonObject jo = new JsonObject();
        assertFalse(jo.equals("string"));
    }

    @Test
    public void testEqualsWithSameContent() {
        JsonObject a = createWithMapEntries("k1", "v1", "k2", "v2");
        JsonObject b = createWithMapEntries("k1", "v1", "k2", "v2");
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void testEqualsWithDifferentItemsArray() {
        JsonObject a = new JsonObject();
        a.setItems(new Object[] {"x"});
        JsonObject b = new JsonObject();
        b.setItems(new Object[] {"y"});
        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsWithDifferentKeysArray() {
        JsonObject a = new JsonObject();
        a.setKeys(new Object[] {"k"});
        a.setItems(new Object[] {"v"});
        JsonObject b = new JsonObject();
        b.setKeys(new Object[] {"k2"});
        b.setItems(new Object[] {"v"});
        assertFalse(a.equals(b));
    }

    /* ------------------------------------------------------------------------
     * 11. isEmpty()
     * --------------------------------------------------------------------- */
    @Test
    public void testIsEmptyTrue() {
        JsonObject jo = new JsonObject();
        assertTrue(jo.isEmpty());
    }

    @Test
    public void testIsEmptyFalse() {
        JsonObject jo = createWithMapEntries("x", 1);
        assertFalse(jo.isEmpty());
    }

    /* ------------------------------------------------------------------------
     * 12. put / get / remove
     * --------------------------------------------------------------------- */
    @Test
    public void testPutGetRemove() {
        JsonObject jo = new JsonObject();
        jo.put("alpha", 100);
        assertEquals(100, jo.get("alpha"));
        Object old = jo.remove("alpha");
        assertEquals(100, old);
        assertNull(jo.get("alpha"));
    }

    /* ------------------------------------------------------------------------
     * 13. putAll()
     * --------------------------------------------------------------------- */
    @Test
    public void testPutAll() {
        JsonObject jo = new JsonObject();
        Map<String,Integer> src = new HashMap<>();
        src.put("one", 1);
        src.put("two", 2);
        jo.putAll(src);
        assertEquals(2, jo.size());
        assertEquals(Integer.valueOf(1), jo.get("one"));
        assertEquals(Integer.valueOf(2), jo.get("two"));
    }

    /* ------------------------------------------------------------------------
     * 14. clear()
     * --------------------------------------------------------------------- */
    @Test
    public void testClearResetsState() {
        JsonObject jo = new JsonObject();
        jo.put("k", "v");
        jo.setItems(new Object[] {"i"});
        jo.setKeys(new Object[] {"k2"});
        jo.clear();

        assertTrue(jo.isEmpty());
        assertNull(jo.getItems());
        assertNull(jo.getKeys());
    }

    /* ------------------------------------------------------------------------
     * 15. containsKey / containsValue (array‑backed)
     * --------------------------------------------------------------------- */
    @Test
    public void testContainsKeyWithKeysArray() {
        JsonObject jo = new JsonObject();
        jo.setKeys(new Object[] {"a", "b"});
        jo.setItems(new Object[] {1, 2});
        assertTrue(jo.containsKey("b"));
        assertFalse(jo.containsKey("c"));
    }

    @Test
    public void testContainsValueWithItemsArray() {
        JsonObject jo = new JsonObject();
        jo.setItems(new Object[] {"x", "y"});
        jo.setKeys(new Object[] {"k1", "k2"});
        assertTrue(jo.containsValue("y"));
        assertFalse(jo.containsValue("z"));
    }

    /* ------------------------------------------------------------------------
     * 16. get(Object) with arrays
     * --------------------------------------------------------------------- */
    @Test
    public void testGetWithArrayBacking() {
        JsonObject jo = new JsonObject();
        jo.setKeys(new Object[] {"first", "second"});
        jo.setItems(new Object[] {10, 20});
        assertEquals(20, jo.get("second"));
        assertNull(jo.get("missing"));
    }

    /* ------------------------------------------------------------------------
     * 17. keySet / values / entrySet when arrays are present
     * --------------------------------------------------------------------- */
    @Test
    public void testKeySetValuesEntrySetWithArrays() {
        JsonObject jo = new JsonObject();
        jo.setKeys(new Object[] {"k1", "k2"});
        jo.setItems(new Object[] {"v1", "v2"});

        Set<Object> ks = jo.keySet();
        assertThat(ks, containsInAnyOrder("k1", "k2"));

        Collection<Object> vals = jo.values();
        assertThat(vals, containsInAnyOrder("v1", "v2"));

        Set<Map.Entry<Object, Object>> entries = jo.entrySet();
        Map<Object,Object> mapFromEntries = new HashMap<>();
        for (Map.Entry<Object,Object> e : entries) {
            mapFromEntries.put(e.getKey(), e.getValue());
        }
        assertEquals("v1", mapFromEntries.get("k1"));
        assertEquals("v2", mapFromEntries.get("k2"));
    }

    /* ------------------------------------------------------------------------
     * 18. asTwoArrays() – normal conversion
     * --------------------------------------------------------------------- */
    @Test
    public void testAsTwoArraysConvertsStoreToArrays() {
        JsonObject jo = new JsonObject();
        jo.put("a", 1);
        jo.put("b", 2);
        // Ensure not a reference
        assertFalse(jo.isReference());

        Map.Entry<Object[], Object[]> entry = jo.asTwoArrays();
        assertArrayEquals(new Object[] {"a", "b"}, entry.getKey());
        assertArrayEquals(new Object[] {1, 2}, entry.getValue());

        // After conversion the internal store should be empty and keys/items set
        assertNull(jo.get("a"));
        assertArrayEquals(entry.getKey(), jo.getKeys());
        assertArrayEquals(entry.getValue(), jo.getItems());
    }

    @Test(expected = JsonIoException.class)
    public void testAsTwoArraysUnbalancedKeysThrows() {
        JsonObject jo = new JsonObject();
        // Directly set only one side via package‑private setter
        jo.setKeys(new Object[] {"k"});
        // items remain null -> illegal state
        jo.asTwoArrays();
    }

    @Test(expected = JsonIoException.class)
    public void testAsTwoArraysMismatchedLengthsThrows() {
        JsonObject jo = new JsonObject();
        jo.setKeys(new Object[] {"k1", "k2"});
        jo.setItems(new Object[] {"v1"});
        jo.asTwoArrays();
    }

    /* ------------------------------------------------------------------------
     * 19. rehashMaps()
     * --------------------------------------------------------------------- */
    @Test
    public void testRehashMapsTransfersToTargetAndStore() {
        JsonObject jo = new JsonObject();
        jo.setKeys(new Object[] {"k1", "k2"});
        jo.setItems(new Object[] {"v1", "v2"});

        Map<String,String> target = new LinkedHashMap<>();
        jo.setTarget(target);

        jo.rehashMaps();

        // After rehash, keys/items should be cleared
        assertNull(jo.getKeys());
        assertNull(jo.getItems());

        // jsonStore (visible via public API) should contain the entries
        assertEquals("v1", jo.get("k1"));
        assertEquals("v2", jo.get("k2"));

        // target map should also have the entries
        assertEquals("v1", target.get("k1"));
        assertEquals("v2", target.get("k2"));
    }

    @Test
    public void testRehashMapsNoOpWhenArraysMissing() {
        JsonObject jo = new JsonObject();
        jo.put("x", 10);
        jo.rehashMaps(); // should do nothing and not throw
        assertEquals(10, jo.get("x"));
    }
}
