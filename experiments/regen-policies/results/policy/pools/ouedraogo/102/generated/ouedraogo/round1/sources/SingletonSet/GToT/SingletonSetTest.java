package com.cedarsoftware.io.util;

import org.junit.Test;
import java.util.*;
import java.util.NoSuchElementException;
import static org.junit.Assert.*;

public class SingletonSetTest {

    /* ----------------------------------------------------------------------
     *  Public constructors
     * ---------------------------------------------------------------------- */

    @Test
    public void testConstructorWithNonNullElement() {
        SingletonSet<String> set = new SingletonSet<>("hello");
        assertEquals(1, set.size());
        assertFalse(set.isEmpty());
        assertTrue(set.contains("hello"));
    }

    @Test
    public void testConstructorWithNullElement() {
        // null is treated as “uninitialized” – the set behaves as empty
        SingletonSet<String> set = new SingletonSet<>(null);
        assertEquals(0, set.size());
        assertTrue(set.isEmpty());
        assertFalse(set.contains(null));
    }

    @Test
    public void testNoArgConstructorCreatesEmptySet() {
        SingletonSet<Integer> set = new SingletonSet<>();
        assertEquals(0, set.size());
        assertTrue(set.isEmpty());
    }

    /* ----------------------------------------------------------------------
     *  size() & isEmpty()
     * ---------------------------------------------------------------------- */

    @Test
    public void testSizeAndIsEmptyTransitions() {
        SingletonSet<Integer> set = new SingletonSet<>();
        assertEquals(0, set.size());
        assertTrue(set.isEmpty());

        set.add(42);
        assertEquals(1, set.size());
        assertFalse(set.isEmpty());
    }

    /* ----------------------------------------------------------------------
     *  contains(Object)
     * ---------------------------------------------------------------------- */

    @Test
    public void testContainsWhenElementPresent() {
        SingletonSet<String> set = new SingletonSet<>("x");
        assertTrue(set.contains("x"));
        assertFalse(set.contains("y"));
    }

    @Test
    public void testContainsOnEmptySet() {
        SingletonSet<String> set = new SingletonSet<>();
        assertFalse(set.contains("anything"));
    }

    @Test(expected = NullPointerException.class)
    public void testContainsWhenElementIsNullThrowsNPE() {
        // add null, then contains(null) will invoke null.equals(...)
        SingletonSet<String> set = new SingletonSet<>();
        set.add(null);
        set.contains(null); // expected NPE
    }

    /* ----------------------------------------------------------------------
     *  iterator()
     * ---------------------------------------------------------------------- */

    @Test
    public void testIteratorWithElement() {
        SingletonSet<Integer> set = new SingletonSet<>(99);
        Iterator<Integer> it = set.iterator();

        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(99), it.next());
        assertFalse(it.hasNext());

