package com.cedarsoftware.io.util;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.NoSuchElementException;
import java.util.Objects;

import static org.junit.Assert.*;

public class SingletonListTest {

    /* ----------------------------------------------------------------------
     *  Public constructors and methods extracted from SingletonList<T>
     * ----------------------------------------------------------------------
     *
     *  SingletonList(T element)
     *  SingletonList()
     *
     *  int size()
     *  boolean isEmpty()
     *  boolean contains(Object o)
     *  Iterator<T> iterator()
     *  Object[] toArray()
     *  <T1> T1[] toArray(T1[] a)
     *  boolean add(T t)
     *  boolean remove(Object o)
     *  boolean containsAll(Collection<?> c)
     *  boolean addAll(Collection<? extends T> c)
     *  boolean addAll(int index, Collection<? extends T> c)
     *  boolean removeAll(Collection<?> c)
     *  boolean retainAll(Collection<?> c)
     *  void clear()
     *  T get(int index)
     *  T set(int index, T element)
     *  void add(int index, T element)
     *  T remove(int index)
     *  int indexOf(Object o)
     *  int lastIndexOf(Object o)
     *  ListIterator<T> listIterator()
     *  ListIterator<T> listIterator(int index)
     *  List<T> subList(int fromIndex, int toIndex)
     *  boolean equals(Object o)
     *  int hashCode()
     *
     * ---------------------------------------------------------------------- */

    /* --------------------------- Basic Construction ----------------------- */

    @Test
    public void testEmptyConstructor() {
        SingletonList<String> list = new SingletonList<>();
        assertEquals(0, list.size());
        assertTrue(list.isEmpty());
        assertArrayEquals(new Object[0], list.toArray());
        assertFalse(list.contains("anything"));
    }

    @Test
    public void testConstructorWithElement() {
        SingletonList<String> list = new SingletonList<>("alpha");
        assertEquals(1, list.size());
        assertFalse(list.isEmpty());
        assertTrue(list.contains("alpha"));
        assertEquals("alpha", list.get(0));
    }

    /* --------------------------- add() ----------------------------------- */

