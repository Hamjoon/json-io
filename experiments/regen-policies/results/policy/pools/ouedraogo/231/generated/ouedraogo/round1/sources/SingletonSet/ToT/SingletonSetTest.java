package com.cedarsoftware.io.util;

import org.junit.Test;
import org.junit.Before;
import java.util.*;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SingletonSetTest {

    private SingletonSet<Integer> emptySet;
    private SingletonSet<String> singletonSet;

    @Before
    public void setUp() {
        emptySet = new SingletonSet<>();               // uses no‑arg constructor → empty
        singletonSet = new SingletonSet<>("value");    // non‑null element
    }

    /* -------------------- Constructor & basic state -------------------- */

    @Test
    public void testNoArgConstructorCreatesEmptySet() {
        assertTrue(emptySet.isEmpty());
        assertEquals(0, emptySet.size());
        assertFalse(emptySet.contains("anything"));
    }

    @Test
    public void testConstructorWithNonNullElement() {
        assertFalse(singletonSet.isEmpty());
        assertEquals(1, singletonSet.size());
        assertTrue(singletonSet.contains("value"));
    }

    @Test
    public void testConstructorWithNullTreatsAsEmpty() {
        SingletonSet<Object> nullSet = new SingletonSet<>(null);
        assertTrue(nullSet.isEmpty());
        assertEquals(0, nullSet.size());
        assertFalse(nullSet.contains(null));
    }

    /* -------------------- size / isEmpty / contains -------------------- */

    @Test
    public void testSizeAndIsEmptyTransitions() {
        assertTrue(emptySet.isEmpty());
        assertEquals(0, emptySet.size());

        emptySet.add(42);
        assertFalse(emptySet.isEmpty());
        assertEquals(1, emptySet.size());
    }

    @Test
    public void testContainsMatchesElement() {
        assertTrue(singletonSet.contains("value"));
        assertFalse(singletonSet.contains("other"));
        assertFalse(singletonSet.contains(null));
    }

    /* -------------------- iterator behavior -------------------- */

    @Test
    public void testIteratorOverNonEmptySet() {
        Iterator<String> it = singletonSet.iterator();
        assertTrue(it.hasNext());
        assertEquals("value", it.next());
        assertFalse(it.hasNext());
    }

    @Test(expected = NoSuchElementException.class)
    public void testIteratorNextBeyondElementsThrows() {
        Iterator<String> it = singletonSet.iterator();
        it.next(); // first element
        it.next(); // should throw
    }

    @Test
    public void testIteratorOverEmptySetHasNoElements() {
        Iterator<Integer> it = emptySet.iterator();
        assertFalse(it.hasNext());
    }

    /* -------------------- toArray() -------------------- */

    @Test
    public void testToArrayOnEmptySet() {
        Object[] array = emptySet.toArray();
        assertNotNull(array);
        assertEquals(0, array.length);
    }

    @Test
    public void testToArrayOnSingletonSet() {
        Object[] array = singletonSet.toArray();
        assertArrayEquals(new Object[] {"value"}, array);
    }

    /* -------------------- toArray(T1[]) -------------------- */

    @Test
    public void testToArrayWithExactSizeArray() {
        String[] target = new String[1];
        String[] result = singletonSet.toArray(target);
        assertSame(target, result);
        assertEquals("value", result[0]);
    }

    @Test
    public void testToArrayWithLargerArray() {
        String[] target = new String[3];
        String[] result = singletonSet.toArray(target);
        assertSame(target, result);
        assertEquals("value", result[0]);
        assertNull(result[1]); // spec: null termination if length > 1
        assertNull(result[2]); // untouched but still null
    }

    @Test
    public void testToArrayWithZeroLengthArrayCreatesNewArray() {
        String[] target = new String[0];
        String[] result = singletonSet.toArray(target);
        assertNotSame(target, result);
        assertEquals(1, result.length);
        assertEquals("value", result[0]);
    }

    @Test
    public void testToArrayOnEmptySetReturnsPassedArrayUnmodified() {
        String[] target = new String[]{"unchanged"};
        String[] result = emptySet.toArray(target);
        assertSame(target, result);
        assertArrayEquals(new String[]{"unchanged"}, result);
    }

    /* -------------------- add() -------------------- */

    @Test
    public void testAddToEmptySetSucceeds() {
        assertTrue(emptySet.isEmpty());
        boolean added = emptySet.add(99);
        assertTrue(added);
        assertFalse(emptySet.isEmpty());
        assertEquals(1, emptySet.size());
        assertTrue(emptySet.contains(99));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddToNonEmptySetThrows() {
        singletonSet.add("another"); // already has an element
    }

    /* -------------------- remove() -------------------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAlwaysThrows() {
        singletonSet.remove("value");
    }

    /* -------------------- containsAll -------------------- */

    @Test
    public void testContainsAllTrueWhenSingletonMatches() {
        Collection<String> coll = Collections.singleton("value");
        assertTrue(singletonSet.containsAll(coll));
    }

    @Test
    public void testContainsAllFalseWhenSizeNotOne() {
        Collection<String> empty = Collections.emptyList();
        Collection<String> many = Arrays.asList("value", "other");
        assertFalse(singletonSet.containsAll(empty));
        assertFalse(singletonSet.containsAll(many));
    }

    @Test
    public void testContainsAllFalseWhenElementDiffers() {
        Collection<String> coll = Collections.singleton("other");
        assertFalse(singletonSet.containsAll(coll));
    }

    /* -------------------- addAll, retainAll, removeAll, clear -------------------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAllThrows() {
        singletonSet.addAll(Arrays.asList("a", "b"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRetainAllThrows() {
        singletonSet.retainAll(Collections.singleton("value"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAllThrows() {
        singletonSet.removeAll(Collections.singleton("value"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testClearThrows() {
        singletonSet.clear();
    }
}
