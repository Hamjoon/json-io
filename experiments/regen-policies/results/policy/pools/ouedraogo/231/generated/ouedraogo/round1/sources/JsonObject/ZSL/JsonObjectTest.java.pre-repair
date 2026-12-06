package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Type;
import java.util.*;

public class JsonObjectTest {

    /* ------------------------------------------------------------
     * Helper methods
     * ------------------------------------------------------------ */
    private JsonObject createEmptyJsonObject() {
        return new JsonObject();
    }

    private JsonObject createWithTarget(Object target) {
        JsonObject jo = new JsonObject();
        jo.setTarget(target);
        return jo;
    }

    /* ------------------------------------------------------------
     * Basic object contract tests
     * ------------------------------------------------------------ */

    @Test
    public void testToStringContainsCoreInformation() {
        JsonObject jo = new JsonObject();
        jo.setId(123L);
        jo.setTypeString("my.Type");
        jo.setTarget("dummy");
        // size is 0 because no entries yet
        String s = jo.toString();
        assertThat(s, startsWith("JsonObject"));
        assertThat(s, containsString("id:123"));
        assertThat(s, containsString("type:my.Type"));
        assertThat(s, containsString("target:my.Type"));
        assertThat(s, containsString("size:0"));
    }

    @Test
    public void testIsMapAndIsCollectionAndIsArrayWithVariousStates() {
        JsonObject jo = new JsonObject();

        // No target, no type – none of the predicates are true
        assertFalse(jo.isMap());
        assertFalse(jo.isCollection());
        assertFalse(jo.isArray());

        // Set a Map target – isMap true, others false
        Map<String, Integer> map = new LinkedHashMap<>();
        jo.setTarget(map);
        assertTrue(jo.isMap());
        assertFalse(jo.isCollection());
        assertFalse(jo.isArray());

        // Reset and set a Collection target – isCollection true
        jo = new JsonObject();
        jo.setTarget(new ArrayList<>());
        assertFalse(jo.isMap());
        assertTrue(jo.isCollection());
        assertFalse(jo.isArray());

        // Reset and set items array (no keys) – becomes a collection if raw type is not array
        jo = new JsonObject();
        jo.setItems(new Object[]{"a", "b"});
        assertFalse(jo.isMap());
        assertTrue(jo.isCollection());
        assertFalse(jo.isArray());

        // Reset and set items array with a type that is an array – isArray true
        jo = new JsonObject();
        jo.setItems(new Object[]{1, 2});
        jo.setType(String[].class);
        assertFalse(jo.isMap());
        assertFalse(jo.isCollection());
        assertTrue(jo.isArray());

        // Reset and set a primitive array as target – isArray true
        jo = new JsonObject();
        jo.setTarget(new int[]{1, 2, 3});
        assertFalse(jo.isMap());
        assertFalse(jo.isCollection());
        assertTrue(jo.isArray());
    }

    @Test
    public void testItemsAndKeysSettersAndGetters() {
        JsonObject jo = new JsonObject();

        Object[] items = new Object[]{"x", "y"};
        jo.setItems(items);
        assertArrayEquals(items, jo.getItems());

        Object[] keys = new Object[]{"k1", "k2"};
        jo.setKeys(keys);
        assertArrayEquals(keys, jo.getKeys());

        // Verify that setting null throws the expected exception
        try {
            jo.setItems(null);
            fail("Expected JsonIoException for null items");
        } catch (JsonIoException ignored) { }

        try {
            jo.setKeys(null);
            fail("Expected JsonIoException for null keys");
        } catch (JsonIoException ignored) { }
    }

    @Test
    public void testTypeStringAccessor() {
        JsonObject jo = new JsonObject();
        assertNull(jo.getTypeString());
        jo.setTypeString("com.example.Foo");
        assertEquals("com.example.Foo", jo.getTypeString());
    }

    @Test
    public void testSizeAndLengthWithItemsAndMap() {
        JsonObject jo = new JsonObject();

        // Using items
        jo.setItems(new Object[]{"a", "b", "c"});
        assertEquals(3, jo.size());
        assertEquals(3, jo.getLength());

        // Using jsonStore (no items)
        jo = new JsonObject();
        jo.put("one", 1);
        jo.put("two", 2);
        assertEquals(2, jo.size());
        assertEquals(2, jo.getLength());
    }

