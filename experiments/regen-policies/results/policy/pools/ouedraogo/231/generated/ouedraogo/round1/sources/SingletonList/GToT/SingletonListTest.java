package com.cedarsoftware.io.util;

import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;

public class SingletonListTest {

    /* ----------------------------------------------------------------------
     *  Basic behavior tests (size, isEmpty, get, set, contains, etc.)
     * ---------------------------------------------------------------------- */

    @Test
    public void testSizeEmpty() {
        SingletonList<String> list = new SingletonList<>();
        assertEquals(0, list.size());
    }

    @Test
    public void testSizeNonEmpty() {
        SingletonList<String> list = new SingletonList<>("one");
        assertEquals(1, list.size());
    }

    @Test
    public void testIsEmptyTrue() {
        SingletonList<Integer> list = new SingletonList<>();
        assertTrue(list.isEmpty());
    }

    @Test
    public void testIsEmptyFalse() {
        SingletonList<Integer> list = new SingletonList<>(5);
        assertFalse(list.isEmpty());
    }

    @Test
    public void testContainsTrue() {
        SingletonList<String> list = new SingletonList<>("hello");
        assertTrue(list.contains("hello"));
    }

    @Test
    public void testContainsFalse() {
        SingletonList<String> list = new SingletonList<>("hello");
        assertFalse(list.contains("world"));
    }

    @Test
    public void testContainsWhenUninitialized() {
        SingletonList<String> list = new SingletonList<>();
        assertFalse(list.contains("anything"));
    }

