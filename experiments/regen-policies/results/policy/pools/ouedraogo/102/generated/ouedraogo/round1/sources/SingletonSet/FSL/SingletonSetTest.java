package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SingletonSetTest {

    /* ---------- Constructor & basic state ---------- */

    @Test
    public void testEmptyConstructorCreatesEmptySet() {
        SingletonSet<String> set = new SingletonSet<>();
        assertEquals(0, set.size());
        assertTrue(set.isEmpty());
        assertFalse(set.contains("anything"));
    }

    @Test
    public void testConstructorWithNonNullElement() {
        SingletonSet<String> set = new SingletonSet<>("hello");
        assertEquals(1, set.size());
        assertFalse(set.isEmpty());
        assertTrue(set.contains("hello"));
    }

    @Test
    public void testConstructorWithNullTreatsAsUninitialized() {
        SingletonSet<String> set = new SingletonSet<>(null);
        assertEquals(0, set.size());
        assertTrue(set.isEmpty());
        // contains(null) would NPE, we verify that the set is considered empty
        try {
            set.contains(null);
            fail("Expected NullPointerException when calling contains(null) on a set whose element is null");
        } catch (NullPointerException ignored) {
        }
    }

    /* ---------- add ---------- */

    @Test
    public void testAddToEmptySetSucceeds() {
        SingletonSet<Integer> set = new SingletonSet<>();
        assertTrue(set.add(42));
        assertEquals(1, set.size());
        assertTrue(set.contains(42));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddToNonEmptySetThrows() {
        SingletonSet<String> set = new SingletonSet<>("first");
        set.add("second"); // should throw
    }

    @Test
    public void testAddNullToEmptySetAndContainNull() {
        SingletonSet<Object> set = new SingletonSet<>();
        assertTrue(set.add(null));
        assertEquals(1, set.size());
        // contains(null) will NPE because implementation uses element.equals(o)
        try {
            set.contains(null);
            fail("Expected NullPointerException when checking contains(null) after adding null");
        } catch (NullPointerException ignored) {
        }
    }

    /* ---------- iterator ---------- */

    @Test(expected = java.util.NoSuchElementException.class)
    public void testIteratorNextOnEmptySetThrows() {
        SingletonSet<String> set = new SingletonSet<>();
        Iterator<String> it = set.iterator();
        assertFalse(it.hasNext());
        it.next(); // should throw
    }

    @Test
    public void testIteratorOverSingleton() {
        SingletonSet<String> set = new SingletonSet<>("elem");
        Iterator<String> it = set.iterator();
        assertTrue(it.hasNext());
        assertEquals("elem", it.next());
        assertFalse(it.hasNext());
        try {
            it.next();
            fail("Expected NoSuchElementException after exhausting iterator");
        } catch (java.util.NoSuchElementException ignored) {
        }
    }

    /* ---------- toArray (Object[]) ---------- */

    @Test
    public void testToArrayWhenEmpty() {
        SingletonSet<String> set = new SingletonSet<>();
        Object[] arr = set.toArray();
        assertNotNull(arr);
        assertEquals(0, arr.length);
    }

    @Test
    public void testToArrayWhenNonEmpty() {
        SingletonSet<Integer> set = new SingletonSet<>(7);
        Object[] arr = set.toArray();
        assertArrayEquals(new Object[]{7}, arr);
    }

    /* ---------- toArray(T[]) ---------- */

    @Test
    public void testToArrayTypedArrayLargerThanNeeded() {
        SingletonSet<String> set = new SingletonSet<>("x");
        String[] supplied = new String[2];
        supplied[0] = "pre";
        supplied[1] = "pre2";
        String[] result = set.toArray(supplied);
        assertSame(supplied, result);
        assertEquals("x", result[0]);
        assertNull(result[1]); // spec: extra element set to null
    }

    @Test
    public void testToArrayTypedArrayExactSize() {
        SingletonSet<String> set = new SingletonSet<>("y");
        String[] supplied = new String[1];
        String[] result = set.toArray(supplied);
        assertSame(supplied, result);
        assertEquals("y", result[0]);
    }

    @Test
    public void testToArrayTypedArrayZeroLengthCreatesNewArray() {
        SingletonSet<Integer> set = new SingletonSet<>(99);
        Integer[] supplied = new Integer[0];
        Integer[] result = set.toArray(supplied);
        assertNotSame(supplied, result);
        assertEquals(1, result.length);
        assertEquals(Integer.valueOf(99), result[0]);
    }

    @Test
    public void testToArrayTypedWhenSetEmptyReturnsSuppliedArrayUnchanged() {
        SingletonSet<String> set = new SingletonSet<>();
        String[] supplied = new String[]{"a", "b"};
        String[] result = set.toArray(supplied);
        assertSame(supplied, result);
        // content unchanged
        assertArrayEquals(new String[]{"a", "b"}, result);
    }

    /* ---------- containsAll ---------- */

    @Test
    public void testContainsAllWithMatchingSingletonCollection() {
        SingletonSet<String> set = new SingletonSet<>("match");
        Collection<String> coll = Collections.singleton("match");
        assertTrue(set.containsAll(coll));
    }

    @Test
    public void testContainsAllFailsIfCollectionSizeNotOne() {
        SingletonSet<String> set = new SingletonSet<>("a");
        Collection<String> coll = Arrays.asList("a", "b");
        assertFalse(set.containsAll(coll));
    }

    @Test
    public void testContainsAllFailsIfElementNotInCollection() {
        SingletonSet<String> set = new SingletonSet<>("a");
        Collection<String> coll = Collections.singleton("b");
        assertFalse(set.containsAll(coll));
    }

    @Test
    public void testContainsAllWhenElementIsNull() {
        SingletonSet<Object> set = new SingletonSet<>();
        set.add(null); // now element is null
        Collection<Object> coll = Collections.singleton(null);
        assertTrue(set.containsAll(coll));
    }

    /* ---------- Unsupported operations ---------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveThrows() {
        SingletonSet<String> set = new SingletonSet<>("x");
        set.remove("x");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAllThrows() {
        SingletonSet<String> set = new SingletonSet<>("x");
        set.addAll(Collections.singleton("y"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRetainAllThrows() {
        SingletonSet<String> set = new SingletonSet<>("x");
        set.retainAll(Collections.singleton("x"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAllThrows() {
        SingletonSet<String> set = new SingletonSet<>("x");
        set.removeAll(Collections.singleton("x"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testClearThrows() {
        SingletonSet<String> set = new SingletonSet<>("x");
        set.clear();
    }

    /* ---------- size & isEmpty consistency ---------- */

    @Test
    public void testSizeAndIsEmptyAfterAddAndAfterFailedAdd() {
        SingletonSet<Integer> set = new SingletonSet<>();
        assertEquals(0, set.size());
        assertTrue(set.isEmpty());

        set.add(10);
        assertEquals(1, set.size());
        assertFalse(set.isEmpty());

        try {
            set.add(20);
            fail("Second add should have thrown");
        } catch (UnsupportedOperationException ignored) {
        }

        // size and emptiness stay the same
        assertEquals(1, set.size());
        assertFalse(set.isEmpty());
    }
}