    @Test
    public void testValueMethods() {
        JsonObject jo = new JsonObject();
        assertNull(jo.getValue());
        assertFalse(jo.hasValue());

        jo.setValue("myValue");
        assertEquals("myValue", jo.getValue());
        // size() is 1 because only the VALUE entry is present
        assertTrue(jo.hasValue());
        assertEquals(1, jo.size());
    }

    @Test
    public void testHashCodeWithKeysItemsAndMap() {
        JsonObject jo = new JsonObject();

        // No keys/items – hash based on empty map
        int baseHash = jo.hashCode();

        // Add keys and items – hash should change
        jo.setKeys(new Object[]{"k1", "k2"});
        jo.setItems(new Object[]{"v1", "v2"});
        int withArraysHash = jo.hashCode();
        assertNotEquals(baseHash, withArraysHash);

        // Call again – cached value should be returned (same as previous)
        int cachedHash = jo.hashCode();
        assertEquals(withArraysHash, cachedHash);

        // Modify items – hash should be recomputed
        jo.setItems(new Object[]{"v1", "changed"});
        int afterChangeHash = jo.hashCode();
        assertNotEquals(withArraysHash, afterChangeHash);
    }

    @Test
    public void testEqualsVariousScenarios() {
        JsonObject a = new JsonObject();
        JsonObject b = new JsonObject();

        // Both empty – equal
        assertEquals(a, b);
        assertEquals(b, a);

        // Different map content
        a.put("x", 1);
        assertNotEquals(a, b);
        b.put("x", 1);
        assertEquals(a, b);

        // Different items array
        a.setItems(new Object[]{"i1"});
        assertNotEquals(a, b);
        b.setItems(new Object[]{"i1"});
        assertEquals(a, b);

        // Different keys array
        a.setKeys(new Object[]{"k1"});
        assertNotEquals(a, b);
        b.setKeys(new Object[]{"k1"});
        assertEquals(a, b);

        // Compare with non-JsonObject
        assertNotEquals(a, "some string");
    }

    @Test
    public void testIsEmptyAndClearBehaviour() {
        JsonObject jo = new JsonObject();
        assertTrue(jo.isEmpty());

        jo.put("a", 1);
        assertFalse(jo.isEmpty());

        jo.clear();
        assertTrue(jo.isEmpty());
        assertTrue(jo.getItems() == null);
        assertTrue(jo.getKeys() == null);
        assertTrue(jo.jsonStore.isEmpty());
    }

    @Test
    public void testPutRemovePutAllAndKeySetValuesEntrySet() {
        JsonObject jo = new JsonObject();

        jo.put("k1", "v1");
        jo.put("k2", "v2");
        assertEquals("v1", jo.get("k1"));
        assertEquals("v2", jo.get("k2"));
        assertEquals(2, jo.keySet().size());
        assertTrue(jo.keySet().containsAll(Arrays.asList("k1", "k2")));

        // values collection
        Collection<Object> values = jo.values();
        assertEquals(2, values.size());
        assertTrue(values.containsAll(Arrays.asList("v1", "v2")));

        // entrySet iteration
        Set<Map.Entry<Object, Object>> entries = jo.entrySet();
        assertEquals(2, entries.size());
        for (Map.Entry<Object, Object> e : entries) {
            if (e.getKey().equals("k1")) {
                assertEquals("v1", e.getValue());
            } else if (e.getKey().equals("k2")) {
                assertEquals("v2", e.getValue());
            } else {
                fail("Unexpected key in entrySet");
            }
        }

        // remove
        Object removed = jo.remove("k1");
        assertEquals("v1", removed);
        assertNull(jo.get("k1"));
        assertEquals(1, jo.size());

        // putAll
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("a", 10);
        map.put("b", 20);
        jo.putAll(map);
        assertEquals(3, jo.size());
        assertEquals(Integer.valueOf(10), jo.get("a"));
        assertEquals(Integer.valueOf(20), jo.get("b"));
    }

    @Test
    public void testContainsKeyAndContainsValueWithArrays() {
        JsonObject jo = new JsonObject();

        // Prepare keys/items arrays
        jo.setKeys(new Object[]{"k1", "k2"});
        jo.setItems(new Object[]{"v1", "v2"});

        // containsKey should consult keys array
        assertTrue(jo.containsKey("k1"));
        assertFalse(jo.containsKey("missing"));

        // containsValue should consult items array
        assertTrue(jo.containsValue("v2"));
        assertFalse(jo.containsValue("nope"));
    }

