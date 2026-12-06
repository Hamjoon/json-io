package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonValue;
import org.junit.Test;

import java.lang.reflect.Array;
import java.util.*;

import static org.junit.Assert.*;

public class JsonObjectTest {

    /* --------------------------------------------------------------------- */
    /*  Basic object state & toString                                         */
    /* --------------------------------------------------------------------- */
    @Test
    public void testToStringWithTypeStringAndTarget() {
        JsonObject jo = new JsonObject();
        jo.setId(42L);
        jo.setTypeString("my.Type");
        jo.setTarget(new Object());   // non‑null target
        String s = jo.toString();

        assertTrue(s.contains("id:42"));
        assertTrue(s.contains("type:my.Type"));
        // target is non‑null, so targetInfo should be the type string, not "null"
        assertTrue(s.contains("target:my.Type"));
    }

    @Test
    public void testToStringWhenTargetIsNull() {
        JsonObject jo = new JsonObject();
        jo.setId(7L);
        jo.setTypeString(null);       // no explicit type string
        // target stays null
        String s = jo.toString();

        assertTrue(s.contains("id:7"));
        assertTrue(s.contains("type:not set"));
        assertTrue(s.contains("target:null"));
    }

    /* --------------------------------------------------------------------- */
    /*  Map / Collection / Array detection                                    */
    /* --------------------------------------------------------------------- */
    @Test
    public void testIsMapAndIsCollectionAndIsArray() {
        JsonObject jo = new JsonObject();

        // 1. target is a Map -> isMap true, collection false, array false
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("a", 1);
        jo.setTarget(map);
        assertTrue(jo.isMap());
        assertFalse(jo.isCollection());
        assertFalse(jo.isArray());

        // 2. target is a Collection -> isCollection true, isMap false
        List<String> list = new ArrayList<>();
        list.add("x");
        jo.setTarget(list);
        assertFalse(jo.isMap());
        assertTrue(jo.isCollection());
        assertFalse(jo.isArray());

        // 3. target is an array -> isArray true
        String[] arr = new String[]{"one", "two"};
        jo.setTarget(arr);
        assertTrue(jo.isArray());
        assertFalse(jo.isMap());
        assertFalse(jo.isCollection());
    }

    /* --------------------------------------------------------------------- */
    /*  Items / Keys handling                                                */
    /* --------------------------------------------------------------------- */
    @Test
    public void testItemsAndKeysSettersAndGetters() {
        JsonObject jo = new JsonObject();

        Object[] items = new Object[]{"val1", 2, true};
        jo.setItems(items);
        assertArrayEquals(items, jo.getItems());

        Object[] keys = new Object[]{"k1", "k2", "k3"};
        // use reflection to call package‑private setKeys (allowed in same package)
        jo.setKeys(keys);
        assertArrayEquals(keys, jo.getKeys());
    }

    @Test(expected = JsonIoException.class)
    public void testSetItemsRejectsNull() {
        new JsonObject().setItems(null);
    }

    @Test(expected = JsonIoException.class)
    public void testSetKeysRejectsNull() {
        new JsonObject().setKeys(null);
    }

    /* --------------------------------------------------------------------- */
    /*  Size / Length / Empty                                                */
    /* --------------------------------------------------------------------- */
    @Test
    public void testSizeAndLengthWithItemsAndStore() {
        JsonObject jo = new JsonObject();

        // empty store -> size 0
        assertEquals(0, jo.size());
        assertEquals(0, jo.getLength());
        assertTrue(jo.isEmpty());

        // add items array
        jo.setItems(new Object[]{"a", "b", "c"});
        assertEquals(3, jo.size());
        assertEquals(3, jo.getLength());
        assertFalse(jo.isEmpty());

        // clear items, use map store
        jo.clear();
        jo.put("x", 1);
        jo.put("y", 2);
        assertEquals(2, jo.size());
        assertEquals(2, jo.getLength());
    }

    /* --------------------------------------------------------------------- */
    /*  Value handling                                                       */
    /* --------------------------------------------------------------------- */
    @Test
    public void testValueMethods() {
        JsonObject jo = new JsonObject();
        jo.setValue("theValue");
        assertEquals("theValue", jo.getValue());
        assertTrue(jo.hasValue());

        // add another entry – now hasValue must be false because size > 1
        jo.put("other", 123);
        assertFalse(jo.hasValue());
    }