    @Test
    public void testGetValid() {
        SingletonList<String> list = new SingletonList<>("value");
        assertEquals("value", list.get(0));
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testGetInvalidIndex() {
        SingletonList<String> list = new SingletonList<>("value");
        list.get(1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testGetWhenUninitialized() {
        SingletonList<String> list = new SingletonList<>();
        list.get(0);
    }

    @Test
    public void testSetValid() {
        SingletonList<String> list = new SingletonList<>("old");
        String old = list.set(0, "new");
        assertEquals("old", old);
        assertEquals("new", list.get(0));
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testSetInvalidIndex() {
        SingletonList<String> list = new SingletonList<>("old");
        list.set(1, "new");
    }

    @Test
    public void testIndexOfFound() {
        SingletonList<String> list = new SingletonList<>("item");
        assertEquals(0, list.indexOf("item"));
    }

    @Test
    public void testIndexOfNotFound() {
        SingletonList<String> list = new SingletonList<>("item");
        assertEquals(-1, list.indexOf("other"));
    }

    @Test
    public void testLastIndexOfFound() {
        SingletonList<String> list = new SingletonList<>("item");
        assertEquals(0, list.lastIndexOf("item"));
    }

    @Test
    public void testLastIndexOfNotFound() {
        SingletonList<String> list = new SingletonList<>("item");
        assertEquals(-1, list.lastIndexOf("other"));
    }

    /* ----------------------------------------------------------------------
     *  toArray() tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testToArrayEmpty() {
        SingletonList<String> list = new SingletonList<>();
        Object[] arr = list.toArray();
        assertEquals(0, arr.length);
    }

    @Test
    public void testToArrayNonEmpty() {
        SingletonList<String> list = new SingletonList<>("elem");
        Object[] arr = list.toArray();
        assertArrayEquals(new Object[]{"elem"}, arr);
    }

    @Test
    public void testToArrayGenericEmptyArray() {
        SingletonList<String> list = new SingletonList<>();
        String[] arr = list.toArray(new String[0]);
        assertEquals(0, arr.length);
    }

    @Test
    public void testToArrayGenericExactSizeArray() {
        SingletonList<String> list = new SingletonList<>("x");
        String[] arr = list.toArray(new String[1]);
        assertArrayEquals(new String[]{"x"}, arr);
    }

    @Test
    public void testToArrayGenericLargerArray() {
        SingletonList<String> list = new SingletonList<>("y");
        String[] arr = list.toArray(new String[3]);
        assertEquals("y", arr[0]);
        assertNull(arr[1]); // per implementation, second slot set to null
        assertNull(arr[2]); // untouched but should remain null
    }

    @Test
    public void testToArrayGenericWhenUninitializedAndArrayLargerThanZero() {
        SingletonList<String> list = new SingletonList<>();
        String[] arr = list.toArray(new String[2]);
        assertNull(arr[0]); // first element set to null per contract
        assertEquals(2, arr.length);
    }

    /* ----------------------------------------------------------------------
     *  add() and unsupported mutating methods
     * ---------------------------------------------------------------------- */

    @Test
    public void testAddWhenEmpty() {
        SingletonList<Integer> list = new SingletonList<>();
        assertTrue(list.add(10));
        assertEquals(1, list.size());
        assertEquals(Integer.valueOf(10), list.get(0));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddWhenAlreadyHasElement() {
        SingletonList<Integer> list = new SingletonList<>(1);
        list.add(2);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveUnsupported() {
        SingletonList<String> list = new SingletonList<>("a");
        list.remove("a");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAllUnsupported() {
        SingletonList<String> list = new SingletonList<>("a");
        list.addAll(Arrays.asList("b", "c"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAllAtIndexUnsupported() {
        SingletonList<String> list = new SingletonList<>("a");
        list.addAll(0, Arrays.asList("b"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAllUnsupported() {
        SingletonList<String> list = new SingletonList<>("a");
        list.removeAll(Collections.singleton("a"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRetainAllUnsupported() {
        SingletonList<String> list = new SingletonList<>("a");
        list.retainAll(Collections.singleton("a"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testClearUnsupported() {
        SingletonList<String> list = new SingletonList<>("a");
        list.clear();
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAtIndexUnsupported() {
        SingletonList<String> list = new SingletonList<>("a");
        list.add(0, "b");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAtIndexUnsupported() {
        SingletonList<String> list = new SingletonList<>("a");
        list.remove(0);
    }

    /* ----------------------------------------------------------------------
     *  containsAll() tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testContainsAllSingleMatching() {
        SingletonList<String> list = new SingletonList<>("match");
        Collection<String> coll = Collections.singleton("match");
        assertTrue(list.containsAll(coll));
    }

    @Test
    public void testContainsAllSingleNonMatching() {
        SingletonList<String> list = new SingletonList<>("match");
        Collection<String> coll = Collections.singleton("other");
        assertFalse(list.containsAll(coll));
    }

    @Test
    public void testContainsAllMultipleElements() {
        SingletonList<String> list = new SingletonList<>("match");
        Collection<String> coll = Arrays.asList("match", "extra");
        assertFalse(list.containsAll(coll));
    }

    /* ----------------------------------------------------------------------
     *  iterator() and ListIterator tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testIteratorHasNextWhenNonEmpty() {
        SingletonList<Integer> list = new SingletonList<>(42);
        Iterator<Integer> it = list.iterator();
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(42), it.next());
        assertFalse(it.hasNext());
    }

    @Test(expected = NoSuchElementException.class)
    public void testIteratorNextWhenEmpty() {
        SingletonList<Integer> list = new SingletonList<>();
        Iterator<Integer> it = list.iterator();
        it.next(); // should throw
    }

    @Test
    public void testListIteratorDefaultHasNextAndPrevious() {
        SingletonList<String> list = new SingletonList<>("elem");
        ListIterator<String> it = list.listIterator();
        assertTrue(it.hasNext());
        assertFalse(it.hasPrevious());
        assertEquals(0, it.nextIndex());
        assertEquals(-1, it.previousIndex());

        String val = it.next();
        assertEquals("elem", val);
        assertFalse(it.hasNext());
        assertTrue(it.hasPrevious());
        assertEquals(1, it.nextIndex());
        assertEquals(0, it.previousIndex());

        String prev = it.previous();
        assertEquals("elem", prev);
    }

    @Test
    public void testListIteratorWithIndexZero() {
        SingletonList<String> list = new SingletonList<>("z");
        ListIterator<String> it = list.listIterator(0);
        assertTrue(it.hasNext());
        assertEquals("z", it.next());
    }

    @Test
    public void testListIteratorWithIndexOneWhenNonEmpty() {
        SingletonList<String> list = new SingletonList<>("z");
        ListIterator<String> it = list.listIterator(1);
        assertFalse(it.hasNext());
        assertTrue(it.hasPrevious());
        assertEquals("z", it.previous());
    }

    @Test
    public void testListIteratorWithIndexOneWhenEmpty() {
        SingletonList<String> list = new SingletonList<>();
        ListIterator<String> it = list.listIterator(1);
        assertFalse(it.hasNext());
        assertFalse(it.hasPrevious());
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testListIteratorInvalidIndex() {
        SingletonList<String> list = new SingletonList<>("a");
        list.listIterator(2);
    }

    @Test(expected = NoSuchElementException.class)
    public void testListIteratorNextWhenNoElement() {
        SingletonList<String> list = new SingletonList<>();
        ListIterator<String> it = list.listIterator();
        it.next();
    }

    @Test(expected = NoSuchElementException.class)
    public void testListIteratorPreviousWhenAtStart() {
        SingletonList<String> list = new SingletonList<>("a");
        ListIterator<String> it = list.listIterator();
        it.previous();
    }

    @Test
    public void testListIteratorSetWhenCursorAfterNext() {
        SingletonList<String> list = new SingletonList<>("old");
        ListIterator<String> it = list.listIterator();
        it.next(); // move cursor to after element
        it.set("new");
        assertEquals("new", list.get(0));
    }

    @Test(expected = IllegalStateException.class)
    public void testListIteratorSetWithoutNext() {
        SingletonList<String> list = new SingletonList<>("old");
        ListIterator<String> it = list.listIterator();
        it.set("new"); // illegal state
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testListIteratorRemoveUnsupported() {
        SingletonList<String> list = new SingletonList<>("a");
        ListIterator<String> it = list.listIterator();
        it.next();
        it.remove();
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testListIteratorAddUnsupported() {
        SingletonList<String> list = new SingletonList<>("a");
        ListIterator<String> it = list.listIterator();
        it.add("b");
    }

    /* ----------------------------------------------------------------------
     *  subList() tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testSubListEmptyWhenUninitialized() {
        SingletonList<String> list = new SingletonList<>();
        List<String> sub = list.subList(0, 0);
        assertTrue(sub.isEmpty());
    }

    @Test
    public void testSubListEmptyWhenFromAndToZeroEvenIfInitialized() {
        SingletonList<String> list = new SingletonList<>("x");
        List<String> sub = list.subList(0, 0);
        assertTrue(sub.isEmpty());
    }

    @Test
    public void testSubListSingleton() {
        SingletonList<String> list = new SingletonList<>("only");
        List<String> sub = list.subList(0, 1);
        assertEquals(1, sub.size());
        assertEquals("only", sub.get(0));
        // Verify that the returned list is immutable (as per Collections.singletonList)
        try {
            sub.add("extra");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testSubListInvalidIndices() {
        SingletonList<String> list = new SingletonList<>("x");
        list.subList(1, 2);
    }

    /* ----------------------------------------------------------------------
     *  equals() and hashCode() tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testEqualsSameInstance() {
        SingletonList<Integer> list = new SingletonList<>(5);
        assertTrue(list.equals(list));
    }

    @Test
    public void testEqualsAnotherListSameContent() {
        SingletonList<Integer> list = new SingletonList<>(5);
        List<Integer> other = Collections.singletonList(5);
        assertTrue(list.equals(other));
    }

    @Test
    public void testEqualsAnotherListDifferentContent() {
        SingletonList<Integer> list = new SingletonList<>(5);
        List<Integer> other = Collections.singletonList(6);
        assertFalse(list.equals(other));
    }

    @Test
    public void testEqualsEmptyListWhenUninitialized() {
        SingletonList<Integer> list = new SingletonList<>();
        List<Integer> empty = Collections.emptyList();
        assertTrue(list.equals(empty));
    }

    @Test
    public void testEqualsNonListObject() {
        SingletonList<Integer> list = new SingletonList<>(1);
        assertFalse(list.equals("not a list"));
    }

    @Test
    public void testHashCodeEmpty() {
        SingletonList<String> list = new SingletonList<>();
        assertEquals(1, list.hashCode());
    }

    @Test
    public void testHashCodeNonEmpty() {
        SingletonList<String> list = new SingletonList<>("a");
        int expected = Arrays.hashCode(new Object[]{"a"});
        assertEquals(expected, list.hashCode());
    }

    /* ----------------------------------------------------------------------
     *  Additional edge‑case combos
     * ---------------------------------------------------------------------- */

    @Test
    public void testContainsAllWithEmptyCollection() {
        SingletonList<String> list = new SingletonList<>("x");
        assertTrue(list.containsAll(Collections.emptyList()));
    }

    @Test
    public void testIteratorRemoveAlwaysUnsupported() {
        SingletonList<String> list = new SingletonList<>("x");
        Iterator<String> it = list.iterator();
        try {
            it.remove();
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testListIteratorAddAlwaysUnsupported() {
        SingletonList<String> list = new SingletonList<>("x");
        ListIterator<String> it = list.listIterator();
        try {
            it.add("y");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }
}
