package com.cedarsoftware.io;

import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class JsonObjectTest {

    /** Helper to create a JsonObject with a given java type (used for isArray tests). */
    private JsonObject createWithJavaType(Class<?> type) {
        JsonObject jo = new JsonObject();
        jo.setJavaType(type);
        return jo;
    }

    @Test
    public void testToStringContainsBasicInfo() {
        JsonObject jo = new JsonObject();
        jo.setId(123);
        jo.setJavaType(String.class);
        jo.setTarget("targetString");
        // line/col are not settable via public API, they default to 0
        String s = jo.toString();

        assertThat(s, containsString("id:123"));
        assertThat(s, containsString("type:" + String.class.getName()));
        assertThat(s, containsString("target:" + String.class.getName()));
        assertThat(s, containsString("size:" + jo.size()));
    }

    @Test
    public void testIsMapFlagSetWhenBothItemsAndKeysPresent() {
        JsonObject jo = new JsonObject();
        jo.put(JsonValue.ITEMS, new Object[]{"val1"});
        jo.put(JsonValue.KEYS, new Object[]{"key1"});
        assertTrue(jo.isMap());

        // Even without target being a Map, isMap() should be true because flag is set
        assertTrue(jo.isMap());
    }

    @Test
    public void testIsMapWhenTargetIsMap() {
        JsonObject jo = new JsonObject();
        Map<String, Integer> map = new HashMap<>();
        map.put("a", 1);
        jo.setTarget(map);
        assertTrue(jo.isMap());
    }

    @Test
    public void testIsCollectionWhenTargetIsCollection() {
        JsonObject jo = new JsonObject();
        List<String> list = new ArrayList<>();
        list.add("x");
        jo.setTarget(list);
        assertTrue(jo.isCollection());
    }

    @Test
    public void testIsCollectionWhenItemsPresentAndNotKeys() {
        JsonObject jo = new JsonObject();
        jo.put(JsonValue.ITEMS, new Object[]{"one", "two"});
        // No KEYS entry
        jo.setJavaType(List.class); // non‑array type
        assertTrue(jo.isCollection());
    }

    @Test
    public void testIsArrayWhenTargetIsArray() {
        JsonObject jo = new JsonObject();
        int[] arr = new int[]{1,2,3};
        jo.setTarget(arr);
        assertTrue(jo.isArray());
    }

    @Test
    public void testIsArrayWhenJavaTypeIsArrayAndTargetNull() {
        JsonObject jo = createWithJavaType(String[].class);
        // target stays null
        assertTrue(jo.isArray());
    }

    @Test
    public void testIsArrayWhenItemsPresentAndNotKeys() {
        JsonObject jo = new JsonObject();
        jo.put(JsonValue.ITEMS, new Object[]{"a", "b"});
        // No KEYS entry, javaType not set (null) -> should be true per implementation
        assertTrue(jo.isArray());
    }

    @Test
    public void testGetSetJsonArray() {
        JsonObject jo = new JsonObject();
        Object[] arr = new Object[]{"x", "y"};
        jo.setJsonArray(arr);
        assertArrayEquals(arr, jo.getJsonArray());
    }

    @Test
    public void testGetLengthForArrayTarget() {
        JsonObject jo = new JsonObject();
        String[] arr = new String[]{"a", "b", "c"};
        jo.setTarget(arr);
        assertEquals(3, jo.getLength());
    }

    @Test
    public void testGetLengthForJsonArrayStorage() {
        JsonObject jo = new JsonObject();
        Object[] arr = new Object[]{"one", "two"};
        jo.put(JsonValue.ITEMS, arr);
        assertEquals(2, jo.getLength());
    }

    @Test
    public void testGetLengthThrowsWhenNotArrayOrCollection() {
        JsonObject jo = new JsonObject();
        // No items, no target, javaType not an array
        try {
            jo.getLength();
            fail("Expected RuntimeException (JsonIoException) due to non‑collection");
        } catch (RuntimeException ex) {
            // Expected path – the exact exception type is JsonIoException which extends RuntimeException
            assertThat(ex.getMessage(), containsString("getLength() called on a non-collection"));
        }
    }

    @Test
    public void testValueMethods() {
        JsonObject jo = new JsonObject();
        jo.setValue("myValue");
        assertEquals("myValue", jo.getValue());
        assertTrue(jo.hasValue());

        // Adding another entry should make hasValue false because size > 1
        jo.put("other", 10);
        assertFalse(jo.hasValue());
    }

    @Test
    public void testSizeWithJsonArray() {
        JsonObject jo = new JsonObject();
        Object[] arr = new Object[]{"a", "b", "c"};
        jo.put(JsonValue.ITEMS, arr);
        assertEquals(3, jo.size());

        // When ITEMS is null, size should be 0
        jo.put(JsonValue.ITEMS, null);
        assertEquals(0, jo.size());
    }

    @Test
    public void testSizeWithMapEntries() {
        JsonObject jo = new JsonObject();
        jo.put("k1", "v1");
        jo.put("k2", "v2");
        assertEquals(2, jo.size());
    }

    @Test
    public void testHashCodeConsistencyForArray() {
        JsonObject jo = new JsonObject();
        Object[] arr = new Object[]{"x", "y"};
        jo.setJsonArray(arr);
        int first = jo.hashCode();
        int second = jo.hashCode();
        assertEquals(first, second);

        // Changing the underlying array should affect hash after resetting internal cache
        arr[0] = "z";
        jo.remove(JsonValue.ITEMS); // forces hash reset
        jo.setJsonArray(arr);
        int changed = jo.hashCode();
        assertNotEquals(first, changed);
    }

    @Test
    public void testHashCodeForMapEntries() {
        JsonObject jo = new JsonObject();
        jo.put("a", 1);
        jo.put("b", 2);
        int hash1 = jo.hashCode();

        // Adding a new entry should change hash
        jo.put("c", 3);
        int hash2 = jo.hashCode();
        assertNotEquals(hash1, hash2);
    }

    @Test
    public void testClearResetsState() {
        JsonObject jo = new JsonObject();
        jo.put("x", "y");
        jo.setJsonArray(new Object[]{"a"});
        jo.clear();

        assertTrue(jo.isEmpty());
        assertEquals(0, jo.size());
        assertFalse(jo.containsKey(JsonValue.ITEMS));
        assertEquals(0, jo.hashCode()); // hash recomputed from empty map
    }

    @Test
    public void testAsTwoArraysCreatesKeysAndItems() {
        JsonObject jo = new JsonObject();
        jo.put("k1", "v1");
        jo.put("k2", "v2");

        // Ensure KEYS and ITEMS are not present yet
        assertFalse(jo.containsKey(JsonValue.KEYS));
        assertFalse(jo.containsKey(JsonValue.ITEMS));

        Map.Entry<Object[], Object[]> entry = jo.asTwoArrays();

        // Verify returned arrays
        Object[] keys = entry.getKey();
        Object[] values = entry.getValue();

        assertArrayEquals(new Object[]{"k1", "k2"}, keys);
        assertArrayEquals(new Object[]{"v1", "v2"}, values);

        // Verify internal storage now contains KEYS and ITEMS
        assertTrue(jo.containsKey(JsonValue.KEYS));
        assertTrue(jo.containsKey(JsonValue.ITEMS));
        assertArrayEquals(keys, (Object[]) jo.get(JsonValue.KEYS));
        assertArrayEquals(values, (Object[]) jo.get(JsonValue.ITEMS));
    }

    @Test
    public void testRehashMapsFromTwoArraysBackToMap() {
        JsonObject jo = new JsonObject();
        jo.put("alpha", 10);
        jo.put("beta", 20);
        // Convert to two‑array representation
        jo.asTwoArrays();

        // Now rehash back to map representation
        jo.rehashMaps(true, null, null);

        // KEYS and ITEMS should be removed
        assertFalse(jo.containsKey(JsonValue.KEYS));
        assertFalse(jo.containsKey(JsonValue.ITEMS));

        // Original entries should be present
        assertEquals(10, jo.get("alpha"));
        assertEquals(20, jo.get("beta"));
        assertEquals(2, jo.size());
    }

    @Test
    public void testRehashMapsIntoTargetMap() {
        JsonObject jo = new JsonObject();
        // Prepare a target map (simulating the deserialized Java object)
        Map<String, Integer> target = new HashMap<>();
        jo.setTarget(target);

        Object[] keys = new Object[]{"one", "two"};
        Object[] items = new Object[]{1, 2};

        // Populate target via rehashMaps(false,…)
        jo.rehashMaps(false, keys, items);

        assertEquals(Integer.valueOf(1), target.get("one"));
        assertEquals(Integer.valueOf(2), target.get("two"));
        // JsonObject's internal store should be empty after rehashMaps(false)
        assertTrue(jo.isEmpty());
    }

    @Test
    public void testPutSetsIsMapFlagWhenBothItemsAndKeysPresent() {
        JsonObject jo = new JsonObject();
        jo.put(JsonValue.ITEMS, new Object[]{"val"});
        // At this point isMap should be false
        assertFalse(jo.isMap());

        // Adding KEYS should flip the flag
        jo.put(JsonValue.KEYS, new Object[]{"key"});
        assertTrue(jo.isMap());
    }

    @Test
    public void testContainsAndRemoveBehaviors() {
        JsonObject jo = new JsonObject();
        jo.put("k", "v");
        assertTrue(jo.containsKey("k"));
        assertTrue(jo.containsValue("v"));

        Object removed = jo.remove("k");
        assertEquals("v", removed);
        assertFalse(jo.containsKey("k"));
        // hash should be recomputed after removal
        int hashAfterRemoval = jo.hashCode();
        assertNotEquals(0, hashAfterRemoval);
    }
}
