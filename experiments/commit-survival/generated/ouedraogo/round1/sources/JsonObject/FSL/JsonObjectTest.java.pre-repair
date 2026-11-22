package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonValue;
import org.junit.Test;

import java.util.*;
import static org.junit.Assert.*;

public class JsonObjectTest {

    /* ----------------------------------------------------------------------
     * Helper to create a fresh JsonObject with a clean state.
     * ---------------------------------------------------------------------- */
    private JsonObject newJsonObject() {
        return new JsonObject();
    }

    @Test
    public void testToStringContainsAllFields() {
        JsonObject jo = newJsonObject();
        jo.setId(123L);
        jo.setJavaType(String.class);
        jo.setTarget("targetString");

        String s = jo.toString();
        assertTrue(s.contains("id:123"));
        assertTrue(s.contains("type:" + String.class.getName()));
        assertTrue(s.contains("target:" + String.class.getName()));
        // line and col default to 0 in JsonValue – they appear in the string
        assertTrue(s.contains("line:0"));
        assertTrue(s.contains("col:0"));
    }

    /* ----------------------------------------------------------------------
     * isMap() tests – both the flag set by put() and the target‑map case.
     * ---------------------------------------------------------------------- */
    @Test
    public void testIsMapFlagSetByPut() {
        JsonObject jo = newJsonObject();
        // put both KEYS and ITEMS – this should flip the internal isMap flag
        jo.put(JsonValue.ITEMS, new Object[]{"value"});
        jo.put(JsonValue.KEYS, new Object[]{"key"});
        assertTrue("isMap() should be true after putting both KEYS and ITEMS", jo.isMap());
    }

    @Test
    public void testIsMapWhenTargetIsMap() {
        JsonObject jo = newJsonObject();
        Map<String, Integer> backing = new HashMap<>();
        backing.put("a", 1);
        jo.setTarget(backing);
        assertTrue("isMap() should be true when target is a Map", jo.isMap());
    }

    /* ----------------------------------------------------------------------
     * isCollection() tests – collection target and JSON‑array representation.
     * ---------------------------------------------------------------------- */
    @Test
    public void testIsCollectionWhenTargetIsCollection() {
        JsonObject jo = newJsonObject();
        jo.setTarget(new ArrayList<>());
        assertTrue("isCollection() should be true for Collection target", jo.isCollection());
    }

    @Test
    public void testIsCollectionFromJsonArray() {
        JsonObject jo = newJsonObject();
        jo.put(JsonValue.ITEMS, new Object[]{"one", "two"});
        // No KEYS present, javaType not an array → collection
        jo.setJavaType(String.class);
        assertTrue("isCollection() should be true for JSON array without KEYS", jo.isCollection());
    }

    /* ----------------------------------------------------------------------
     * isArray() tests – target array, javaType array and JSON‑array case.
     * ---------------------------------------------------------------------- */
    @Test
    public void testIsArrayWhenTargetIsArray() {
        JsonObject jo = newJsonObject();
        jo.setTarget(new int[]{1, 2, 3});
        assertTrue("isArray() should be true for array target", jo.isArray());
    }

    @Test
    public void testIsArrayWhenJavaTypeIsArray() {
        JsonObject jo = newJsonObject();
        jo.setJavaType(String[].class);
        assertTrue("isArray() should be true when javaType is an array and target is null", jo.isArray());
    }

    @Test
    public void testIsArrayFromJsonArrayRepresentation() {
        JsonObject jo = newJsonObject();
        jo.put(JsonValue.ITEMS, new Object[]{"a", "b"});
        // No KEYS, target null, javaType not set → treated as array
        assertTrue("isArray() should be true when only ITEMS present", jo.isArray());
    }

    /* ----------------------------------------------------------------------
     * getJsonArray / setJsonArray round‑trip.
     * ---------------------------------------------------------------------- */
    @Test
    public void testJsonArrayGetterSetter() {
        JsonObject jo = newJsonObject();
        Object[] arr = new Object[]{"x", "y", "z"};
        jo.setJsonArray(arr);
        assertArrayEquals("getJsonArray should return the same array that was set", arr, jo.getJsonArray());
    }

