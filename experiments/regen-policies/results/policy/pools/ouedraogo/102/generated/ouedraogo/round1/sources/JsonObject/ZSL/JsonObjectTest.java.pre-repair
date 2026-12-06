package com.cedarsoftware.io;

import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Type;
import java.util.*;

public class JsonObjectTest {

    private JsonObject jsonObject;

    @Before
    public void setUp() {
        jsonObject = new JsonObject();
    }

    // -------------------------------------------------------------------------
    // toString / basic field handling
    // -------------------------------------------------------------------------
    @Test
    public void testToStringReflectsIdAndSize() {
        // JsonValue provides setId and setTarget
        jsonObject.setId(123L);
        jsonObject.setTarget("dummyTarget");
        jsonObject.setType(String.class);
        jsonObject.put("a", 1);
        jsonObject.put("b", 2);

        String s = jsonObject.toString();

        assertThat(s, containsString("id:123"));
        assertThat(s, containsString("type:" + String.class.getTypeName()));
        assertThat(s, containsString("target:" + String.class.getTypeName()));
        assertThat(s, containsString("size:2"));
    }

    // -------------------------------------------------------------------------
    // isMap / isCollection / isArray
    // -------------------------------------------------------------------------
    @Test
    public void testIsMapWhenTargetIsMap() {
        Map<String, Integer> map = new HashMap<>();
        jsonObject.setTarget(map);
        assertTrue(jsonObject.isMap());

        // also true when type is assignable to Map
        jsonObject.clear();
        jsonObject.setType(Map.class);
        assertTrue(jsonObject.isMap());
    }

    @Test
    public void testIsCollectionWhenTargetIsCollection() {
        List<String> list = new ArrayList<>();
        jsonObject.setTarget(list);
        assertTrue(jsonObject.isCollection());
    }

    @Test
    public void testIsCollectionWhenItemsSetAndNoKeys() {
        jsonObject.setItems(new Object[]{"x", "y"});
        jsonObject.setType(ArrayList.class); // non‑array type
        assertTrue(jsonObject.isCollection());
    }

    @Test
    public void testIsArrayWhenTargetIsArray() {
        String[] arr = new String[]{"a", "b"};
        jsonObject.setTarget(arr);
        assertTrue(jsonObject.isArray());
    }

    @Test
    public void testIsArrayWhenTypeIsArrayAndTargetNull() {
        jsonObject.setTarget(null);
        jsonObject.setType(int[].class);
        assertTrue(jsonObject.isArray());
    }

    @Test
    public void testIsArrayWhenItemsPresentAndKeysNull() {
        jsonObject.setItems(new Object[]{"one", "two"});
        assertTrue(jsonObject.isArray());
    }

    // -------------------------------------------------------------------------
    // setItems / setKeys validation
    // -------------------------------------------------------------------------
    @Test(expected = JsonIoException.class)
    public void testSetItemsRejectsNull() {
        jsonObject.setItems(null);
    }

    @Test(expected = JsonIoException.class)
    public void testSetItemsRejectsNonArray() {
        jsonObject.setItems(new Object()); // not an array
    }

    @Test(expected = JsonIoException.class)
    public void testSetKeysRejectsNull() {
        jsonObject.setKeys(null);
    }

    @Test(expected = JsonIoException.class)
    public void testSetKeysRejectsNonArray() {
        jsonObject.setKeys(new Object()); // not an array
    }

    // -------------------------------------------------------------------------
    // size / getLength
    // -------------------------------------------------------------------------
    @Test
    public void testSizeReflectsItemsLength() {
        jsonObject.setItems(new Object[]{"a", "b", "c"});
        assertEquals(3, jsonObject.size());
        assertEquals(3, jsonObject.getLength());
    }

    @Test
    public void testSizeReflectsJsonStoreWhenNoItems() {
        jsonObject.put("k1", "v1");
        jsonObject.put("k2", "v2");
        assertEquals(2, jsonObject.size());
    }

    // -------------------------------------------------------------------------
    // value handling
    // -------------------------------------------------------------------------
    @Test
    public void testSetAndGetValue() {
        jsonObject.setValue("myValue");
        assertEquals("myValue", jsonObject.getValue());
        assertTrue(jsonObject.hasValue());
    }

    @Test
    public void testHasValueOnlyWhenSingleValueEntry() {
        jsonObject.setValue("only");
        assertTrue(jsonObject.hasValue());

        jsonObject.put("extra", 42);
        assertFalse(jsonObject.hasValue());
    }

