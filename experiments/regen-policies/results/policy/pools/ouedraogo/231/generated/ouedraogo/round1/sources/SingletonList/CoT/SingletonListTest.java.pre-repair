package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class SingletonListTest {

    /* ----------------------------------------------------------------------
     * List of public methods (including constructors) extracted from SingletonList
     * ----------------------------------------------------------------------
     *
     * public SingletonList(T element)
     * public SingletonList()
     * public int size()
     * public boolean isEmpty()
     * public boolean contains(Object o)
     * public Iterator<T> iterator()
     * public Object[] toArray()
     * public <T1> T1[] toArray(T1[] a)
     * public boolean add(T t)
     * public boolean remove(Object o)
     * public boolean containsAll(Collection<?> c)
     * public boolean addAll(Collection<? extends T> c)
     * public boolean addAll(int index, Collection<? extends T> c)
     * public boolean removeAll(Collection<?> c)
     * public boolean retainAll(Collection<?> c)
     * public void clear()
     * public T get(int index)
     * public T set(int index, T element)
     * public void add(int index, T element)
     * public T remove(int index)
     * public int indexOf(Object o)
     * public int lastIndexOf(Object o)
     * public ListIterator<T> listIterator()
     * public ListIterator<T> listIterator(int index)
     * public List<T> subList(int fromIndex, int toIndex)
     * public boolean equals(Object o)
     * public int hashCode()
     */

    /* ----------------------------------------------------------------------
     * Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testDefaultConstructorCreatesEmptyList() {
        SingletonList<String> list = new SingletonList<>();
        assertEquals(0, list.size());
        assertTrue(list.isEmpty());
        assertArrayEquals(new Object[0], list.toArray());
        assertFalse(list.iterator().hasNext());

        // get should throw IndexOutOfBoundsException
        try {
            list.get(0);
            fail("Expected IndexOutOfBoundsException for get(0) on empty list");
        } catch (IndexOutOfBoundsException ignored) { }

        // contains should be false for any object
        assertFalse(list.contains("anything"));
    }

    @Test
    public void testSingletonConstructorWithNonNullElement() {
        SingletonList<Integer> list = new SingletonList<>(42);
        assertEquals(1, list.size());
        assertFalse(list.isEmpty());
        assertTrue(list.contains(42));
        assertEquals(Integer.valueOf(42), list.get(0));
        assertEquals(Integer.valueOf(42), list.set(0, 99));
        assertEquals(Integer.valueOf(99), list.get(0));
    }

    @Test
    public void testAddWhenEmpty() {
        SingletonList<String> list = new SingletonList<>();
        assertTrue(list.add("hello"));
        assertEquals(1, list.size());
        assertEquals("hello", list.get(0));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddWhenAlreadyHasElementThrows() {
        SingletonList<String> list = new SingletonList<>("first");
        list.add("second"); // should throw
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveObjectUnsupported() {
        SingletonList<String> list = new SingletonList<>("x");
        list.remove("x");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveIndexUnsupported() {
        SingletonList<String> list = new SingletonList<>("x");
        list.remove(0);
    }

    @Test
    public void testContainsAll() {
        SingletonList<String> list = new SingletonList<>("a");
        Collection<String> colOne = Collections.singleton("a");
        Collection<String> colTwo = Arrays.asList("a", "b");
        assertTrue(list.containsAll(colOne));
        assertFalse(list.containsAll(colTwo));
    }

    @Test
    public void testToArrayWithoutArgument() {
        SingletonList<String> empty = new SingletonList<>();
        assertArrayEquals(new Object[0], empty.toArray());

        SingletonList<String> singleton = new SingletonList<>("elem");
        assertArrayEquals(new Object[]{"elem"}, singleton.toArray());
    }

    @Test
    public void testToArrayWithSuppliedArray() {
        SingletonList<String> empty = new SingletonList<>();
        String[] arr0 = new String[0];
        String[] resultEmpty = empty.toArray(arr0);
        assertSame(arr0, resultEmpty); // should return the same empty array

        String[] arr1 = new String[1];
        String[] resultEmpty2 = empty.toArray(arr1);
        assertSame(arr1, resultEmpty2);
        assertNull(arr1[0]); // first element set to null

        SingletonList<String> singleton = new SingletonList<>("val");
        String[] target = new String[2];
        String[] returned = singleton.toArray(target);
        assertSame(target, returned);
        assertEquals("val", target[0]);
        assertNull(target[1]); // second element cleared

        // case where supplied array length is 0 -> new array is created
        String[] zeroLen = new String[0];
        String[] newArray = singleton.toArray(zeroLen);
        assertEquals(1, newArray.length);
        assertEquals("val", newArray[0]);
    }

    @Test
    public void testIndexOfAndLastIndexOf() {
        SingletonList<String> list = new SingletonList<>("foo");
        assertEquals(0, list.indexOf("foo"));
        assertEquals(0, list.lastIndexOf("foo"));
        assertEquals(-1, list.indexOf("bar"));
        assertEquals(-1, list.lastIndexOf("bar"));
    }

    @Test
    public void testListIteratorBasicTraversal() {
        SingletonList<Integer> list = new SingletonList<>(10);
        ListIterator<Integer> it = list.listIterator();

        // initially hasNext true, hasPrevious false
        assertTrue(it.hasNext());
        assertFalse(it.hasPrevious());
        assertEquals(0, it.nextIndex());
        assertEquals(-1, it.previousIndex());

        // next returns element and moves cursor
        assertEquals(Integer.valueOf(10), it.next());
        assertFalse(it.hasNext());
        assertTrue(it.hasPrevious());
        assertEquals(1, it.nextIndex());
        assertEquals(0, it.previousIndex());

        // previous returns element and moves cursor back
        assertEquals(Integer.valueOf(10), it.previous());
        assertTrue(it.hasNext());
        assertFalse(it.hasPrevious());

        // set after a successful next
        it.next(); // move to after element
        it.set(99);
        assertEquals(Integer.valueOf(99), list.get(0));

        // illegal state for set when cursor not after next()
        ListIterator<Integer> it2 = list.listIterator();
        try {
            it2.set(1);
            fail("Expected IllegalStateException when calling set() before next()");
        } catch (IllegalStateException ignored) { }
    }

    @Test(expected = NoSuchElementException.class)
    public void testIteratorNextWhenEmptyThrows() {
        SingletonList<String> empty = new SingletonList<>();
        empty.iterator().next();
    }

    @Test(expected = NoSuchElementException.class)
    public void testListIteratorNextWhenCalledTwiceThrows() {
        SingletonList<String> list = new SingletonList<>("only");
        ListIterator<String> it = list.listIterator();
        it.next(); // first ok
        it.next(); // second should throw
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testListIteratorInvalidStartIndex() {
        SingletonList<String> list = new SingletonList<>("x");
        list.listIterator(2);
    }

    @Test
    public void testSubListEmptyAndSingleton() {
        // empty list
        SingletonList<String> empty = new SingletonList<>();
        List<String> subEmpty = empty.subList(0, 0);
        assertTrue(subEmpty.isEmpty());

        // singleton list - subList(0,1) returns singleton
        SingletonList<String> singleton = new SingletonList<>("elem");
        List<String> subSingleton = singleton.subList(0, 1);
        assertEquals(1, subSingleton.size());
        assertEquals("elem", subSingleton.get(0));
        assertTrue(subSingleton instanceof java.util.Collections.SingletonList);

        // invalid ranges
        try {
            singleton.subList(1, 1);
            fail("Expected IndexOutOfBoundsException for subList(1,1)");
        } catch (IndexOutOfBoundsException ignored) { }

        try {
            singleton.subList(0, 2);
            fail("Expected IndexOutOfBoundsException for subList(0,2)");
        } catch (IndexOutOfBoundsException ignored) { }
    }

    @Test
    public void testEqualsAndHashCode() {
        SingletonList<String> list1 = new SingletonList<>("a");
        SingletonList<String> list2 = new SingletonList<>("a");
        SingletonList<String> list3 = new SingletonList<>("b");
        SingletonList<String> empty1 = new SingletonList<>();

        // equality with same content
        assertTrue(list1.equals(list2));
        assertEquals(list1.hashCode(), list2.hashCode());

        // inequality with different content
        assertFalse(list1.equals(list3));

        // equality with standard java.util.Collections.singletonList
        List<String> javaSingleton = Collections.singletonList("a");
        assertTrue(list1.equals(javaSingleton));
        assertTrue(javaSingleton.equals(list1));

        // empty list equality
        assertTrue(empty1.equals(new SingletonList<>()));
        assertEquals(1, empty1.hashCode()); // per implementation
    }

    @Test
    public void testSetWithInvalidIndexThrows() {
        SingletonList<String> list = new SingletonList<>("x");
        try {
            list.set(1, "y");
            fail("Expected IndexOutOfBoundsException for set(1, ...)");
        } catch (IndexOutOfBoundsException ignored) { }
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testGetWithInvalidIndexThrows() {
        SingletonList<String> list = new SingletonList<>("x");
        list.get(-1);
    }

    @Test
    public void testContainsNullWhenListIsEmpty() {
        SingletonList<String> empty = new SingletonList<>();
        assertFalse(empty.contains(null));
    }

    @Test
    public void testContainsNullWhenElementIsNullIsTreatedAsEmpty() {
        // Constructor treats null as UNINITIALIZED, thus list is empty
        SingletonList<String> list = new SingletonList<>(null);
        assertEquals(0, list.size());
        assertFalse(list.contains(null));
    }

    @Test
    public void testHashCodeForEmptyAndNonEmpty() {
        SingletonList<String> empty = new SingletonList<>();
        assertEquals(1, empty.hashCode());

        SingletonList<String> singleton = new SingletonList<>("xyz");
        int expected = Arrays.hashCode(new Object[]{"xyz"});
        assertEquals(expected, singleton.hashCode());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAllUnsupported() {
        SingletonList<Integer> list = new SingletonList<>(1);
        list.addAll(Arrays.asList(2, 3));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAllAtIndexUnsupported() {
        SingletonList<Integer> list = new SingletonList<>(1);
        list.addAll(0, Arrays.asList(2, 3));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAllUnsupported() {
        SingletonList<Integer> list = new SingletonList<>(1);
        list.removeAll(Collections.singleton(1));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRetainAllUnsupported() {
        SingletonList<Integer> list = new SingletonList<>(1);
        list.retainAll(Collections.singleton(1));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testClearUnsupported() {
        SingletonList<Integer> list = new SingletonList<>(1);
        list.clear();
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAtIndexUnsupported() {
        SingletonList<Integer> list = new SingletonList<>(1);
        list.add(0, 2);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testListIteratorAddUnsupported() {
        SingletonList<Integer> list = new SingletonList<>(1);
        ListIterator<Integer> it = list.listIterator();
        it.add(5);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testListIteratorRemoveUnsupported() {
        SingletonList<Integer> list = new SingletonList<>(1);
        ListIterator<Integer> it = list.listIterator();
        it.next(); // move to element
        it.remove();
    }
}