        try {
            it.next();
            fail("Expected NoSuchElementException");
        } catch (NoSuchElementException ignored) { }
    }

    @Test
    public void testIteratorOnEmptySet() {
        SingletonSet<Integer> set = new SingletonSet<>();
        Iterator<Integer> it = set.iterator();

        assertFalse(it.hasNext());
        try {
            it.next();
            fail("Expected NoSuchElementException");
        } catch (NoSuchElementException ignored) { }
    }

    /* ----------------------------------------------------------------------
     *  toArray()
     * ---------------------------------------------------------------------- */

    @Test
    public void testToArrayEmpty() {
        SingletonSet<String> set = new SingletonSet<>();
        Object[] arr = set.toArray();
        assertNotNull(arr);
        assertEquals(0, arr.length);
    }

    @Test
    public void testToArrayNonEmpty() {
        SingletonSet<String> set = new SingletonSet<>("elem");
        Object[] arr = set.toArray();
        assertArrayEquals(new Object[] {"elem"}, arr);
    }

    @Test
    public void testToArrayGenericEmptyArrayReturnedWhenSetEmpty() {
        SingletonSet<String> set = new SingletonSet<>();
        String[] supplied = new String[0];
        String[] result = set.toArray(supplied);
        assertSame(supplied, result);
    }

    @Test
    public void testToArrayGenericExactSizeArray() {
        SingletonSet<String> set = new SingletonSet<>("a");
        String[] supplied = new String[1];
        String[] result = set.toArray(supplied);
        assertSame(supplied, result);
        assertEquals("a", result[0]);
    }

    @Test
    public void testToArrayGenericLargerArray() {
        SingletonSet<String> set = new SingletonSet<>("b");
        String[] supplied = new String[2];
        supplied[0] = "old0";
        supplied[1] = "old1";

        String[] result = set.toArray(supplied);
        assertSame(supplied, result);
        assertEquals("b", result[0]);
        assertNull(result[1]); // spec: extra slot set to null
    }

    @Test
    public void testToArrayGenericZeroLengthArrayWhenSetNonEmpty() {
        SingletonSet<Integer> set = new SingletonSet<>(7);
        Integer[] supplied = new Integer[0];
        Integer[] result = set.toArray(supplied);
        assertNotSame(supplied, result);
        assertEquals(1, result.length);
        assertEquals(Integer.valueOf(7), result[0]);
    }

    /* ----------------------------------------------------------------------
     *  add(T)
     * ---------------------------------------------------------------------- */

    @Test
    public void testAddToEmptySetSucceeds() {
        SingletonSet<String> set = new SingletonSet<>();
        assertTrue(set.add("first"));
        assertEquals(1, set.size());
        assertTrue(set.contains("first"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddWhenAlreadyInitializedThrows() {
        SingletonSet<String> set = new SingletonSet<>("one");
        set.add("two"); // should throw
    }

    @Test
    public void testAddNullToEmptySet() {
        SingletonSet<String> set = new SingletonSet<>();
        assertTrue(set.add(null));
        assertEquals(1, set.size());

        // contains(null) now throws NPE – we verify that behaviour
        try {
            set.contains(null);
            fail("Expected NullPointerException when calling contains after adding null");
        } catch (NullPointerException ignored) { }
    }

    /* ----------------------------------------------------------------------
     *  remove(Object) – unsupported
     * ---------------------------------------------------------------------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveUnsupported() {
        SingletonSet<String> set = new SingletonSet<>("x");
        set.remove("x");
    }

    /* ----------------------------------------------------------------------
     *  containsAll(Collection<?>)
     * ---------------------------------------------------------------------- */

    @Test
    public void testContainsAllMatchesSingleElement() {
        SingletonSet<Integer> set = new SingletonSet<>(5);
        Collection<Integer> coll = Collections.singleton(5);
        assertTrue(set.containsAll(coll));
    }

    @Test
    public void testContainsAllFailsWhenSizeNotOne() {
        SingletonSet<Integer> set = new SingletonSet<>(5);
        Collection<Integer> coll = Arrays.asList(5, 6);
        assertFalse(set.containsAll(coll));
    }

    @Test
    public void testContainsAllFailsWhenElementDiffers() {
        SingletonSet<Integer> set = new SingletonSet<>(5);
        Collection<Integer> coll = Collections.singleton(6);
        assertFalse(set.containsAll(coll));
    }

    /* ----------------------------------------------------------------------
     *  addAll(Collection<? extends T>) – unsupported
     * ---------------------------------------------------------------------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAllUnsupported() {
        SingletonSet<String> set = new SingletonSet<>("x");
        set.addAll(Arrays.asList("a", "b"));
    }

    /* ----------------------------------------------------------------------
     *  retainAll(Collection<?>) – unsupported
     * ---------------------------------------------------------------------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testRetainAllUnsupported() {
        SingletonSet<String> set = new SingletonSet<>("x");
        set.retainAll(Collections.singleton("x"));
    }

    /* ----------------------------------------------------------------------
     *  removeAll(Collection<?>) – unsupported
     * ---------------------------------------------------------------------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAllUnsupported() {
        SingletonSet<String> set = new SingletonSet<>("x");
        set.removeAll(Collections.singleton("x"));
    }

    /* ----------------------------------------------------------------------
     *  clear() – unsupported
     * ---------------------------------------------------------------------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testClearUnsupported() {
        SingletonSet<String> set = new SingletonSet<>("x");
        set.clear();
    }
}