    /* ----------------------------------------------------------------------
     * getLength() for arrays, collections and error case.
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetLengthForArrayTarget() {
        JsonObject jo = newJsonObject();
        jo.setTarget(new String[]{"a", "b", "c"});
        assertEquals(3, jo.getLength());
    }

    @Test
    public void testGetLengthForJsonArrayRepresentation() {
        JsonObject jo = newJsonObject();
        jo.put(JsonValue.ITEMS, new Object[]{"one", "two"});
        assertEquals(2, jo.getLength());
    }

    @Test(expected = JsonIoException.class)
    public void testGetLengthThrowsWhenNotCollectionOrArray() {
        JsonObject jo = newJsonObject();
        jo.getLength(); // no ITEMS, not a collection/array → exception
    }

    /* ----------------------------------------------------------------------
     * Value handling (VALUE key).
     * ---------------------------------------------------------------------- */
    @Test
    public void testValueMethods() {
        JsonObject jo = newJsonObject();
        jo.setValue("myValue");
        assertEquals("myValue", jo.getValue());
        assertTrue("hasValue() should be true when only VALUE key exists", jo.hasValue());

        // add another entry – hasValue should become false because size > 1
        jo.put("other", 123);
        assertFalse("hasValue() should be false when map size > 1", jo.hasValue());
    }

    /* ----------------------------------------------------------------------
     * size() logic for ITEMS vs normal map size.
     * ---------------------------------------------------------------------- */
    @Test
    public void testSizeWhenItemsArrayPresent() {
        JsonObject jo = newJsonObject();
        jo.put(JsonValue.ITEMS, new Object[]{"a", "b", "c"});
        assertEquals(3, jo.size());
    }

    @Test
    public void testSizeWhenItemsArrayIsNull() {
        JsonObject jo = newJsonObject();
        jo.put(JsonValue.ITEMS, null);
        assertEquals(0, jo.size());
    }

    @Test
    public void testSizeFallbackToJsonStore() {
        JsonObject jo = newJsonObject();
        jo.put("k1", "v1");
        jo.put("k2", "v2");
        assertEquals(2, jo.size());
    }

    /* ----------------------------------------------------------------------
     * hashCode – array based and map based.
     * ---------------------------------------------------------------------- */
    @Test
    public void testHashCodeForArrayRepresentation() {
        JsonObject jo = newJsonObject();
        Object[] arr = new Object[]{"a", "b", "c"};
        jo.put(JsonValue.ITEMS, arr);

        // compute expected hash using the same algorithm as JsonObject.hashCode()
        int expected = 1;
        for (Object o : arr) {
            expected = 31 * expected + (o == null ? 0 : o.hashCode());
        }
        assertEquals("hashCode should match array‑based calculation", expected, jo.hashCode());
    }

