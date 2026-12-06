package com.cedarsoftware.io.util;

import org.junit.Test;
import org.junit.Before;
import java.util.*;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SingletonSetTest {

    private SingletonSet<String> emptySet;
    private SingletonSet<Integer> nonEmptySet;
    private SingletonSet<Object> nullElementSet;

    @Before
    public void setUp() {
        // Default constructor -> uninitialized (empty) set
        emptySet = new SingletonSet<>();

        // Constructor with a non‑null element
        nonEmptySet = new SingletonSet<>(42);

        // Constructor with null is treated as uninitialized; we will add null later
        nullElementSet = new SingletonSet<>(null);
    }

    /*-------------------- size() & isEmpty() --------------------*/

    @Test
    public void testSizeAndIsEmptyOnUninitializedSet() {
        assertEquals(0, emptySet.size());
        assertTrue(emptySet.isEmpty());
    }

    @Test
    public void testSizeAndIsEmptyOnInitializedSet() {
        assertEquals(1, nonEmptySet.size());
        assertFalse(nonEmptySet.isEmpty());
    }

    @Test
    public void testSizeAndIsEmptyAfterAddingNull() {
        // add null to an empty set
        assertTrue(emptySet.add(null));
        assertEquals(1, emptySet.size());
        assertFalse(emptySet.isEmpty());
        assertTrue(emptySet.contains(null));
    }

    /*-------------------- contains(Object) --------------------*/

    @Test
    public void testContainsOnEmptySet() {
        assertFalse(emptySet.contains("anything"));
    }

    @Test
    public void testContainsOnNonEmptySet() {
        assertTrue(nonEmptySet.contains(42));
        assertFalse(nonEmptySet.contains(99));
    }

    @Test
    public void testContainsNullElement() {
        // nullElementSet is still uninitialized; adding null makes it contain null
        assertFalse(nullElementSet.contains(null));
        emptySet.add(null);
        assertTrue(emptySet.contains(null));
    }

    /*-------------------- iterator() --------------------*/

    @Test
    public void testIteratorOnEmptySet() {
        Iterator<String> it = emptySet.iterator();
        assertFalse(it.hasNext());
        try {
            it.next();
            fail("Expected NoSuchElementException");
        } catch (NoSuchElementException ignored) { }
    }

    @Test
    public void testIteratorOnNonEmptySet() {
        Iterator<Integer> it = nonEmptySet.iterator();
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(42), it.next());
        assertFalse(it.hasNext());
        try {
            it.next();
            fail("Expected NoSuchElementException after element consumed");
        } catch (NoSuchElementException ignored) { }
    }

    @Test
    public void testIteratorReturnsNullElement() {
        emptySet.add(null);
        Iterator<Object> it = emptySet.iterator();
        assertTrue(it.hasNext());
        assertNull(it.next());
        assertFalse(it.hasNext());
    }

    /*-------------------- toArray() --------------------*/

    @Test
    public void testToArrayOnEmptySet() {
        Object[] arr = emptySet.toArray();
        assertNotNull(arr);
        assertEquals(0, arr.length);
    }

    @Test
    public void testToArrayOnNonEmptySet() {
        Object[] arr = nonEmptySet.toArray();
        assertArrayEquals(new Object[] { 42 }, arr);
    }

    @Test
    public void testToArrayWithNullElement() {
        emptySet.add(null);
        Object[] arr = emptySet.toArray();
        assertArrayEquals(new Object[] { null }, arr);
    }

    /*-------------------- toArray(T1[]) --------------------*/

    @Test
    public void testToArrayWithExactSizeArray() {
        Integer[] a = new Integer[1];
        Integer[] result = nonEmptySet.toArray(a);
        assertSame(a, result);
        assertArrayEquals(new Integer[] { 42 }, result);
    }

    @Test
    public void testToArrayWithLargerArray() {
        Integer[] a = new Integer[3];
        Integer[] result = nonEmptySet.toArray(a);
        assertSame(a, result);
        assertEquals(Integer.valueOf(42), result[0]);
        assertNull(result[1]);   // per contract when array larger than needed
        assertEquals(Integer.valueOf(0), result[2]); // untouched slot (could be any value, we just ensure no exception)
    }

    @Test
    public void testToArrayWithSmallerArrayCreatesNewOne() {
        Integer[] a = new Integer[0];
        Integer[] result = nonEmptySet.toArray(a);
        assertNotSame(a, result);
        assertArrayEquals(new Integer[] { 42 }, result);
    }

    @Test
    public void testToArrayWithNullElementAndEmptyArray() {
        emptySet.add(null);
        Object[] a = new Object[0];
        Object[] result = emptySet.toArray(a);
        assertNotSame(a, result);
        assertArrayEquals(new Object[] { null }, result);
    }

    /*-------------------- add(T) --------------------*/

    @Test
    public void testAddToEmptySetSucceeds() {
        SingletonSet<String> s = new SingletonSet<>();
        assertTrue(s.add("hello"));
        assertTrue(s.contains("hello"));
        assertEquals(1, s.size());
    }

    @Test
    public void testAddNullToEmptySet() {
        SingletonSet<String> s = new SingletonSet<>();
        assertTrue(s.add(null));
        assertTrue(s.contains(null));
        assertEquals(1, s.size());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddToAlreadyInitializedSetThrows() {
        nonEmptySet.add(99); // should throw
    }

    /*-------------------- remove(Object) --------------------*/

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAlwaysThrows() {
        nonEmptySet.remove(42);
    }

    /*-------------------- containsAll(Collection) --------------------*/

    @Test
    public void testContainsAllTrue() {
        Collection<Integer> coll = Collections.singleton(42);
        assertTrue(nonEmptySet.containsAll(coll));
    }

    @Test
    public void testContainsAllFalseWhenSizeNotOne() {
        Collection<Integer> coll = Arrays.asList(42, 43);
        assertFalse(nonEmptySet.containsAll(coll));
    }

    @Test
    public void testContainsAllFalseWhenElementMissing() {
        Collection<Integer> coll = Collections.singleton(99);
        assertFalse(nonEmptySet.containsAll(coll));
    }

    @Test
    public void testContainsAllOnEmptySet() {
        Collection<String> coll = Collections.singleton("anything");
        assertFalse(emptySet.containsAll(coll));
    }

    /*-------------------- addAll(Collection) --------------------*/

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAllThrows() {
        emptySet.addAll(Collections.singleton("x"));
    }

    /*-------------------- retainAll(Collection) --------------------*/

    @Test(expected = UnsupportedOperationException.class)
    public void testRetainAllThrows() {
        emptySet.retainAll(Collections.singleton("x"));
    }

    /*-------------------- removeAll(Collection) --------------------*/

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAllThrows() {
        emptySet.removeAll(Collections.singleton("x"));
    }

    /*-------------------- clear() --------------------*/

    @Test(expected = UnsupportedOperationException.class)
    public void testClearThrows() {
        emptySet.clear();
    }
}