    // -------------------------------------------------------------------------
    // hashCode and equals
    // -------------------------------------------------------------------------
    @Test
    public void testHashCodeConsidersKeysItemsAndStore() {
        Object[] keys = new Object[]{"k1", "k2"};
        Object[] items = new Object[]{10, 20};

        JsonObject a = new JsonObject();
        a.setKeys(keys);
        a.setItems(items);
        a.put("extra", "x");

        JsonObject b = new JsonObject();
        b.setKeys(new Object[]{"k1", "k2"});
        b.setItems(new Object[]{10, 20});
        b.put("extra", "x");

        assertEquals(a.hashCode(), b.hashCode());
        assertEquals(a, b);
    }

    @Test
    public void testEqualsDetectsDifferentItems() {
        JsonObject a = new JsonObject();
        a.setItems(new Object[]{1, 2, 3});

        JsonObject b = new JsonObject();
        b.setItems(new Object[]{1, 2, 4});

        assertNotEquals(a, b);
    }

    @Test
    public void testEqualsDetectsDifferentKeys() {
        JsonObject a = new JsonObject();
        a.setKeys(new Object[]{"a", "b"});
        a.setItems(new Object[]{1, 2});

        JsonObject b = new JsonObject();
        b.setKeys(new Object[]{"a", "c"});
        b.setItems(new Object[]{1, 2});

        assertNotEquals(a, b);
    }

    @Test
    public void testEqualsDetectsDifferentMapEntries() {
        JsonObject a = new JsonObject();
        a.put("x", 1);

        JsonObject b = new JsonObject();
        b.put("x", 2);

        assertNotEquals(a, b);
    }

    // -------------------------------------------------------------------------
    // basic Map operations
    // -------------------------------------------------------------------------
    @Test
    public void testIsEmptyAndClear() {
        assertTrue(jsonObject.isEmpty());
        jsonObject.put("k", "v");
        assertFalse(jsonObject.isEmpty());

        jsonObject.clear();
        assertTrue(jsonObject.isEmpty());
        assertTrue(jsonObject.getItems() == null && jsonObject.getKeys() == null);
    }

    @Test
    public void testPutAndRemove() {
        jsonObject.put("alpha", 100);
        assertEquals(100, jsonObject.get("alpha"));
        assertEquals(100, jsonObject.remove("alpha"));
        assertNull(jsonObject.get("alpha"));
    }

    @Test
    public void testPutAll() {
        Map<String, Integer> src = new HashMap<>();
        src.put("a", 1);
        src.put("b", 2);
        jsonObject.putAll(src);
        assertEquals(1, jsonObject.get("a"));
        assertEquals(2, jsonObject.get("b"));
    }

    // -------------------------------------------------------------------------
    // containsKey / containsValue with arrays
    // -------------------------------------------------------------------------
    @Test
    public void testContainsKeyUsesKeysArray() {
        jsonObject.setKeys(new Object[]{"k1", "k2"});
        jsonObject.setItems(new Object[]{10, 20});
        assertTrue(jsonObject.containsKey("k2"));
        assertFalse(jsonObject.containsKey("missing"));
    }

    @Test
    public void testContainsValueUsesItemsArray() {
        jsonObject.setKeys(new Object[]{"k1", "k2"});
        jsonObject.setItems(new Object[]{"val1", "val2"});
        assertTrue(jsonObject.containsValue("val2"));
        assertFalse(jsonObject.containsValue("nope"));
    }

    // -------------------------------------------------------------------------
    // get / keySet / values / entrySet with array backing
    // -------------------------------------------------------------------------
    @Test
    public void testGetFromArrays() {
        jsonObject.setKeys(new Object[]{"first", "second"});
        jsonObject.setItems(new Object[]{true, false});
        assertEquals(true, jsonObject.get("first"));
        assertEquals(false, jsonObject.get("second"));
        assertNull(jsonObject.get("nonexistent"));
    }

    @Test
    public void testKeySetFromKeysArray() {
        jsonObject.setKeys(new Object[]{"a", "b", "c"});
        jsonObject.setItems(new Object[]{1, 2, 3});
        Set<Object> ks = jsonObject.keySet();
        assertEquals(new LinkedHashSet<>(Arrays.asList("a", "b", "c")), ks);
    }

    @Test
    public void testValuesFromItemsArray() {
        jsonObject.setKeys(new Object[]{"k1", "k2"});
        jsonObject.setItems(new Object[]{"v1", "v2"});
        Collection<Object> vals = jsonObject.values();
        assertThat(vals, containsInAnyOrder("v1", "v2"));
    }