    @Test
    public void testHashCodeForNormalMap() {
        JsonObject jo = newJsonObject();
        jo.put("x", 10);
        jo.put("y", 20);
        int expected = jo.jsonStore.hashCode(); // jsonStore is package‑private; use reflection to access
        // Use reflection to read the private field 'jsonStore'
        try {
            java.lang.reflect.Field f = JsonObject.class.getDeclaredField("jsonStore");
            f.setAccessible(true);
            Map<?, ?> internal = (Map<?, ?>) f.get(jo);
            expected = internal.hashCode();
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
        assertEquals("hashCode should delegate to jsonStore when not array/collection", expected, jo.hashCode());
    }

    /* ----------------------------------------------------------------------
     * asTwoArrays – conversion of map entries to parallel arrays.
     * ---------------------------------------------------------------------- */
    @Test
    public void testAsTwoArraysCreatesParallelArrays() {
        JsonObject jo = newJsonObject();
        jo.put("alpha", 1);
        jo.put("beta", 2);
        jo.put("gamma", 3);

        Map.Entry<Object[], Object[]> entry = jo.asTwoArrays();

        Object[] keys = entry.getKey();
        Object[] values = entry.getValue();

        assertArrayEquals(new Object[]{"alpha", "beta", "gamma"}, keys);
        assertArrayEquals(new Object[]{1, 2, 3}, values);

        // after the call the internal representation should contain KEYS and ITEMS
        assertTrue("JsonObject should now contain KEYS", jo.containsKey(JsonValue.KEYS));
        assertTrue("JsonObject should now contain ITEMS", jo.containsKey(JsonValue.ITEMS));
    }

    /* ----------------------------------------------------------------------
     * rehashMaps – local (true) and target (false) branches.
     * ---------------------------------------------------------------------- */
    @Test
    public void testRehashMapsLocalRoundTrip() {
        JsonObject jo = newJsonObject();
        // Populate with some entries
        jo.put("k1", "v1");
        jo.put("k2", "v2");

        // Convert to two‑array representation
        jo.asTwoArrays();

        // Now rehash back into the map (useMapsLocal = true)
        jo.rehashMaps(true, null, null);

        // KEYS and ITEMS should have been removed, original entries restored
        assertFalse("KEYS should be removed after rehashMaps(true)", jo.containsKey(JsonValue.KEYS));
        assertFalse("ITEMS should be removed after rehashMaps(true)", jo.containsKey(JsonValue.ITEMS));
        assertEquals("v1", jo.get("k1"));
        assertEquals("v2", jo.get("k2"));
    }

    @Test
    public void testRehashMapsPopulateTargetMap() {
        JsonObject jo = newJsonObject();

        // Prepare a target map
        Map<String, Integer> targetMap = new HashMap<>();
        jo.setTarget(targetMap);

        // Keys and values to inject
        Object[] keys = new Object[]{"one", "two", "three"};
        Object[] items = new Object[]{1, 2, 3};

        // Populate target via rehashMaps(false,…)
        jo.rehashMaps(false, keys, items);

        // Verify target map now contains the entries
        assertEquals(3, targetMap.size());
        assertEquals(Integer.valueOf(1), targetMap.get("one"));
        assertEquals(Integer.valueOf(2), targetMap.get("two"));
        assertEquals(Integer.valueOf(3), targetMap.get("three"));

        // jsonStore should be empty after the operation
        assertTrue("jsonStore should be empty after rehashMaps(false)", jo.isEmpty());
    }

    /* ----------------------------------------------------------------------
     * Basic Map interface delegation tests.
     * ---------------------------------------------------------------------- */
    @Test
    public void testMapInterfaceMethods() {
        JsonObject jo = newJsonObject();
        jo.put("a", 100);
        jo.put("b", 200);

        assertTrue(jo.containsKey("a"));
        assertTrue(jo.containsValue(200));
        assertEquals(100, jo.get("a"));
        assertEquals(2, jo.size());

        // remove a key and verify hash invalidation
        Object removed = jo.remove("a");
        assertEquals(100, removed);
        assertFalse(jo.containsKey("a"));
        assertEquals(1, jo.size());

        // clear
        jo.clear();
        assertTrue(jo.isEmpty());
        assertEquals(0, jo.size());
    }

    /* ----------------------------------------------------------------------
     * keySet, values and entrySet should reflect jsonStore contents.
     * ---------------------------------------------------------------------- */
    @Test
    public void testKeySetValuesEntrySet() {
        JsonObject jo = newJsonObject();
        jo.put("x", "X");
        jo.put("y", "Y");

        Set<Object> keys = jo.keySet();
        Collection<Object> values = jo.values();
        Set<Map.Entry<Object, Object>> entries = jo.entrySet();

        assertEquals(new HashSet<>(Arrays.asList("x", "y")), keys);
        assertTrue(values.containsAll(Arrays.asList("X", "Y")));
        assertEquals(2, entries.size());

        // modify via keySet view and ensure JsonObject reflects it
        keys.remove("x");
        assertFalse(jo.containsKey("x"));
        assertEquals(1, jo.size());
    }
}
