package com.cedarsoftware.io.util;

import org.junit.Test;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.Collection;

import static org.junit.Assert.*;

public class SingletonMapTest {

    /* ----------------------------------------------------------------------
     * Basic construction, size() and isEmpty()
     * ---------------------------------------------------------------------- */
    @Test
    public void testEmptyAfterDefaultConstructor() {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        assertEquals(0, map.size());
        assertTrue(map.isEmpty());
        assertTrue(map.keySet().isEmpty());
        assertTrue(map.values().isEmpty());
        assertTrue(map.entrySet().isEmpty());
    }

    @Test
    public void testSingletonAfterParamConstructor() {
        SingletonMap<String, Integer> map = new SingletonMap<>("one", 1);
        assertEquals(1, map.size());
        assertFalse(map.isEmpty());
        assertTrue(map.containsKey("one"));
        assertTrue(map.containsValue(1));
        assertEquals(Integer.valueOf(1), map.get("one"));
    }

    @Test
    public void testConstructorWithNullKeyAndValue() {
        // null key/value are converted to UNINITIALIZED → map behaves as empty
        SingletonMap<String, Integer> map = new SingletonMap<>(null, null);
        assertEquals(0, map.size());
        assertTrue(map.isEmpty());
        assertFalse(map.containsKey(null));
        assertFalse(map.containsValue(null));
        assertNull(map.get(null));
    }

    /* ----------------------------------------------------------------------
     * containsKey / containsValue
     * ---------------------------------------------------------------------- */
    @Test
    public void testContainsKeyAndContainsValue() {
        SingletonMap<String, String> map = new SingletonMap<>("k", "v");
        assertTrue(map.containsKey("k"));
        assertFalse(map.containsKey("other"));
        assertTrue(map.containsValue("v"));
        assertFalse(map.containsValue("other"));
    }

    @Test
    public void testContainsKeyWhenKeyIsNull() {
        SingletonMap<String, String> map = new SingletonMap<>(null, "v");
        // map is empty because key is UNINITIALIZED
        assertFalse(map.containsKey(null));
        assertFalse(map.containsKey("anything"));
    }

    /* ----------------------------------------------------------------------
     * get()
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetMatchesKey() {
        SingletonMap<Integer, String> map = new SingletonMap<>(42, "answer");
        assertEquals("answer", map.get(42));
    }

    @Test
    public void testGetNonMatchingKeyReturnsNull() {
        SingletonMap<Integer, String> map = new SingletonMap<>(42, "answer");
        assertNull(map.get(43));
    }

    /* ----------------------------------------------------------------------
     * put()
     * ---------------------------------------------------------------------- */
    @Test
    public void testPutIntoEmptyMap() {
        SingletonMap<String, String> map = new SingletonMap<>();
        assertNull(map.put("a", "alpha"));
        assertEquals(1, map.size());
        assertEquals("alpha", map.get("a"));
    }

