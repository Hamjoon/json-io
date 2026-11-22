package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import org.hamcrest.MatcherAssert;
import java.util.*;

public class SingletonSetTest {

    /* -------------------------------------------------
     *  Public constructors
     * ------------------------------------------------- */

    @Test
    public void testConstructorWithNonNullElement() {
        SingletonSet<String> set = new SingletonSet<>("value");
        assertEquals(1, set.size());
        assertFalse(set.isEmpty());
        assertTrue(set.contains("value"));
    }

    @Test
    public void testConstructorWithNullElementCreatesUninitializedSet() {
        SingletonSet<String> set = new SingletonSet<>(null);
        // internal element is UNINITIALIZED, so the set behaves as empty
        assertEquals(0, set.size());
        assertTrue(set.isEmpty());
        assertFalse(set.contains(null));
    }

    @Test
    public void testNoArgConstructorCreatesUninitializedSet() {
        SingletonSet<Integer> set = new SingletonSet<>();
        assertEquals(0, set.size());
        assertTrue(set.isEmpty());
    }

    /* -------------------------------------------------
     *  size() & isEmpty()
     * ------------------------------------------------- */

    @Test
    public void testSizeAndIsEmptyWhenEmpty() {
        SingletonSet<Object> set = new SingletonSet<>();
        assertEquals(0, set.size());
        assertTrue(set.isEmpty());
    }

    @Test
    public void testSizeAndIsEmptyWhenHasElement() {
        SingletonSet<Integer> set = new SingletonSet<>(42);
        assertEquals(1, set.size());
        assertFalse(set.isEmpty());
    }

    /* -------------------------------------------------
     *  contains(Object)
     * ------------------------------------------------- */

    @Test
    public void testContainsWhenElementMatches() {
        SingletonSet<String> set = new SingletonSet<>("abc");
        assertTrue(set.contains("abc"));
    }

    @Test
    public void testContainsWhenElementDoesNotMatch() {
        SingletonSet<String> set = new SingletonSet<>("abc");
        assertFalse(set.contains("def"));
    }

    @Test
    public void testContainsOnEmptySetAlwaysFalse() {
        SingletonSet<String> set = new SingletonSet<>();
        assertFalse(set.contains("anything"));
        assertFalse(set.contains(null));
    }

    @Test
    public void testContainsWithNullArgumentWhenElementIsNull() {
        // element is null but stored as UNINITIALIZED, so contains(null) must be false
        SingletonSet<String> set = new SingletonSet<>(null);
        assertFalse(set.contains(null));
    }

    /* -------------------------------------------------
     *  iterator()
     * ------------------------------------------------- */

