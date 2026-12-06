package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import org.junit.Before;
import java.util.*;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SingletonListTest {

    // ----------------------------------------------------------------------
    // Public methods extracted from SingletonList
    // ----------------------------------------------------------------------
    // Constructors
    //   SingletonList(T element)
    //   SingletonList()
    //
    // size()
    // isEmpty()
    // contains(Object o)
    // iterator()
    // toArray()
    // <T1> T1[] toArray(T1[] a)
    // add(T t)
    // remove(Object o)
    // containsAll(Collection<?> c)
    // addAll(Collection<? extends T> c)
    // addAll(int index, Collection<? extends T> c)
    // removeAll(Collection<?> c)
    // retainAll(Collection<?> c)
    // clear()
    // get(int index)
    // set(int index, T element)
    // add(int index, T element)
    // remove(int index)
    // indexOf(Object o)
    // lastIndexOf(Object o)
    // listIterator()
    // listIterator(int index)
    // subList(int fromIndex, int toIndex)
    // equals(Object o)
    // hashCode()

    // ----------------------------------------------------------------------
    // Basic functionality tests
    // ----------------------------------------------------------------------
    @Test
    public void testEmptyListSizeAndIsEmpty() {
        SingletonList<String> list = new SingletonList<>();
        assertEquals(0, list.size());
        assertTrue(list.isEmpty());
    }

    @Test
    public void testSingletonCreationAndSize() {
        SingletonList<String> list = new SingletonList<>("foo");
        assertEquals(1, list.size());
        assertFalse(list.isEmpty());
        assertEquals("foo", list.get(0));
    }

    @Test
    public void testContains() {
        SingletonList<Integer> list = new SingletonList<>(42);
        assertTrue(list.contains(42));
        assertFalse(list.contains(99));
    }

    @Test
    public void testIteratorOnEmptyList() {
        SingletonList<String> list = new SingletonList<>();
        Iterator<String> it = list.iterator();
        assertFalse(it.hasNext());
        try {
            it.next();
            fail("Expected NoSuchElementException");
        } catch (NoSuchElementException e) {
            // expected
        }
    }

    @Test
    public void testIteratorOnSingleton() {
        SingletonList<String> list = new SingletonList<>("bar");
        Iterator<String> it = list.iterator();
        assertTrue(it.hasNext());
        assertEquals("bar", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    public void testToArrayEmpty() {
        SingletonList<String> list = new SingletonList<>();
        Object[] arr = list.toArray();
        assertEquals(0, arr.length);
    }

    @Test
    public void testToArraySingleton() {
        SingletonList<String> list = new SingletonList<>("baz");
        Object[] arr = list.toArray();
        assertArrayEquals(new Object[]{"baz"}, arr);
    }

    @Test
    public void testAddWhenEmpty() {
        SingletonList<String> list = new SingletonList<>();
        assertTrue(list.add("first"));
        assertEquals(1, list.size());
        assertEquals("first", list.get(0));
    }

    @Test
    public void testAddWhenAlreadyHasElementThrows() {
        SingletonList<String> list = new SingletonList<>("one");
        try {
            list.add("two");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            // expected
        }
    }

    @Test
    public void testGetValidAndInvalidIndex() {
        SingletonList<String> list = new SingletonList<>("elem");
        assertEquals("elem", list.get(0));
        try {
            list.get(1);
            fail("Expected IndexOutOfBoundsException");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }
    }

    @Test
    public void testSetReplacesElementAndReturnsOld() {
        SingletonList<String> list = new SingletonList<>("old");
        String old = list.set(0, "new");
        assertEquals("old", old);
        assertEquals("new", list.get(0));
    }

    @Test
    public void testSetInvalidIndexThrows() {
        SingletonList<String> list = new SingletonList<>("x");
        try {
            list.set(1, "y");
            fail("Expected IndexOutOfBoundsException");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }
    }

    @Test
    public void testIndexOfAndLastIndexOf() {
        SingletonList<String> list = new SingletonList<>("value");
        assertEquals(0, list.indexOf("value"));
        assertEquals(0, list.lastIndexOf("value"));
        assertEquals(-1, list.indexOf("other"));
    }

    @Test
    public void testEqualsAndHashCode() {
        SingletonList<String> a = new SingletonList<>("same");
        SingletonList<String> b = new SingletonList<>("same");
        List<String> javaSingleton = Collections.singletonList("same");
        assertTrue(a.equals(b));
        assertTrue(a.equals(javaSingleton));
        assertEquals(b.hashCode(), a.hashCode());
        assertEquals(javaSingleton.hashCode(), a.hashCode());

        SingletonList<String> c = new SingletonList<>("different");
        assertFalse(a.equals(c));
        assertFalse(a.equals("not a list"));
    }

    // ----------------------------------------------------------------------
    // Edge‑case and exception handling tests
    // ----------------------------------------------------------------------
    @Test
    public void testConstructorWithNullTreatsAsUninitialized() {
        SingletonList<String> list = new SingletonList<>(null);
        assertEquals(0, list.size());
        assertTrue(list.isEmpty());
    }

    @Test
    public void testToArrayWithSuppliedArrayLargerThanNeeded() {
        SingletonList<Integer> list = new SingletonList<>(7);
        Integer[] a = new Integer[3];
        Integer[] result = list.toArray(a);
        assertSame(a, result);
        assertArrayEquals(new Integer[]{7, null, null}, result);
    }

    @Test
    public void testToArrayWithSuppliedArrayExactSize() {
        SingletonList<Integer> list = new SingletonList<>(9);
        Integer[] a = new Integer[1];
        Integer[] result = list.toArray(a);
        assertSame(a, result);
        assertArrayEquals(new Integer[]{9}, result);
    }

    @Test
    public void testToArrayWithSuppliedArrayZeroLengthCreatesNewArray() {
        SingletonList<String> list = new SingletonList<>("z");
        String[] a = new String[0];
        String[] result = list.toArray(a);
        assertNotSame(a, result);
        assertArrayEquals(new String[]{"z"}, result);
    }

    @Test
    public void testToArrayOnEmptyListWithPrepopulatedArray() {
        SingletonList<String> list = new SingletonList<>();
        String[] a = new String[]{"placeholder"};
        String[] result = list.toArray(a);
        assertSame(a, result);
        assertNull(a[0]); // first element set to null per contract
    }

    @Test
    public void testListIteratorStartAtZero() {
        SingletonList<String> list = new SingletonList<>("it");
        ListIterator<String> it = list.listIterator(0);
        assertTrue(it.hasNext());
        assertEquals("it", it.next());
        assertFalse(it.hasNext());
        assertTrue(it.hasPrevious());
        assertEquals("it", it.previous());
        assertFalse(it.hasPrevious());
    }

    @Test
    public void testListIteratorStartAtOneOnNonEmptyList() {
        SingletonList<String> list = new SingletonList<>("it2");
        ListIterator<String> it = list.listIterator(1);
        assertFalse(it.hasNext());
        assertTrue(it.hasPrevious());
        assertEquals("it2", it.previous());
        assertTrue(it.hasNext());
    }

    @Test
    public void testListIteratorInvalidStartIndexThrows() {
        SingletonList<String> list = new SingletonList<>("x");
        try {
            list.listIterator(2);
            fail("Expected IndexOutOfBoundsException");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }
        SingletonList<String> empty = new SingletonList<>();
        try {
            empty.listIterator(1);
            fail("Expected IndexOutOfBoundsException for empty list");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }
    }

    @Test
    public void testListIteratorSetMethodValidState() {
        SingletonList<String> list = new SingletonList<>("orig");
        ListIterator<String> it = list.listIterator();
        assertEquals("orig", it.next());
        it.set("changed");
        assertEquals("changed", list.get(0));
    }

    @Test
    public void testListIteratorSetMethodIllegalStateThrows() {
        SingletonList<String> list = new SingletonList<>("a");
        ListIterator<String> it = list.listIterator();
        try {
            it.set("b");
            fail("Expected IllegalStateException because next() not called");
        } catch (IllegalStateException e) {
            // expected
        }
    }

    @Test
    public void testSubListEmptyListReturnsEmptyList() {
        SingletonList<String> empty = new SingletonList<>();
        List<String> sub = empty.subList(0, 0);
        assertTrue(sub.isEmpty());
    }

    @Test
    public void testSubListSingletonValidRange() {
        SingletonList<String> list = new SingletonList<>("only");
        List<String> sub = list.subList(0, 1);
        assertEquals(1, sub.size());
        assertEquals("only", sub.get(0));
    }

    @Test
    public void testSubListInvalidRangesThrow() {
        SingletonList<String> list = new SingletonList<>("val");
        try {
            list.subList(1, 1);
            fail("Expected IndexOutOfBoundsException");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }
        try {
            list.subList(0, 2);
            fail("Expected IndexOutOfBoundsException");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }
    }

    @Test
    public void testUnsupportedOperationsThrow() {
        SingletonList<String> list = new SingletonList<>("x");
        // remove(Object)
        try {
            list.remove("x");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            // expected
        }
        // addAll
        try {
            list.addAll(Arrays.asList("a", "b"));
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            // expected
        }
        // addAll at index
        try {
            list.addAll(0, Arrays.asList("c"));
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            // expected
        }
        // removeAll
        try {
            list.removeAll(Collections.singleton("x"));
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            // expected
        }
        // retainAll
        try {
            list.retainAll(Collections.singleton("x"));
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            // expected
        }
        // clear
        try {
            list.clear();
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            // expected
        }
        // add(int, T)
        try {
            list.add(0, "y");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            // expected
        }
        // remove(int)
        try {
            list.remove(0);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            // expected
        }
    }

    @Test
    public void testContainsAllEdgeCases() {
        SingletonList<String> list = new SingletonList<>("one");
        Collection<String> singleMatch = Collections.singleton("one");
        Collection<String> singleNoMatch = Collections.singleton("two");
        Collection<String> multi = Arrays.asList("one", "two");

        assertTrue(list.containsAll(singleMatch));
        assertFalse(list.containsAll(singleNoMatch));
        assertFalse(list.containsAll(multi)); // size != 1 => false
    }
}
