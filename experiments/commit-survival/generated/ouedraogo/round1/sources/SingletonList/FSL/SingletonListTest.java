package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;

public class SingletonListTest {

    /* ------------------------------------------------------------
     *  Construction and basic size / empty checks
     * ------------------------------------------------------------ */
    @Test
    public void testEmptyConstruction() {
        SingletonList<String> list = new SingletonList<>();
        assertEquals(0, list.size());
        assertTrue(list.isEmpty());
        assertArrayEquals(new Object[0], list.toArray());
    }

    @Test
    public void testNonNullConstruction() {
        SingletonList<String> list = new SingletonList<>("foo");
        assertEquals(1, list.size());
        assertFalse(list.isEmpty());
        assertEquals("foo", list.get(0));
        assertArrayEquals(new Object[]{"foo"}, list.toArray());
    }

    @Test
    public void testNullArgumentIsTreatedAsEmpty() {
        SingletonList<String> list = new SingletonList<>(null);
        assertEquals(0, list.size());
        assertTrue(list.isEmpty());
        // adding a non‑null element should then succeed
        assertTrue(list.add("bar"));
        assertEquals(1, list.size());
        assertEquals("bar", list.get(0));
    }

    /* ------------------------------------------------------------
     *  contains / indexOf / lastIndexOf
     * ------------------------------------------------------------ */
    @Test
    public void testContainsAndIndex() {
        SingletonList<String> list = new SingletonList<>("alpha");
        assertTrue(list.contains("alpha"));
        assertFalse(list.contains("beta"));
        assertEquals(0, list.indexOf("alpha"));
        assertEquals(0, list.lastIndexOf("alpha"));
        assertEquals(-1, list.indexOf("beta"));
        assertEquals(-1, list.lastIndexOf("beta"));
    }

    @Test
    public void testContainsWhenEmpty() {
        SingletonList<String> list = new SingletonList<>();
        assertFalse(list.contains("anything"));
        assertEquals(-1, list.indexOf("anything"));
    }