    /* --------------------------------------------------------------------- */
    /*  HashCode caching and array handling                                   */
    /* --------------------------------------------------------------------- */
    @Test
    public void testHashCodeWithArraysAndMap() {
        JsonObject jo = new JsonObject();

        Object[] keys = new Object[]{"a", "b"};
        Object[] items = new Object[]{10, 20};
        jo.setKeys(keys);
        jo.setItems(items);
        jo.put("extra", "v");   // map entry

        int first = jo.hashCode();
        int second = jo.hashCode(); // cached value should be the same
        assertEquals(first, second);

        // mutate an array entry – hash must be recomputed
        jo.setItems(new Object[]{10, 30});
        int afterChange = jo.hashCode();
        assertNotEquals(first, afterChange);
    }

    /* --------------------------------------------------------------------- */
    /*  Equality checks                                                       */
    /* --------------------------------------------------------------------- */
    @Test
    public void testEqualsWithSameContent() {
        JsonObject a = new JsonObject();
        JsonObject b = new JsonObject();

        Object[] keys = new Object[]{"k1", "k2"};
        Object[] items = new Object[]{"v1", "v2"};
        a.setKeys(keys);
        a.setItems(items);
        b.setKeys(Arrays.copyOf(keys, keys.length));
        b.setItems(Arrays.copyOf(items, items.length));

        a.put("mapKey", "mapVal");
        b.put("mapKey", "mapVal");

        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testEqualsDetectsDifferences() {
        JsonObject a = new JsonObject();
        JsonObject b = new JsonObject();

        a.setKeys(new Object[]{"k1"});
        a.setItems(new Object[]{"v1"});
        b.setKeys(new Object[]{"k1"});
        b.setItems(new Object[]{"different"});

        assertFalse(a.equals(b));
    }

    /* --------------------------------------------------------------------- */
    /*  Map delegation (put, remove, clear, putAll)                           */
    /* --------------------------------------------------------------------- */
    @Test
    public void testMapOperations() {
        JsonObject jo = new JsonObject();

        jo.put("one", 1);
        jo.put("two", 2);
        assertEquals(2, jo.size());
        assertEquals(1, jo.get("one"));
        assertEquals(2, jo.get("two"));

        jo.remove("one");
        assertNull(jo.get("one"));
        assertEquals(1, jo.size());

        Map<String, Integer> extra = new HashMap<>();
        extra.put("three", 3);
        extra.put("four", 4);
        jo.putAll(extra);
        assertEquals(3, jo.get("three"));
        assertEquals(4, jo.get("four"));
        assertEquals(3, jo.size());

        jo.clear();
        assertTrue(jo.isEmpty());
        assertTrue(jo.getItems() == null && jo.getKeys() == null);
    }

    /* --------------------------------------------------------------------- */
    /*  containsKey / containsValue when arrays are present                    */
    /* --------------------------------------------------------------------- */
    @Test
    public void testContainsKeyAndValueWithArrays() {
        JsonObject jo = new JsonObject();
        jo.setKeys(new Object[]{"alpha", "beta"});
        jo.setItems(new Object[]{100, 200});

        assertTrue(jo.containsKey("beta"));
        assertFalse(jo.containsKey("gamma"));

        assertTrue(jo.containsValue(100));
        assertFalse(jo.containsValue(999));
    }

    /* --------------------------------------------------------------------- */
    /*  get() with array backing                                               */
    /* --------------------------------------------------------------------- */
    @Test
    public void testGetFromArrayBackedObject() {
        JsonObject jo = new JsonObject();
        jo.setKeys(new Object[]{"k1", "k2"});
        jo.setItems(new Object[]{"v1", "v2"});

        assertEquals("v1", jo.get("k1"));
        assertEquals("v2", jo.get("k2"));
        assertNull(jo.get("nonexistent"));
    }

    /* --------------------------------------------------------------------- */
    /*  keySet, values, entrySet when using array backing                     */
    /* --------------------------------------------------------------------- */
    @Test
    public void testKeySetValuesAndEntrySetWithArrays() {
        JsonObject jo = new JsonObject();
        Object[] keys = new Object[]{"x", "y"};
        Object[] values = new Object[]{10, 20};
        jo.setKeys(keys);
        jo.setItems(values);

        Set<Object> ks = jo.keySet();
        assertEquals(new LinkedHashSet<>(Arrays.asList(keys)), ks);

        Collection<Object> vals = jo.values();
        assertEquals(new LinkedHashSet<>(Arrays.asList(values)), vals);

        Set<Map.Entry<Object, Object>> entries = jo.entrySet();
        assertEquals(2, entries.size());

        for (Map.Entry<Object, Object> e : entries) {
            if (e.getKey().equals("x")) {
                assertEquals(10, e.getValue());
                // test setValue updates the underlying items array
                Object old = e.setValue(99);
                assertEquals(10, old);
                assertEquals(99, jo.getItems()[0]);
                // after mutation hash must be recomputed
                int after = jo.hashCode();
                assertNotEquals(after, jo.hashCode()); // hash was cleared then recomputed
            }
        }
    }

    /* --------------------------------------------------------------------- */
    /*  asTwoArrays conversion and validation                                 */
    /* --------------------------------------------------------------------- */
    @Test
    public void testAsTwoArraysConversionFromStore() {
        JsonObject jo = new JsonObject();
        jo.put("a", 1);
        jo.put("b", 2);
        jo.put("c", 3);

        // before conversion keys/items are null
        assertNull(jo.getKeys());
        assertNull(jo.getItems());

        Map.Entry<Object[], Object[]> entry = jo.asTwoArrays();

        assertArrayEquals(new Object[]{"a", "b", "c"}, entry.getKey());
        assertArrayEquals(new Object[]{1, 2, 3}, entry.getValue());

        // after conversion, internal store must be empty and arrays populated
        assertTrue(jo.jsonStore.isEmpty());
        assertArrayEquals(entry.getKey(), jo.getKeys());
        assertArrayEquals(entry.getValue(), jo.getItems());
    }

    @Test(expected = JsonIoException.class)
    public void testAsTwoArraysUnbalancedKeysItemsThrows() {
        JsonObject jo = new JsonObject();
        jo.setKeys(new Object[]{"onlyKey"});
        // items left null -> should throw
        jo.asTwoArrays();
    }

    @Test(expected = JsonIoException.class)
    public void testAsTwoArraysMismatchedLengthsThrows() {
        JsonObject jo = new JsonObject();
        jo.setKeys(new Object[]{"k1", "k2"});
        jo.setItems(new Object[]{"v1"}); // length mismatch
        jo.asTwoArrays();
    }

    /* --------------------------------------------------------------------- */
    /*  rehashMaps – transfer from arrays to jsonStore and target map          */
    /* --------------------------------------------------------------------- */
    @Test
    public void testRehashMapsTransfersData() {
        JsonObject jo = new JsonObject();

        // Prepare arrays
        jo.setKeys(new Object[]{"kA", "kB"});
        jo.setItems(new Object[]{"vA", "vB"});

        // Prepare a target map to receive the entries
        Map<Object, Object> targetMap = new LinkedHashMap<>();
        jo.setTarget(targetMap);

        // Perform rehash
        jo.rehashMaps();

        // arrays must be cleared
        assertNull(jo.getKeys());
        assertNull(jo.getItems());

        // jsonStore must contain the transferred entries
        assertEquals("vA", jo.get("kA"));
        assertEquals("vB", jo.get("kB"));
        assertEquals(2, jo.size());

        // target map must also contain the entries
        assertEquals("vA", targetMap.get("kA"));
        assertEquals("vB", targetMap.get("kB"));
    }

    @Test
    public void testRehashMapsNoOpWhenArraysMissing() {
        JsonObject jo = new JsonObject();
        jo.put("solo", "value");
        // No keys/items – rehashMaps should do nothing and not throw
        jo.rehashMaps();
        assertEquals("value", jo.get("solo"));
        assertEquals(1, jo.size());
    }
}