    @Test
    public void testAddWhenEmptySucceeds() {
        SingletonList<String> list = new SingletonList<>();
        assertTrue(list.add("beta"));
        assertEquals(1, list.size());
        assertEquals("beta", list.get(0));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddWhenAlreadyHasElementThrows() {
        SingletonList<String> list = new SingletonList<>("gamma");
        list.add("delta"); // should throw
    }

    /* --------------------------- remove(Object) -------------------------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveThrows() {
        SingletonList<String> list = new SingletonList<>("epsilon");
        list.remove("epsilon");
    }

    /* --------------------------- contains() ------------------------------ */

    @Test
    public void testContains() {
        SingletonList<Integer> list = new SingletonList<>(42);
        assertTrue(list.contains(42));
        assertFalse(list.contains(99));

        SingletonList<Integer> empty = new SingletonList<>();
        assertFalse(empty.contains(42));
    }

    /* --------------------------- containsAll() --------------------------- */

    @Test
    public void testContainsAllSingleMatch() {
        SingletonList<String> list = new SingletonList<>("zeta");
        List<String> coll = Collections.singletonList("zeta");
        assertTrue(list.containsAll(coll));
    }

    @Test
    public void testContainsAllSingleMismatch() {
        SingletonList<String> list = new SingletonList<>("eta");
        List<String> coll = Collections.singletonList("theta");
        assertFalse(list.containsAll(coll));
    }

    @Test
    public void testContainsAllMultipleElements() {
        SingletonList<String> list = new SingletonList<>("iota");
        List<String> coll = new ArrayList<>();
        coll.add("iota");
        coll.add("kappa");
        assertFalse(list.containsAll(coll));
    }

    /* --------------------------- toArray() ------------------------------- */

    @Test
    public void testToArrayEmpty() {
        SingletonList<String> empty = new SingletonList<>();
        Object[] arr = empty.toArray();
        assertEquals(0, arr.length);
    }

    @Test
    public void testToArraySingleton() {
        SingletonList<String> list = new SingletonList<>("lambda");
        Object[] arr = list.toArray();
        assertArrayEquals(new Object[]{"lambda"}, arr);
    }

    @Test
    public void testToArrayWithSuppliedArrayEmptyList() {
        SingletonList<String> empty = new SingletonList<>();
        String[] target = new String[2];
        target[0] = "shouldBeOverwritten";
        String[] result = empty.toArray(target);
        assertSame(target, result);
        assertNull(result[0]); // first element set to null per implementation
    }

    @Test
    public void testToArrayWithSuppliedArrayEmptyListZeroLength() {
        SingletonList<String> empty = new SingletonList<>();
        String[] target = new String[0];
        String[] result = empty.toArray(target);
        assertNotSame(target, result);
        assertEquals(1, result.length);
        assertNull(result[0]);
    }

    @Test
    public void testToArrayWithSuppliedArraySingletonLonger() {
        SingletonList<Integer> list = new SingletonList<>(7);
        Integer[] target = new Integer[3];
        Integer[] result = list.toArray(target);
        assertSame(target, result);
        assertEquals(Integer.valueOf(7), result[0]);
        assertNull(result[1]); // second slot cleared
    }

    @Test
    public void testToArrayWithSuppliedArraySingletonExactSize() {
        SingletonList<Integer> list = new SingletonList<>(9);
        Integer[] target = new Integer[1];
        Integer[] result = list.toArray(target);
        assertSame(target, result);
        assertEquals(Integer.valueOf(9), result[0]);
    }

    @Test
    public void testToArrayWithSuppliedArraySingletonZeroLength() {
        SingletonList<Integer> list = new SingletonList<>(11);
        Integer[] target = new Integer[0];
        Integer[] result = list.toArray(target);
        assertNotSame(target, result);
        assertEquals(1, result.length);
        assertEquals(Integer.valueOf(11), result[0]);
    }

    /* --------------------------- get() ----------------------------------- */

    @Test
    public void testGetValidIndex() {
        SingletonList<String> list = new SingletonList<>("mu");
        assertEquals("mu", list.get(0));
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testGetInvalidIndexNegative() {
        SingletonList<String> list = new SingletonList<>("nu");
        list.get(-1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testGetInvalidIndexTooLarge() {
        SingletonList<String> list = new SingletonList<>("xi");
        list.get(1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testGetOnEmptyList() {
        SingletonList<String> empty = new SingletonList<>();
        empty.get(0);
    }

    /* --------------------------- set() ----------------------------------- */

    @Test
    public void testSetReplacesElement() {
        SingletonList<String> list = new SingletonList<>("omicron");
        String old = list.set(0, "pi");
        assertEquals("omicron", old);
        assertEquals("pi", list.get(0));
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testSetInvalidIndex() {
        SingletonList<String> list = new SingletonList<>("rho");
        list.set(1, "sigma");
    }

    /* --------------------------- indexOf / lastIndexOf ------------------- */

    @Test
    public void testIndexOfFound() {
        SingletonList<String> list = new SingletonList<>("tau");
        assertEquals(0, list.indexOf("tau"));
        assertEquals(0, list.lastIndexOf("tau"));
    }

    @Test
    public void testIndexOfNotFound() {
        SingletonList<String> list = new SingletonList<>("upsilon");
        assertEquals(-1, list.indexOf("phi"));
        assertEquals(-1, list.lastIndexOf("phi"));
    }

    @Test
    public void testIndexOfOnEmpty() {
        SingletonList<String> empty = new SingletonList<>();
        assertEquals(-1, empty.indexOf("anything"));
    }

    /* --------------------------- iterator() ------------------------------ */

    @Test
    public void testIteratorBasic() {
        SingletonList<String> list = new SingletonList<>("chi");
        Iterator<String> it = list.iterator();

        assertTrue(it.hasNext());
        assertEquals("chi", it.next());
        assertFalse(it.hasNext());

        try {
            it.next();
            fail("Expected NoSuchElementException after consuming element");
        } catch (NoSuchElementException ignored) {
        }
    }

    @Test
    public void testIteratorOnEmpty() {
        SingletonList<String> empty = new SingletonList<>();
        Iterator<String> it = empty.iterator();
        assertFalse(it.hasNext());
        try {
            it.next();
            fail("Expected NoSuchElementException on empty iterator");
        } catch (NoSuchElementException ignored) {
        }
    }

    /* --------------------------- listIterator() -------------------------- */

    @Test
    public void testListIteratorForwardAndBackward() {
        SingletonList<String> list = new SingletonList<>("psi");
        ListIterator<String> li = list.listIterator();

        // initially cursor at 0
        assertTrue(li.hasNext());
        assertEquals(0, li.nextIndex());
        assertEquals("psi", li.next());
        assertFalse(li.hasNext());
        assertTrue(li.hasPrevious());
        assertEquals(1, li.previousIndex());
        assertEquals("psi", li.previous());
        assertFalse(li.hasPrevious());
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testListIteratorInvalidStartIndex() {
        SingletonList<String> list = new SingletonList<>("omega");
        list.listIterator(2); // invalid for any state
    }

    @Test
    public void testListIteratorSetWhenCursorAtEnd() {
        SingletonList<String> list = new SingletonList<>("alpha");
        ListIterator<String> li = list.listIterator();
        li.next(); // move to after element
        li.set("beta");
        assertEquals("beta", list.get(0));
    }

    @Test(expected = IllegalStateException.class)
    public void testListIteratorSetWithoutMovingCursor() {
        SingletonList<String> list = new SingletonList<>("gamma");
        ListIterator<String> li = list.listIterator();
        li.set("delta"); // illegal because cursor != 1
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testListIteratorRemoveUnsupported() {
        SingletonList<String> list = new SingletonList<>("epsilon");
        ListIterator<String> li = list.listIterator();
        li.remove();
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testListIteratorAddUnsupported() {
        SingletonList<String> list = new SingletonList<>("zeta");
        ListIterator<String> li = list.listIterator();
        li.add("eta");
    }

    /* --------------------------- subList() ------------------------------- */

    @Test
    public void testSubListEmptyListReturnsEmpty() {
        SingletonList<String> empty = new SingletonList<>();
        List<String> sub = empty.subList(0, 0);
        assertTrue(sub.isEmpty());
    }

    @Test
    public void testSubListEmptyListAnyRangeReturnsEmpty() {
        SingletonList<String> empty = new SingletonList<>();
        List<String> sub = empty.subList(0, 1);
        assertTrue(sub.isEmpty());
    }

    @Test
    public void testSubListSingletonZeroLength() {
        SingletonList<String> list = new SingletonList<>("theta");
        List<String> sub = list.subList(0, 0);
        assertTrue(sub.isEmpty());
    }

    @Test
    public void testSubListSingletonFullRange() {
        SingletonList<String> list = new SingletonList<>("iota");
        List<String> sub = list.subList(0, 1);
        assertEquals(1, sub.size());
        assertEquals("iota", sub.get(0));
        assertTrue(sub instanceof java.util.Collections.SingletonList);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testSubListInvalidFromIndex() {
        SingletonList<String> list = new SingletonList<>("kappa");
        list.subList(1, 1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testSubListInvalidToIndex() {
        SingletonList<String> list = new SingletonList<>("lambda");
        list.subList(0, 2);
    }

    /* --------------------------- equals() & hashCode() ------------------ */

    @Test
    public void testEqualsSelf() {
        SingletonList<String> list = new SingletonList<>("mu");
        assertTrue(list.equals(list));
    }

    @Test
    public void testEqualsAnotherSingletonListSameElement() {
        SingletonList<String> a = new SingletonList<>("nu");
        SingletonList<String> b = new SingletonList<>("nu");
        assertTrue(a.equals(b));
    }

    @Test
    public void testEqualsStandardListSameElement() {
        SingletonList<String> a = new SingletonList<>("xi");
        List<String> b = Collections.singletonList("xi");
        assertTrue(a.equals(b));
        assertTrue(b.equals(a)); // symmetry check (b's equals uses List implementation)
    }

    @Test
    public void testEqualsDifferentElement() {
        SingletonList<String> a = new SingletonList<>("omicron");
        SingletonList<String> b = new SingletonList<>("pi");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsNonListObject() {
        SingletonList<String> a = new SingletonList<>("rho");
        assertFalse(a.equals("rho"));
    }

    @Test
    public void testHashCodeEmpty() {
        SingletonList<String> empty = new SingletonList<>();
        assertEquals(1, empty.hashCode());
    }

    @Test
    public void testHashCodeSingleton() {
        SingletonList<String> list = new SingletonList<>("sigma");
        int expected = java.util.Arrays.hashCode(new Object[]{"sigma"});
        assertEquals(expected, list.hashCode());
    }

    /* --------------------------- Unsupported Operations ----------------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAllUnsupported() {
        SingletonList<String> list = new SingletonList<>("tau");
        list.addAll(Collections.singletonList("upsilon"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAllAtIndexUnsupported() {
        SingletonList<String> list = new SingletonList<>("phi");
        list.addAll(0, Collections.singletonList("chi"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAllUnsupported() {
        SingletonList<String> list = new SingletonList<>("psi");
        list.removeAll(Collections.singleton("psi"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRetainAllUnsupported() {
        SingletonList<String> list = new SingletonList<>("omega");
        list.retainAll(Collections.singleton("omega"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testClearUnsupported() {
        SingletonList<String> list = new SingletonList<>("alpha");
        list.clear();
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAtIndexUnsupported() {
        SingletonList<String> list = new SingletonList<>("beta");
        list.add(0, "gamma");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAtIndexUnsupported() {
        SingletonList<String> list = new SingletonList<>("delta");
        list.remove(0);
    }
}
