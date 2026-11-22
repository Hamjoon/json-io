package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SingletonSetTest {

    @Test
    public void testEmptySetBehavior() {
        SingletonSet<String> set = new SingletonSet<>();
        assertEquals(0, set.size());
        assertTrue(set.isEmpty());
        assertFalse(set.contains("anything"));
        assertArrayEquals(new Object[0], set.toArray());

        Iterator<String> it = set.iterator();
        assertFalse(it.hasNext());
        try {
            it.next();
            fail("Expected NoSuchElementException for empty iterator");
        } catch (NoSuchElementException e) {
            // expected
        }
    }

    @Test
    public void testConstructorWithElement() {
        SingletonSet<String> set = new SingletonSet<>("hello");
        assertEquals(1, set.size());
        assertFalse(set.isEmpty());
        assertTrue(set.contains("hello"));
        assertFalse(set.contains("world"));
        assertArrayEquals(new Object[] { "hello" }, set.toArray());

        // iterator returns the single element
        Iterator<String> it = set.iterator();
        assertTrue(it.hasNext());
        assertEquals("hello", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    public void testConstructorWithNullTreatsAsEmpty() {
        SingletonSet<String> set = new SingletonSet<>(null);
        // null is treated as UNINITIALIZED, i.e., empty set
        assertEquals(0, set.size());
        assertTrue(set.isEmpty());
        assertFalse(set.contains(null));
    }

    @Test
    public void testAddWhenEmpty() {
        SingletonSet<String> set = new SingletonSet<>();
        assertTrue(set.add("one"));
        assertEquals(1, set.size());
        assertTrue(set.contains("one"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddWhenNotEmptyThrows() {
        SingletonSet<String> set = new SingletonSet<>("first");
        set.add("second"); // should throw
    }

    @Test
    public void testAddNullWhenEmpty() {
        SingletonSet<String> set = new SingletonSet<>();
        assertTrue(set.add(null)); // allowed, element becomes null
        assertEquals(1, set.size());
        // contains(null) will throw NPE because implementation calls element.equals(o)
        try {
            set.contains(null);
            fail("Expected NullPointerException when calling contains(null) after adding null");
        } catch (NullPointerException e) {
            // expected
        }
    }

    @Test
    public void testIteratorRemoveUnsupported() {
        SingletonSet<String> set = new SingletonSet<>("x");
        Iterator<String> it = set.iterator();
        assertTrue(it.hasNext());
        it.next();
        try {
            it.remove();
            fail("Expected UnsupportedOperationException from iterator.remove()");
        } catch (UnsupportedOperationException e) {
            // expected
        }
    }

    @Test
    public void testToArrayTypedArrayExactSize() {
        SingletonSet<Integer> set = new SingletonSet<>(42);
        Integer[] target = new Integer[1];
        Integer[] result = set.toArray(target);
        assertSame(target, result);
        assertEquals(Integer.valueOf(42), result[0]);
    }

    @Test
    public void testToArrayTypedArrayLongerThanNeeded() {
        SingletonSet<String> set = new SingletonSet<>("abc");
        String[] target = new String[3];
        target[0] = "old0";
        target[1] = "old1";
        target[2] = "old2";

        String[] result = set.toArray(target);
        // result should be the same array, first element replaced, second set to null, third unchanged
        assertSame(target, result);
        assertEquals("abc", result[0]);
        assertNull(result[1]);
        assertEquals("old2", result[2]);
    }

    @Test
    public void testToArrayTypedArrayZeroLength() {
        SingletonSet<String> set = new SingletonSet<>("z");
        String[] empty = new String[0];
        String[] result = set.toArray(empty);
        assertNotSame(empty, result);
        assertEquals(1, result.length);
        assertEquals("z", result[0]);
    }

    @Test
    public void testContainsAllTrue() {
        SingletonSet<String> set = new SingletonSet<>("only");
        Collection<String> coll = Collections.singletonList("only");
        assertTrue(set.containsAll(coll));
    }

    @Test
    public void testContainsAllFalseSizeMismatch() {
        SingletonSet<String> set = new SingletonSet<>("only");
        Collection<String> coll = Arrays.asList("only", "extra");
        assertFalse(set.containsAll(coll));
    }

    @Test
    public void testContainsAllFalseContentMismatch() {
        SingletonSet<String> set = new SingletonSet<>("only");
        Collection<String> coll = Collections.singletonList("different");
        assertFalse(set.containsAll(coll));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveUnsupported() {
        SingletonSet<String> set = new SingletonSet<>("x");
        set.remove("x");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAllUnsupported() {
        SingletonSet<String> set = new SingletonSet<>("x");
        set.addAll(Arrays.asList("a", "b"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRetainAllUnsupported() {
        SingletonSet<String> set = new SingletonSet<>("x");
        set.retainAll(Collections.singleton("x"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAllUnsupported() {
        SingletonSet<String> set = new SingletonSet<>("x");
        set.removeAll(Collections.singleton("x"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testClearUnsupported() {
        SingletonSet<String> set = new SingletonSet<>("x");
        set.clear();
    }
}