    /* ------------------------------------------------------------
     *  add & set behaviour
     * ------------------------------------------------------------ */
    @Test
    public void testAddWhenEmpty() {
        SingletonList<String> list = new SingletonList<>();
        assertTrue(list.add("one"));
        assertEquals(1, list.size());
        assertEquals("one", list.get(0));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddWhenAlreadyHasElement() {
        SingletonList<String> list = new SingletonList<>("first");
        list.add("second"); // should throw
    }

    @Test
    public void testSetReplacesElement() {
        SingletonList<String> list = new SingletonList<>("old");
        String old = list.set(0, "new");
        assertEquals("old", old);
        assertEquals("new", list.get(0));
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testSetInvalidIndex() {
        SingletonList<String> list = new SingletonList<>("x");
        list.set(1, "y");
    }

    /* ------------------------------------------------------------
     *  get bounds checking
     * ------------------------------------------------------------ */
    @Test(expected = IndexOutOfBoundsException.class)
    public void testGetInvalidIndexWhenEmpty() {
        SingletonList<String> list = new SingletonList<>();
        list.get(0);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testGetInvalidIndexWhenNotZero() {
        SingletonList<String> list = new SingletonList<>("z");
        list.get(1);
    }

    /* ------------------------------------------------------------
     *  toArray overloads
     * ------------------------------------------------------------ */
    @Test
    public void testToArrayObject() {
        SingletonList<Integer> list = new SingletonList<>(5);
        Object[] arr = list.toArray();
        assertArrayEquals(new Object[]{5}, arr);
    }

    @Test
    public void testToArrayGenericExactSize() {
        SingletonList<String> list = new SingletonList<>("a");
        String[] target = new String[1];
        String[] result = list.toArray(target);
        assertSame(target, result);
        assertArrayEquals(new String[]{"a"}, result);
    }

    @Test
    public void testToArrayGenericLargerArray() {
        SingletonList<String> list = new SingletonList<>("b");
        String[] target = new String[3];
        String[] result = list.toArray(target);
        assertSame(target, result);
        assertEquals("b", result[0]);
        assertNull(result[1]); // spec: set next element to null
        assertEquals("placeholder", target[2]); // unchanged element
        // verify the null placement only; we set a sentinel to detect no overwrite
        target[2] = "placeholder";
    }

    @Test
    public void testToArrayGenericZeroLength() {
        SingletonList<Integer> list = new SingletonList<>(42);
        Integer[] empty = new Integer[0];
        Integer[] result = list.toArray(empty);
        assertNotSame(empty, result);
        assertArrayEquals(new Integer[]{42}, result);
    }

    @Test
    public void testToArrayWhenEmpty() {
        SingletonList<String> list = new SingletonList<>();
        String[] arr = list.toArray(new String[2]);
        assertNull(arr[0]); // first element set to null per contract
        assertEquals("unused", arr[1]); // unchanged
        arr[1] = "unused";
    }

    /* ------------------------------------------------------------
     *  iterator and listIterator behaviour
     * ------------------------------------------------------------ */
    @Test
    public void testIteratorOverSingleton() {
        SingletonList<String> list = new SingletonList<>("elem");
        Iterator<String> it = list.iterator();
        assertTrue(it.hasNext());
        assertEquals("elem", it.next());
        assertFalse(it.hasNext());
        try {
            it.next();
            fail("Expected NoSuchElementException");
        } catch (NoSuchElementException ignored) { }
    }

    @Test
    public void testIteratorWhenEmpty() {
        SingletonList<String> list = new SingletonList<>();
        Iterator<String> it = list.iterator();
        assertFalse(it.hasNext());
    }

    @Test
    public void testListIteratorForwardAndBackward() {
        SingletonList<String> list = new SingletonList<>("x");
        ListIterator<String> li = list.listIterator();

        // forward
        assertTrue(li.hasNext());
        assertEquals(0, li.nextIndex());
        assertEquals("x", li.next());
        assertFalse(li.hasNext());
        assertEquals(1, li.nextIndex());

        // backward
        assertTrue(li.hasPrevious());
        assertEquals(0, li.previousIndex());
        assertEquals("x", li.previous());
        assertFalse(li.hasPrevious());
        assertEquals(-1, li.previousIndex());

        // illegal next after moving back to start
        assertTrue(li.hasNext());
        li.next(); // move to element again
        try {
            li.previous(); // move back
            li.previous(); // now out of bounds
            fail("Expected NoSuchElementException");
        } catch (NoSuchElementException ignored) { }
    }

    @Test
    public void testListIteratorSetUpdatesElement() {
        SingletonList<String> list = new SingletonList<>("old");
        ListIterator<String> li = list.listIterator();
        li.next(); // cursor now after element
        li.set("new");
        assertEquals("new", list.get(0));
    }

    @Test(expected = IllegalStateException.class)
    public void testListIteratorSetWithoutNext() {
        SingletonList<String> list = new SingletonList<>("foo");
        ListIterator<String> li = list.listIterator();
        li.set("bar"); // illegal because cursor not at 1
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testListIteratorRemoveUnsupported() {
        SingletonList<String> list = new SingletonList<>("z");
        ListIterator<String> li = list.listIterator();
        li.next();
        li.remove();
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testListIteratorAddUnsupported() {
        SingletonList<String> list = new SingletonList<>("z");
        ListIterator<String> li = list.listIterator();
        li.add("new");
    }

    @Test
    public void testListIteratorWithStartIndexZero() {
        SingletonList<String> list = new SingletonList<>("start");
        ListIterator<String> li = list.listIterator(0);
        assertTrue(li.hasNext());
    }

    @Test
    public void testListIteratorWithStartIndexOneOnNonEmpty() {
        SingletonList<String> list = new SingletonList<>("start");
        ListIterator<String> li = list.listIterator(1);
        assertFalse(li.hasNext());
        assertTrue(li.hasPrevious());
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testListIteratorStartIndexOneWhenEmpty() {
        SingletonList<String> list = new SingletonList<>();
        list.listIterator(1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testListIteratorInvalidStartIndex() {
        SingletonList<String> list = new SingletonList<>("a");
        list.listIterator(2);
    }

    /* ------------------------------------------------------------
     *  subList behaviour
     * ------------------------------------------------------------ */
    @Test
    public void testSubListEmptyWhenListIsEmpty() {
        SingletonList<String> list = new SingletonList<>();
        List<String> sub = list.subList(0, 0);
        assertTrue(sub.isEmpty());
        assertTrue(sub instanceof ArrayList);
    }

    @Test
    public void testSubListEmptyWhenFromEqualsToZeroOnNonEmpty() {
        SingletonList<String> list = new SingletonList<>("val");
        List<String> sub = list.subList(0, 0);
        assertTrue(sub.isEmpty());
    }

    @Test
    public void testSubListSingletonRange() {
        SingletonList<Integer> list = new SingletonList<>(99);
        List<Integer> sub = list.subList(0, 1);
        assertEquals(1, sub.size());
        assertEquals(Integer.valueOf(99), sub.get(0));
        assertTrue(sub instanceof java.util.Collections.SingletonList);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testSubListInvalidFromIndex() {
        SingletonList<String> list = new SingletonList<>("x");
        list.subList(1, 1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testSubListInvalidToIndex() {
        SingletonList<String> list = new SingletonList<>("x");
        list.subList(0, 2);
    }

    /* ------------------------------------------------------------
     *  equals and hashCode
     * ------------------------------------------------------------ */
    @Test
    public void testEqualsSameInstance() {
        SingletonList<String> list = new SingletonList<>("same");
        assertTrue(list.equals(list));
    }

    @Test
    public void testEqualsWithOtherSingletonListSameElement() {
        SingletonList<String> a = new SingletonList<>("val");
        SingletonList<String> b = new SingletonList<>("val");
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void testEqualsWithOtherSingletonListDifferentElement() {
        SingletonList<String> a = new SingletonList<>("a");
        SingletonList<String> b = new SingletonList<>("b");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsWithStandardList() {
        SingletonList<String> singleton = new SingletonList<>("x");
        List<String> std = Collections.singletonList("x");
        assertTrue(singleton.equals(std));
        assertTrue(std.equals(singleton)); // standard list's equals works both ways
    }

    @Test
    public void testEqualsWithEmptyLists() {
        SingletonList<String> emptySingleton = new SingletonList<>();
        List<String> emptyStd = Collections.emptyList();
        assertTrue(emptySingleton.equals(emptyStd));
        assertTrue(emptyStd.equals(emptySingleton));
    }

    @Test
    public void testEqualsWithNonListObject() {
        SingletonList<String> list = new SingletonList<>("foo");
        assertFalse(list.equals("foo"));
    }

    @Test
    public void testHashCodeWhenEmpty() {
        SingletonList<String> list = new SingletonList<>();
        assertEquals(1, list.hashCode());
    }

    @Test
    public void testHashCodeWhenNonEmpty() {
        SingletonList<String> list = new SingletonList<>("hash");
        int expected = Arrays.hashCode(new Object[]{"hash"});
        assertEquals(expected, list.hashCode());
    }

    /* ------------------------------------------------------------
     *  Unsupported operations delegating to exception
     * ------------------------------------------------------------ */
    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveUnsupported() {
        SingletonList<String> list = new SingletonList<>("x");
        list.remove("x");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAllUnsupported() {
        SingletonList<String> list = new SingletonList<>("x");
        list.addAll(Arrays.asList("a", "b"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAllAtIndexUnsupported() {
        SingletonList<String> list = new SingletonList<>("x");
        list.addAll(0, Arrays.asList("a"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAllUnsupported() {
        SingletonList<String> list = new SingletonList<>("x");
        list.removeAll(Collections.singleton("x"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRetainAllUnsupported() {
        SingletonList<String> list = new SingletonList<>("x");
        list.retainAll(Collections.singleton("x"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testClearUnsupported() {
        SingletonList<String> list = new SingletonList<>("x");
        list.clear();
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAtIndexUnsupported() {
        SingletonList<String> list = new SingletonList<>("x");
        list.add(0, "y");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAtIndexUnsupported() {
        SingletonList<String> list = new SingletonList<>("x");
        list.remove(0);
    }
}
