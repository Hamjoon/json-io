package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class SingletonSetTest {

    @Test
    public void testConstructorWithNonNullElement() {
        SingletonSet<String> set = new SingletonSet<>("hello");
        assertEquals(1, set.size());
        assertFalse(set.isEmpty());
        assertTrue(set.contains("hello"));
    }

    @Test
    public void testConstructorWithNullElementTreatsAsUninitialized() {
        SingletonSet<String> set = new SingletonSet<>(null);
        assertEquals(0, set.size());
        assertTrue(set.isEmpty());
        assertFalse(set.contains(null));
    }

    @Test
    public void testDefaultConstructorIsEmpty() {
        SingletonSet<Integer> set = new SingletonSet<>();
        assertEquals(0, set.size());
        assertTrue(set.isEmpty());
    }

    @Test
    public void testAddToEmptySetSucceeds() {
        SingletonSet<Integer> set = new SingletonSet<>();
        boolean added = set.add(42);
        assertTrue(added);
        assertEquals(1, set.size());
        assertFalse(set.isEmpty());
        assertTrue(set.contains(42));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddToNonEmptySetThrows() {
        SingletonSet<String> set = new SingletonSet<>("first");
        set.add("second"); // should throw
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAlwaysThrows() {
        SingletonSet<String> set = new SingletonSet<>("elem");
        set.remove("elem");
    }

    @Test
    public void testIteratorBehaviourWhenNonEmpty() {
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
    public void testIteratorNextCalledTwiceThrows() {
        SingletonSet<Integer> set = new SingletonSet<>(7);
        Iterator<Integer> it = set.iterator();
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(7), it.next());
        // second call should fail
        it.next();
    }

    @Test
    public void testToArrayWhenEmpty() {
        SingletonSet<String> set = new SingletonSet<>();
        Object[] arr = set.toArray();
        assertNotNull(arr);
        assertEquals(0, arr.length);
    }

    @Test
    public void testToArrayWhenNonEmpty() {
        SingletonSet<String> set = new SingletonSet<>("value");
        Object[] arr = set.toArray();
        assertArrayEquals(new Object[]{"value"}, arr);
    }

    @Test
    public void testGenericToArrayWithExactSizeArray() {
        SingletonSet<String> set = new SingletonSet<>("foo");
        String[] supplied = new String[1];
        String[] result = set.toArray(supplied);
        assertSame(supplied, result);
        assertEquals("foo", result[0]);
    }

    @Test
    public void testGenericToArrayWithLargerArray() {
        SingletonSet<Integer> set = new SingletonSet<>(99);
        Integer[] supplied = new Integer[3];
        Integer[] result = set.toArray(supplied);
        assertSame(supplied, result);
        assertEquals(Integer.valueOf(99), result[0]);
        assertNull(result[1]); // per contract, null terminator
        assertNull(result[2]); // untouched slot remains null
    }

    @Test
    public void testGenericToArrayWithZeroLengthArray() {
        SingletonSet<String> set = new SingletonSet<>("bar");
        String[] empty = new String[0];
        String[] result = set.toArray(empty);
        assertNotSame(empty, result);
        assertEquals(1, result.length);
        assertEquals("bar", result[0]);
    }

    @Test
    public void testGenericToArrayWhenSetEmptyReturnsSuppliedArray() {
        SingletonSet<String> set = new SingletonSet<>();
        String[] supplied = new String[]{"a", "b"};
        String[] result = set.toArray(supplied);
        assertSame(supplied, result);
        // contents unchanged
        assertArrayEquals(new String[]{"a", "b"}, result);
    }

    @Test
    public void testContainsAllTrueCase() {
        SingletonSet<String> set = new SingletonSet<>("x");
        Collection<String> coll = new ArrayList<>();
        coll.add("x");
        assertTrue(set.containsAll(coll));
    }

    @Test
    public void testContainsAllFalseWhenSizeMismatch() {
        SingletonSet<String> set = new SingletonSet<>("x");
        Collection<String> coll = new ArrayList<>();
        coll.add("x");
        coll.add("y");
        assertFalse(set.containsAll(coll));
    }

    @Test
    public void testContainsAllFalseWhenElementMissing() {
        SingletonSet<String> set = new SingletonSet<>("x");
        Collection<String> coll = new ArrayList<>();
        coll.add("y");
        assertFalse(set.containsAll(coll));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAllThrows() {
        SingletonSet<String> set = new SingletonSet<>("a");
        Collection<String> coll = new ArrayList<>();
        coll.add("b");
        set.addAll(coll);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRetainAllThrows() {
        SingletonSet<String> set = new SingletonSet<>("a");
        Collection<String> coll = new ArrayList<>();
        coll.add("a");
        set.retainAll(coll);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAllThrows() {
        SingletonSet<String> set = new SingletonSet<>("a");
        Collection<String> coll = new ArrayList<>();
        coll.add("a");
        set.removeAll(coll);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testClearThrows() {
        SingletonSet<String> set = new SingletonSet<>("a");
        set.clear();
    }

    @Test
    public void testAddNullElementAndSubsequentBehavior() {
        SingletonSet<String> set = new SingletonSet<>();
        assertTrue(set.add(null));
        // size reflects the added null
        assertEquals(1, set.size());
        // contains(null) will throw NPE because of element.equals(null)
        // Verify that behavior explicitly
        try {
            set.contains(null);
            fail("Expected NullPointerException when calling contains(null) after adding null");
        } catch (NullPointerException expected) {
            // expected path
        }
        // iterator should still return null as element
        Iterator<String> it = set.iterator();
        assertTrue(it.hasNext());
        assertNull(it.next());
    }

    @Test
    public void testToStringNotImplementedButObjectMethodsWork() {
        SingletonSet<String> set = new SingletonSet<>("test");
        // Ensure that set's hashCode and equals (inherited from Object) behave normally
        assertNotEquals(0, set.hashCode());
        assertNotEquals(set, new Object());
    }
}