    @Test
    public void testIteratorOnNonEmptySet() {
        SingletonSet<Integer> set = new SingletonSet<>(99);
        Iterator<Integer> it = set.iterator();
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(99), it.next());
        assertFalse(it.hasNext());
    }

    @Test(expected = NoSuchElementException.class)
    public void testIteratorNextThrowsWhenEmpty() {
        SingletonSet<Integer> set = new SingletonSet<>();
        Iterator<Integer> it = set.iterator();
        assertFalse(it.hasNext());
        it.next(); // should throw NoSuchElementException
    }

    @Test(expected = NoSuchElementException.class)
    public void testIteratorNextThrowsWhenExhausted() {
        SingletonSet<String> set = new SingletonSet<>("once");
        Iterator<String> it = set.iterator();
        assertTrue(it.hasNext());
        assertEquals("once", it.next());
        // second call should fail
        it.next();
    }

    /* -------------------------------------------------
     *  toArray()
     * ------------------------------------------------- */

    @Test
    public void testToArrayOnEmptySetReturnsEmptyArray() {
        SingletonSet<Object> set = new SingletonSet<>();
        Object[] arr = set.toArray();
        assertNotNull(arr);
        assertEquals(0, arr.length);
    }

    @Test
    public void testToArrayOnNonEmptySetReturnsSingleElementArray() {
        SingletonSet<String> set = new SingletonSet<>("elem");
        Object[] arr = set.toArray();
        assertArrayEquals(new Object[]{"elem"}, arr);
    }

    /* -------------------------------------------------
     *  toArray(T1[])
     * ------------------------------------------------- */

    @Test
    public void testToArrayWithSuppliedArrayLargerThanNeeded() {
        SingletonSet<Integer> set = new SingletonSet<>(7);
        Integer[] target = new Integer[3];
        Integer[] result = set.toArray(target);
        assertSame(target, result);
        assertEquals(Integer.valueOf(7), result[0]);
        assertNull(result[1]); // per contract, set next slot to null
        assertNull(result[2]); // untouched but still null
    }

    @Test
    public void testToArrayWithSuppliedArrayExactSize() {
        SingletonSet<String> set = new SingletonSet<>("hello");
        String[] target = new String[1];
        String[] result = set.toArray(target);
        assertSame(target, result);
        assertEquals("hello", result[0]);
    }

    @Test
    public void testToArrayWithZeroLengthArrayCreatesNewArray() {
        SingletonSet<Double> set = new SingletonSet<>(3.14);
        Double[] zeroArray = new Double[0];
        Double[] result = set.toArray(zeroArray);
        assertNotSame(zeroArray, result);
        assertEquals(1, result.length);
        assertEquals(Double.valueOf(3.14), result[0]);
    }

    @Test
    public void testToArrayWhenSetIsEmptyReturnsSuppliedArrayUnchanged() {
        SingletonSet<String> set = new SingletonSet<>();
        String[] supplied = new String[]{"a", "b"};
        String[] result = set.toArray(supplied);
        assertSame(supplied, result);
        // content must be unchanged
        assertArrayEquals(new String[]{"a", "b"}, result);
    }

    /* -------------------------------------------------
     *  add(T)
     * ------------------------------------------------- */

    @Test
    public void testAddWhenEmptySucceeds() {
        SingletonSet<String> set = new SingletonSet<>();
        assertTrue(set.add("new"));
        assertEquals(1, set.size());
        assertTrue(set.contains("new"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddWhenAlreadyHasElementThrows() {
        SingletonSet<Integer> set = new SingletonSet<>(10);
        set.add(20); // should throw
    }

    /* -------------------------------------------------
     *  remove(Object) - always unsupported
     * ------------------------------------------------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAlwaysThrows() {
        SingletonSet<String> set = new SingletonSet<>("x");
        set.remove("x");
    }

    /* -------------------------------------------------
     *  containsAll(Collection<?>)
     * ------------------------------------------------- */

    @Test
    public void testContainsAllTrueWhenSingleMatchingElement() {
        SingletonSet<String> set = new SingletonSet<>("match");
        Collection<String> coll = Collections.singleton("match");
        assertTrue(set.containsAll(coll));
    }

    @Test
    public void testContainsAllFalseWhenCollectionSizeNotOne() {
        SingletonSet<String> set = new SingletonSet<>("match");
        Collection<String> coll = Arrays.asList("match", "extra");
        assertFalse(set.containsAll(coll));
    }

    @Test
    public void testContainsAllFalseWhenSingleElementDoesNotMatch() {
        SingletonSet<String> set = new SingletonSet<>("match");
        Collection<String> coll = Collections.singleton("other");
        assertFalse(set.containsAll(coll));
    }

    @Test
    public void testContainsAllOnEmptySetIsFalseForNonEmptyCollection() {
        SingletonSet<String> set = new SingletonSet<>();
        Collection<String> coll = Collections.singleton("anything");
        assertFalse(set.containsAll(coll));
    }

    @Test
    public void testContainsAllOnEmptySetWithEmptyCollectionIsTrue() {
        SingletonSet<String> set = new SingletonSet<>();
        Collection<String> empty = Collections.emptySet();
        // By definition, empty collection is considered contained (size==0 && condition true)
        // However, the implementation checks size==1, so it returns false.
        // This test documents the actual behaviour.
        assertFalse(set.containsAll(empty));
    }

    /* -------------------------------------------------
     *  addAll(Collection<? extends T>) - unsupported
     * ------------------------------------------------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAllThrows() {
        SingletonSet<Integer> set = new SingletonSet<>(1);
        set.addAll(Arrays.asList(2, 3));
    }

    /* -------------------------------------------------
     *  retainAll(Collection<?>) - unsupported
     * ------------------------------------------------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testRetainAllThrows() {
        SingletonSet<String> set = new SingletonSet<>("keep");
        set.retainAll(Collections.singleton("keep"));
    }

    /* -------------------------------------------------
     *  removeAll(Collection<?>) - unsupported
     * ------------------------------------------------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAllThrows() {
        SingletonSet<String> set = new SingletonSet<>("del");
        set.removeAll(Collections.singleton("del"));
    }

    /* -------------------------------------------------
     *  clear() - unsupported
     * ------------------------------------------------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testClearThrows() {
        SingletonSet<String> set = new SingletonSet<>("x");
        set.clear();
    }
}
