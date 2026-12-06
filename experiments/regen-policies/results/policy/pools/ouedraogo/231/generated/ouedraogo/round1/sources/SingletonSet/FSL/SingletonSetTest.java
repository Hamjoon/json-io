package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.ArrayList;

public class SingletonSetTest {

    // ----------------------------------------------------------------------
    // Construction and basic state queries
    // ----------------------------------------------------------------------
    @Test
    public void testEmptySetCreatedWithNoArgConstructor() {
        SingletonSet<String> set = new SingletonSet<>();
        assertEquals(0, set.size());
        assertTrue(set.isEmpty());
        assertFalse(set.contains("anything"));
        assertArrayEquals(new Object[0], set.toArray());
    }

    @Test
    public void testEmptySetCreatedWithNullArgument() {
        SingletonSet<String> set = new SingletonSet<>(null);
        // null is treated as UNINITIALIZED, therefore the set is empty
        assertEquals(0, set.size());
        assertTrue(set.isEmpty());
        assertFalse(set.contains(null));
    }

    @Test
    public void testNonEmptySetCreatedWithValue() {
        SingletonSet<Integer> set = new SingletonSet<>(42);
        assertEquals(1, set.size());
        assertFalse(set.isEmpty());
        assertTrue(set.contains(42));
        assertFalse(set.contains(99));
        assertArrayEquals(new Object[]{42}, set.toArray());
    }

