package com.cedarsoftware.io;

import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Array;
import java.util.AbstractMap;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class JsonObjectTest {

    private JsonObject jsonObject;

    @Before
    public void setUp() {
        jsonObject = new JsonObject();
        // set some generic JsonValue fields for better toString coverage
        jsonObject.setId(123L);
        jsonObject.setJavaType(String.class);
        jsonObject.setTarget("targetString");
        jsonObject.setReferenceId(456L);
    }

    /* ---------- toString ---------- */
    @Test
    public void testToStringContainsAllFields() {
        String s = jsonObject.toString();
        assertThat(s, allOf(
                containsString("id:123"),
                containsString("type:" + String.class.getName()),
                containsString("target:" + String.class.getName()),
                containsString("line:" + jsonObject.getLine()),
                containsString("col:" + jsonObject.getCol()),
                containsString("size:" + jsonObject.size())
        ));
    }

    /* ---------- setFinishedTarget ---------- */
    @Test
    public void testSetFinishedTargetUpdatesTargetAndFinishedFlag() {
        Object newTarget = new LinkedHashMap<>();
        jsonObject.setFinishedTarget(newTarget, true);
        assertSame(newTarget, jsonObject.getTarget());
        assertTrue(jsonObject.isFinished());
    }

    /* ---------- isMap ---------- */
    @Test
    public void testIsMapWhenTargetIsMap() {
        jsonObject.setTarget(new LinkedHashMap<>());
        assertTrue(jsonObject.isMap());
    }

    @Test
    public void testIsMapWhenInternalFlagIsSet() {
        jsonObject.put(JsonValue.ITEMS, new Object[0]);
        jsonObject.put(JsonValue.KEYS, new Object[0]); // triggers isMap flag
        assertTrue(jsonObject.isMap());
    }

    /* ---------- isCollection ---------- */
    @Test
    public void testIsCollectionWhenTargetIsCollection() {
        jsonObject.setTarget(Collections.singletonList("one"));
        assertTrue(jsonObject.isCollection());
    }

    @Test
    public void testIsCollectionWhenJsonHasItemsButNoKeysAndNotArrayType() {
        jsonObject.put(JsonValue.ITEMS, new Object[]{"a", "b"});
        jsonObject.setJavaType(java.util.ArrayList.class); // not an array
        assertTrue(jsonObject.isCollection());
    }

    @Test
    public void testIsCollectionReturnsFalseForArrayTypes() {
        jsonObject.put(JsonValue.ITEMS, new Object[]{"a"});
        jsonObject.setJavaType(String[].class);
        assertFalse(jsonObject.isCollection());
    }

    /* ---------- isArray ---------- */
    @Test
    public void testIsArrayWhenTargetIsArray() {
        jsonObject.setTarget(new int[]{1, 2, 3});
        assertTrue(jsonObject.isArray());
    }

    @Test
    public void testIsArrayWhenTargetIsNullButJavaTypeIsArray() {
        jsonObject.setTarget(null);
        jsonObject.setJavaType(Integer[].class);
        assertTrue(jsonObject.isArray());
    }

    @Test
    public void testIsArrayWhenJsonHasItemsAndNoKeys() {
        jsonObject.put(JsonValue.ITEMS, new Object[]{"x", "y"});
        assertTrue(jsonObject.isArray());
    }

    @Test
    public void testIsArrayWhenJsonHasKeys() {
        jsonObject.put(JsonValue.KEYS, new Object[]{"k"});
        jsonObject.put(JsonValue.ITEMS, new Object[]{"v"});
        assertFalse(jsonObject.isArray());
    }

    /* ---------- getJsonArray / setJsonArray ---------- */
    @Test
    public void testSetAndGetJsonArray() {
        Object[] arr = new Object[]{"a", "b"};
        jsonObject.setJsonArray(arr);
        assertArrayEquals(arr, jsonObject.getJsonArray());
    }

    /* ---------- getLength ---------- */
    @Test
    public void testGetLengthOnArrayTarget() {
        jsonObject.setTarget(new String[]{"x", "y", "z"});
        assertEquals(3, jsonObject.getLength());
    }

    @Test
    public void testGetLengthOnJsonArrayWhenTargetIsNull() {
        jsonObject.setTarget(null);
        jsonObject.setJsonArray(new Object[]{"one", "two"});
        assertEquals(2, jsonObject.getLength());
    }

    @Test(expected = JsonIoException.class)
    public void testGetLengthThrowsWhenNotCollectionOrArray() {
        jsonObject.put(JsonValue.VALUE, "just a value");
        jsonObject.getLength(); // should throw
    }

    /* ---------- setValue / getValue / hasValue ---------- */
    @Test
    public void testValueMethods() {
        jsonObject.setValue("myValue");
        assertEquals("myValue", jsonObject.getValue());
        assertTrue(jsonObject.hasValue());

        // Adding another entry breaks hasValue (size != 1)
        jsonObject.put("other", "x");
        assertFalse(jsonObject.hasValue());
    }

    /* ---------- size ---------- */
    @Test
    public void testSizeCountsJsonArrayItems() {
        jsonObject.setJsonArray(new Object[]{"a", "b", "c"});
        assertEquals(3, jsonObject.size());
    }

    @Test
    public void testSizeCountsMapEntriesWhenNoItemsKey() {
        jsonObject.put("k1", "v1");
        jsonObject.put("k2", "v2");
        assertEquals(2, jsonObject.size());
    }

    @Test
    public void testSizeZeroWhenItemsKeyPresentButArrayIsNull() {
        jsonObject.put(JsonValue.ITEMS, null);
        assertEquals(0, jsonObject.size());
    }

    /* ---------- hashCode ---------- */
    @Test
    public void testHashCodeOnArray() {
        Object[] arr = new Object[]{"a", "b"};
        jsonObject.setJsonArray(arr);
        int first = jsonObject.hashCode();

        // hash should be cached – second call returns same value
        int second = jsonObject.hashCode();
        assertEquals(first, second);

        // mutating the array clears cache via put (which sets hash = null)
        jsonObject.put(JsonValue.ITEMS, new Object[]{"a", "b", "c"});
        int third = jsonObject.hashCode();
        assertNotEquals(first, third);
    }

    @Test
    public void testHashCodeOnMap() {
        jsonObject.put("x", 1);
        jsonObject.put("y", 2);
        int hash = jsonObject.hashCode();
        // compute expected using underlying jsonStore
        int expected = jsonObject.jsonStore.hashCode();
        assertEquals(expected, hash);
    }

    /* ---------- isEmpty ---------- */
    @Test
    public void testIsEmptyReflectsJsonStore() {
        assertTrue(jsonObject.isEmpty());
        jsonObject.put("k", "v");
        assertFalse(jsonObject.isEmpty());
    }

    /* ---------- containsKey / containsValue ---------- */
    @Test
    public void testContainsMethods() {
        jsonObject.put("key1", "val1");
        assertTrue(jsonObject.containsKey("key1"));
        assertTrue(jsonObject.containsValue("val1"));
        assertFalse(jsonObject.containsKey("missing"));
        assertFalse(jsonObject.containsValue("missing"));
    }

    /* ---------- get / remove ---------- */
    @Test
    public void testGetAndRemove() {
        jsonObject.put("a", 10);
        assertEquals(10, jsonObject.get("a"));
        jsonObject.remove("a");
        assertNull(jsonObject.get("a"));
        // hash must be reset after remove
        jsonObject.put(JsonValue.ITEMS, new Object[]{"x"});
        int h1 = jsonObject.hashCode();
        jsonObject.remove(JsonValue.ITEMS);
        int h2 = jsonObject.hashCode();
        assertNotEquals(h1, h2);
    }

    /* ---------- put (isMap flag) ---------- */
    @Test
    public void testPutSetsIsMapFlagWhenBothItemsAndKeysPresent() {
        jsonObject.put(JsonValue.ITEMS, new Object[]{"v"});
        jsonObject.put(JsonValue.KEYS, new Object[]{"k"});
        assertTrue(jsonObject.isMap());
    }

    /* ---------- putAll ---------- */
    @Test
    public void testPutAllCopiesAllEntries() {
        Map<String, Integer> src = new LinkedHashMap<>();
        src.put("one", 1);
        src.put("two", 2);
        jsonObject.putAll(src);
        assertEquals(2, jsonObject.size());
        assertEquals(Integer.valueOf(1), jsonObject.get("one"));
        assertEquals(Integer.valueOf(2), jsonObject.get("two"));
    }

    /* ---------- clear ---------- */
    @Test
    public void testClearResetsState() {
        jsonObject.put("x", "y");
        jsonObject.setJsonArray(new Object[]{"a"});
        jsonObject.clear();
        assertTrue(jsonObject.isEmpty());
        assertEquals(0, jsonObject.size());
        assertNull(jsonObject.getJsonArray());
        // after clear hash must be recomputed
        jsonObject.put("z", "w");
        assertNotNull(jsonObject.hashCode());
    }

    /* ---------- keySet / values / entrySet ---------- */
    @Test
    public void testKeySetValuesEntrySetReflectContent() {
        jsonObject.put("k1", "v1");
        jsonObject.put("k2", "v2");
        assertThat(jsonObject.keySet(), containsInAnyOrder("k1", "k2"));
        assertThat(jsonObject.values(), containsInAnyOrder("v1", "v2"));
        for (Map.Entry<Object, Object> e : jsonObject.entrySet()) {
            assertEquals(jsonObject.get(e.getKey()), e.getValue());
        }
    }

    /* ---------- asTwoArrays ---------- */
    @Test
    public void testAsTwoArraysCreatesParallelArraysWhenAbsent() {
        jsonObject.put("alpha", 1);
        jsonObject.put("beta", 2);
        Map.Entry<Object[], Object[]> entry = jsonObject.asTwoArrays();
        assertArrayEquals(new Object[]{"alpha", "beta"}, entry.getKey());
        assertArrayEquals(new Object[]{1, 2}, entry.getValue());

        // Subsequent call should return the same arrays (no recreation)
        Map.Entry<Object[], Object[]> entry2 = jsonObject.asTwoArrays();
        assertSame(entry.getKey(), entry2.getKey());
        assertSame(entry.getValue(), entry2.getValue());
    }

    @Test
    public void testAsTwoArraysDoesNotOverwriteWhenReference() {
        jsonObject.setReferenceId(99L); // makes isReference() true
        jsonObject.put("a", "b");
        // Since it's a reference, method should not create KEYS/ITEMS
        Map.Entry<Object[], Object[]> entry = jsonObject.asTwoArrays();
        assertNull(entry.getKey());
        assertNull(entry.getValue());
    }

    /* ---------- rehashMaps ---------- */
    @Test
    public void testRehashMapsLocalToMapRestoresMapRepresentation() {
        // Prepare JsonObject with KEYS/ITEMS arrays
        jsonObject.put(JsonValue.KEYS, new Object[]{"k1", "k2"});
        jsonObject.put(JsonValue.ITEMS, new Object[]{"v1", "v2"});
        // invoke rehashMaps to move back into map (useMapsLocal = true)
        jsonObject.rehashMaps(true, null, null);
        assertTrue(jsonObject.containsKey("k1"));
        assertTrue(jsonObject.containsKey("k2"));
        assertEquals("v1", jsonObject.get("k1"));
        assertEquals("v2", jsonObject.get("k2"));
        assertFalse(jsonObject.containsKey(JsonValue.KEYS));
        assertFalse(jsonObject.containsKey(JsonValue.ITEMS));
    }

    @Test
    public void testRehashMapsPopulateTargetMapWhenLocalIsFalse() {
        // Target map that will receive entries
        Map<Object, Object> targetMap = new LinkedHashMap<>();
        jsonObject.setTarget(targetMap);
        Object[] keys = new Object[]{"x", "y"};
        Object[] items = new Object[]{10, 20};

        jsonObject.rehashMaps(false, keys, items);
        assertEquals(10, targetMap.get("x"));
        assertEquals(20, targetMap.get("y"));
        // JsonObject's internal store should be empty after population
        assertTrue(jsonObject.isEmpty());
    }

    /* ---------- Helper: access to protected jsonStore for hashCode test */
    // Since jsonStore is private we use reflection for the hashCode-on-map test.
    private static java.lang.reflect.Field jsonStoreField;

    static {
        try {
            jsonStoreField = JsonObject.class.getDeclaredField("jsonStore");
            jsonStoreField.setAccessible(true);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