    @Test
    public void testGetWithArrays() {
        JsonObject jo = new JsonObject();
        jo.setKeys(new Object[]{"alpha", "beta"});
        jo.setItems(new Object[]{1, 2});

        assertEquals(1, jo.get("alpha"));
        assertEquals(2, jo.get("beta"));
        assertNull(jo.get("gamma"));
    }

    @Test
    public void testEntrySetWithArraysAndSetValueBehaviour() {
        JsonObject jo = new JsonObject();
        jo.setKeys(new Object[]{"k"});
        jo.setItems(new Object[]{"old"});

        Set<Map.Entry<Object, Object>> entrySet = jo.entrySet();
        assertEquals(1, entrySet.size());

        Map.Entry<Object, Object> entry = entrySet.iterator().next();
        assertEquals("k", entry.getKey());
        assertEquals("old", entry.getValue());

        // setValue should update the underlying items array and invalidate hash
        Object prev = entry.setValue("new");
        assertEquals("old", prev);
        assertEquals("new", jo.get("k"));
        // hash must be recomputed – calling hashCode after change yields a different value
        int before = jo.hashCode();
        jo.setItems(new Object[]{"new"}); // force recompute
        int after = jo.hashCode();
        assertNotEquals(before, after);
    }

    @Test
    public void testAsTwoArraysConversionAndValidation() {
        JsonObject jo = new JsonObject();

        // Populate jsonStore via put()
        jo.put("one", 1);
        jo.put("two", 2);

        // Convert – should move data into keys/items and clear jsonStore
        Map.Entry<Object[], Object[]> entry = jo.asTwoArrays();
        assertArrayEquals(new Object[]{"one", "two"}, entry.getKey());
        assertArrayEquals(new Object[]{1, 2}, entry.getValue());

        assertNull(jo.getKeys()); // keys moved
        assertNull(jo.getItems()); // items moved
        assertTrue(jo.jsonStore.isEmpty());

        // Subsequent call returns the same arrays (now stored in fields)
        jo.setKeys(entry.getKey());
        jo.setItems(entry.getValue());
        Map.Entry<Object[], Object[]> second = jo.asTwoArrays();
        assertSame(entry.getKey(), second.getKey());
        assertSame(entry.getValue(), second.getValue());

        // Validation: mismatched lengths
        JsonObject bad = new JsonObject();
        bad.setKeys(new Object[]{"k1"});
        bad.setItems(new Object[]{"v1", "v2"});
        try {
            bad.asTwoArrays();
            fail("Expected JsonIoException for mismatched keys/items length");
        } catch (JsonIoException ignored) { }

        // Validation: one side null
        JsonObject half = new JsonObject();
        half.setKeys(new Object[]{"k"});
        try {
            half.asTwoArrays();
            fail("Expected JsonIoException for missing items");
        } catch (JsonIoException ignored) { }
    }

    @Test
    public void testRehashMapsTransfersDataToTargetAndStore() {
        // Prepare a JsonObject with keys/items and a target map
        JsonObject jo = new JsonObject();
        jo.setKeys(new Object[]{"a", "b"});
        jo.setItems(new Object[]{10, 20});
        Map<Object, Object> targetMap = new LinkedHashMap<>();
        jo.setTarget(targetMap);

        // Before rehash, internal store is empty
        assertTrue(jo.jsonStore.isEmpty());

        jo.rehashMaps();

        // After rehash, jsonStore contains the entries
        assertEquals(2, jo.jsonStore.size());
        assertEquals(10, jo.jsonStore.get("a"));
        assertEquals(20, jo.jsonStore.get("b"));

        // Target map also received the entries
        assertEquals(2, targetMap.size());
        assertEquals(10, targetMap.get("a"));
        assertEquals(20, targetMap.get("b"));

        // Keys and items arrays are cleared
        assertNull(jo.getKeys());
        assertNull(jo.getItems());
    }

    @Test
    public void testRehashMapsDoesNothingWhenArraysMissing() {
        JsonObject jo = new JsonObject();
        jo.put("x", 99);
        jo.rehashMaps(); // should be a no‑op
        assertEquals(1, jo.jsonStore.size());
        assertEquals(99, jo.jsonStore.get("x"));
    }
}