    @Test
    public void testEntrySetFromArraysAndSetValueUpdatesItems() {
        jsonObject.setKeys(new Object[]{"x", "y"});
        jsonObject.setItems(new Object[]{5, 6});

        Set<Map.Entry<Object, Object>> entries = jsonObject.entrySet();
        assertEquals(2, entries.size());

        // Find entry for key "x"
        Map.Entry<Object, Object> entryX = entries.stream()
                .filter(e -> "x".equals(e.getKey()))
                .findFirst()
                .orElse(null);
        assertNotNull(entryX);
        assertEquals(5, entryX.getValue());

        // setValue should modify the underlying items array
        entryX.setValue(55);
        assertEquals(55, jsonObject.get("x"));
        // hash must be recomputed after mutation
        int before = jsonObject.hashCode();
        entryX.setValue(99);
        int after = jsonObject.hashCode();
        assertNotEquals(before, after);
    }

    // -------------------------------------------------------------------------
    // asTwoArrays conversion and validation
    // -------------------------------------------------------------------------
    @Test
    public void testAsTwoArraysConvertsJsonStoreToArrays() {
        jsonObject.put("one", 1);
        jsonObject.put("two", 2);
        jsonObject.put("three", 3);

        Map.Entry<Object[], Object[]> entry = jsonObject.asTwoArrays();

        assertArrayEquals(new Object[]{"one", "two", "three"}, entry.getKey());
        assertArrayEquals(new Object[]{1, 2, 3}, entry.getValue());

        // after conversion the internal store should be empty, keys/items set
        assertTrue(jsonObject.getKeys() != null);
        assertTrue(jsonObject.getItems() != null);
        assertTrue(jsonObject.jsonStore.isEmpty());
    }

    @Test
    public void testAsTwoArraysReturnsExistingArraysWhenAlreadySet() {
        Object[] ks = new Object[]{"a", "b"};
        Object[] vs = new Object[]{10, 20};
        jsonObject.setKeys(ks);
        jsonObject.setItems(vs);

        Map.Entry<Object[], Object[]> entry = jsonObject.asTwoArrays();

        assertSame(ks, entry.getKey());
        assertSame(vs, entry.getValue());
    }

    @Test
    public void testAsTwoArraysUnbalancedThrowsWhenOnlyKeysSet() {
        jsonObject.setKeys(new Object[]{"onlyKey"});
        try {
            jsonObject.asTwoArrays();
            fail("Expected JsonIoException for unbalanced keys/items");
        } catch (JsonIoException ex) {
            assertThat(ex.getMessage(), containsString("@keys or @items cannot be empty"));
        }
    }

    @Test
    public void testAsTwoArraysUnbalancedThrowsWhenOnlyItemsSet() {
        jsonObject.setItems(new Object[]{"onlyItem"});
        try {
            jsonObject.asTwoArrays();
            fail("Expected JsonIoException for unbalanced keys/items");
        } catch (JsonIoException ex) {
            assertThat(ex.getMessage(), containsString("@keys or @items cannot be empty"));
        }
    }

    @Test
    public void testAsTwoArraysLengthMismatchThrows() {
        jsonObject.setKeys(new Object[]{"k1", "k2"});
        jsonObject.setItems(new Object[]{"v1"});
        try {
            jsonObject.asTwoArrays();
            fail("Expected JsonIoException for length mismatch");
        } catch (JsonIoException ex) {
            assertThat(ex.getMessage(), containsString("@keys and @items must be same length"));
        }
    }

    // -------------------------------------------------------------------------
    // rehashMaps
    // -------------------------------------------------------------------------
    @Test
    public void testRehashMapsTransfersToTargetAndStore() {
        jsonObject.setKeys(new Object[]{"alpha", "beta"});
        jsonObject.setItems(new Object[]{100, 200});

        Map<String, Integer> targetMap = new HashMap<>();
        jsonObject.setTarget(targetMap);

        jsonObject.rehashMaps();

        // keys/items should be cleared
        assertNull(jsonObject.getKeys());
        assertNull(jsonObject.getItems());

        // jsonStore should contain the transferred entries
        assertEquals(100, jsonObject.get("alpha"));
        assertEquals(200, jsonObject.get("beta"));

        // target map should also contain the entries
        assertEquals(Integer.valueOf(100), targetMap.get("alpha"));
        assertEquals(Integer.valueOf(200), targetMap.get("beta"));
    }

    @Test
    public void testRehashMapsDoesNothingWhenArraysAbsent() {
        jsonObject.put("x", "y");
        jsonObject.rehashMaps(); // should be a no‑op
        assertEquals("y", jsonObject.get("x"));
        assertTrue(jsonObject.jsonStore.containsKey("x"));
    }
}