    @Test
    public void testPutReplaceExistingKey() {
        SingletonMap<String, String> map = new SingletonMap<>("a", "alpha");
        String old = map.put("a", "beta");
        assertEquals("alpha", old);
        assertEquals("beta", map.get("a"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testPutDifferentKeyThrows() {
        SingletonMap<String, String> map = new SingletonMap<>("a", "alpha");
        map.put("b", "beta"); // should throw
    }

    /* ----------------------------------------------------------------------
     * remove(), putAll(), clear()
     * ---------------------------------------------------------------------- */
    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveUnsupported() {
        SingletonMap<String, String> map = new SingletonMap<>("a", "alpha");
        map.remove("a");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testPutAllUnsupported() {
        SingletonMap<String, String> map = new SingletonMap<>("a", "alpha");
        Map<String, String> other = Collections.singletonMap("b", "beta");
        map.putAll(other);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testClearUnsupported() {
        SingletonMap<String, String> map = new SingletonMap<>("a", "alpha");
        map.clear();
    }

    /* ----------------------------------------------------------------------
     * keySet(), values(), entrySet()
     * ---------------------------------------------------------------------- */
    @Test
    public void testKeySetEmptyAndSingleton() {
        SingletonMap<String, Integer> empty = new SingletonMap<>();
        assertTrue(empty.keySet().isEmpty());

        SingletonMap<String, Integer> singleton = new SingletonMap<>("key", 10);
        Set<String> ks = singleton.keySet();
        assertEquals(1, ks.size());
        assertTrue(ks.contains("key"));
    }

    @Test
    public void testValuesEmptyAndSingleton() {
        SingletonMap<String, Integer> empty = new SingletonMap<>();
        assertTrue(empty.values().isEmpty());

        SingletonMap<String, Integer> singleton = new SingletonMap<>("k", 99);
        Collection<Integer> vals = singleton.values();
        assertEquals(1, vals.size());
        assertTrue(vals.contains(99));
    }

    @Test
    public void testEntrySetEmptyAndSingleton() {
        SingletonMap<String, String> empty = new SingletonMap<>();
        assertTrue(empty.entrySet().isEmpty());

        SingletonMap<String, String> singleton = new SingletonMap<>("k", "v");
        Set<Map.Entry<String, String>> entries = singleton.entrySet();
        assertEquals(1, entries.size());
        Map.Entry<String, String> e = entries.iterator().next();
        assertEquals("k", e.getKey());
        assertEquals("v", e.getValue());
    }

    @Test
    public void testEntrySetSetValueUpdatesMap() {
        SingletonMap<String, String> map = new SingletonMap<>("k", "v1");
        Map.Entry<String, String> entry = map.entrySet().iterator().next();
        String old = entry.setValue("v2");
        assertEquals("v1", old);
        assertEquals("v2", map.get("k"));
    }

    /* ----------------------------------------------------------------------
     * equals() and hashCode()
     * ---------------------------------------------------------------------- */
    @Test
    public void testEqualsWithSameContent() {
        SingletonMap<String, Integer> a = new SingletonMap<>("x", 5);
        Map<String, Integer> b = Collections.singletonMap("x", 5);
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void testEqualsDifferentSize() {
        SingletonMap<String, Integer> a = new SingletonMap<>("x", 5);
        Map<String, Integer> empty = Collections.emptyMap();
        assertFalse(a.equals(empty));
    }

    @Test
    public void testEqualsEmptyMaps() {
        SingletonMap<String, Integer> a = new SingletonMap<>();
        Map<String, Integer> empty = Collections.emptyMap();
        assertTrue(a.equals(empty));
        assertTrue(empty.equals(a));
    }

    @Test
    public void testEqualsAgainstNonMap() {
        SingletonMap<String, Integer> map = new SingletonMap<>("x", 5);
        assertFalse(map.equals("not a map"));
    }

    @Test
    public void testHashCodeMatchesFormula() {
        SingletonMap<String, Integer> map = new SingletonMap<>("k", 7);
        int expected = "k".hashCode() ^ Integer.valueOf(7).hashCode();
        assertEquals(expected, map.hashCode());

        SingletonMap<String, Integer> empty = new SingletonMap<>();
        assertEquals(0, empty.hashCode());
    }

    @Test
    public void testHashCodeWithNullValue() {
        SingletonMap<String, String> map = new SingletonMap<>("k", null);
        int expected = "k".hashCode() ^ 0;
        assertEquals(expected, map.hashCode());
    }

    /* ----------------------------------------------------------------------
     * Additional edge cases
     * ---------------------------------------------------------------------- */
    @Test
    public void testPutNullKeyWhenMapIsEmpty() {
        SingletonMap<String, String> map = new SingletonMap<>();
        map.put(null, "value");
        assertEquals(1, map.size());
        assertNull(map.get(null));
        // Because the internal key is null, containsKey(null) should be true
        assertTrue(map.containsKey(null));
    }

    @Test
    public void testPutNullKeyWhenMapAlreadyHasKey() {
        SingletonMap<String, String> map = new SingletonMap<>("a", "alpha");
        try {
            map.put(null, "nullValue");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testEntrySetSetValueToNull() {
        SingletonMap<String, String> map = new SingletonMap<>("k", "v");
        Map.Entry<String, String> entry = map.entrySet().iterator().next();
        entry.setValue(null);
        assertNull(map.get("k"));
    }
}