    // ----------------------------------------------------------------------
    // add() behaviour
    // ----------------------------------------------------------------------
    @Test
    public void testAddToEmptySetSucceeds() {
        SingletonSet<String> set = new SingletonSet<>();
        assertTrue(set.add("hello"));
        assertEquals(1, set.size());
        assertTrue(set.contains("hello"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddToNonEmptySetThrows() {
        SingletonSet<String> set = new SingletonSet<>("first");
        // second add should fail
        set.add("second");
    }

    // ----------------------------------------------------------------------
    // remove() – always unsupported
    // ----------------------------------------------------------------------
    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveThrows() {
        SingletonSet<String> set = new SingletonSet<>("x");
        set.remove("x");
    }

    // ----------------------------------------------------------------------
    // iterator() behaviour
    // ----------------------------------------------------------------------
    @Test
    public void testIteratorOnNonEmptySet() {
        SingletonSet<String> set = new SingletonSet<>("item");
        Iterator<String> it = set.iterator();
        assertTrue(it.hasNext());
        assertEquals("item", it.next());
        assertFalse(it.hasNext());
    }

    @Test(expected = NoSuchElementException.class)
    public void testIteratorNextWhenEmptyThrows() {
        SingletonSet<String> set = new SingletonSet<>();
        Iterator<String> it = set.iterator();
        assertFalse(it.hasNext());
        it.next(); // should throw
    }

    @Test(expected = NoSuchElementException.class)
    public void testIteratorNextWhenExhaustedThrows() {
        SingletonSet<Integer> set = new SingletonSet<>(7);
        Iterator<Integer> it = set.iterator();
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(7), it.next());
        assertFalse(it.hasNext());
        it.next(); // second call must throw
    }

    // ----------------------------------------------------------------------
    // toArray() without argument
    // ----------------------------------------------------------------------
    @Test
    public void testToArrayEmpty() {
        SingletonSet<String> set = new SingletonSet<>();
        Object[] arr = set.toArray();
        assertEquals(0, arr.length);
    }

    @Test
    public void testToArrayNonEmpty() {
        SingletonSet<String> set = new SingletonSet<>("value");
        Object[] arr = set.toArray();
        assertArrayEquals(new Object[]{"value"}, arr);
    }

    // ----------------------------------------------------------------------
    // toArray(T[] a) overload – various array lengths
    // ----------------------------------------------------------------------
    @Test
    public void testToArrayWithSuppliedArrayLargerThanZero() {
        SingletonSet<String> set = new SingletonSet<>("abc");
        String[] supplied = new String[2];
        String[] result = set.toArray(supplied);
        // result should be the same array instance
        assertSame(supplied, result);
        assertEquals("abc", result[0]);
        // second element must be cleared to null per contract
        assertNull(result[1]);
    }

    @Test
    public void testToArrayWithSuppliedArrayExactSize() {
        SingletonSet<Integer> set = new SingletonSet<>(123);
        Integer[] supplied = new Integer[1];
        Integer[] result = set.toArray(supplied);
        assertSame(supplied, result);
        assertEquals(Integer.valueOf(123), result[0]);
    }

    @Test
    public void testToArrayWithSuppliedArrayZeroLengthCreatesNewArray() {
        SingletonSet<String> set = new SingletonSet<>("z");
        String[] supplied = new String[0];
        String[] result = set.toArray(supplied);
        // result must be a new array of length 1, not the supplied zero‑length array
        assertNotSame(supplied, result);
        assertEquals(1, result.length);
        assertEquals("z", result[0]);
    }

    @Test
    public void testToArrayOnEmptySetReturnsSuppliedArrayUnchanged() {
        SingletonSet<String> set = new SingletonSet<>();
        String[] supplied = new String[]{"placeholder"};
        String[] result = set.toArray(supplied);
        // contract: returns the supplied array unchanged
        assertSame(supplied, result);
        assertEquals("placeholder", result[0]);
    }

    // ----------------------------------------------------------------------
    // containsAll – only true when collection size == 1 and contains the element
    // ----------------------------------------------------------------------
    @Test
    public void testContainsAllTrue() {
        SingletonSet<String> set = new SingletonSet<>("only");
        Collection<String> coll = new ArrayList<>();
        coll.add("only");
        assertTrue(set.containsAll(coll));
    }

    @Test
    public void testContainsAllFalseWhenDifferentElement() {
        SingletonSet<String> set = new SingletonSet<>("only");
        Collection<String> coll = new ArrayList<>();
        coll.add("different");
        assertFalse(set.containsAll(coll));
    }

    @Test
    public void testContainsAllFalseWhenSizeNotOne() {
        SingletonSet<String> set = new SingletonSet<>("only");
        Collection<String> coll = new ArrayList<>();
        coll.add("only");
        coll.add("extra");
        assertFalse(set.containsAll(coll));
    }

    // ----------------------------------------------------------------------
    // Unsupported bulk operations – all must throw UnsupportedOperationException
    // ----------------------------------------------------------------------
    @Test(expected = UnsupportedOperationException.class)
    public void testAddAllThrows() {
        SingletonSet<String> set = new SingletonSet<>("x");
        Collection<String> other = new ArrayList<>();
        other.add("y");
        set.addAll(other);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRetainAllThrows() {
        SingletonSet<String> set = new SingletonSet<>("x");
        Collection<String> other = new ArrayList<>();
        set.retainAll(other);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAllThrows() {
        SingletonSet<String> set = new SingletonSet<>("x");
        Collection<String> other = new ArrayList<>();
        set.removeAll(other);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testClearThrows() {
        SingletonSet<String> set = new SingletonSet<>("x");
        set.clear();
    }

    // ----------------------------------------------------------------------
    // Additional edge cases for equals semantics in contains()
    // ----------------------------------------------------------------------
    @Test
    public void testContainsWithEqualObjectDifferentInstance() {
        SingletonSet<String> set = new SingletonSet<>(new String("same"));
        assertTrue(set.contains(new String("same"))); // equals() should succeed
    }

    @Test
    public void testContainsWithNullWhenElementIsNullIsFalse() {
        // Because null is treated as UNINITIALIZED, the set never contains null
        SingletonSet<String> set = new SingletonSet<>(null);
        assertFalse(set.contains(null));
    }

    @Test
    public void testContainsWhenElementIsNonNullAndArgumentIsNull() {
        SingletonSet<String> set = new SingletonSet<>("notnull");
        assertFalse(set.contains(null));
    }
}
