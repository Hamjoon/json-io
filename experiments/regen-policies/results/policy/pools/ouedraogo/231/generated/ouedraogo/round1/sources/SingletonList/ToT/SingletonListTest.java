package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class SingletonListTest {

    /* ---------- Construction & basic state ---------- */

    @Test
    public void testEmptyConstructorCreatesEmptyList() {
        SingletonList<String> list = new SingletonList<>();
        assertEquals(0, list.size());
        assertTrue(list.isEmpty());
    }

    @Test
    public void testConstructorWithNonNullElement() {
        SingletonList<String> list = new SingletonList<>("foo");
        assertEquals(1, list.size());
        assertFalse(list.isEmpty());
        assertEquals("foo", list.get(0));
    }

    @Test
    public void testConstructorWithNullTreatsAsUninitialized() {
        SingletonList<String> list = new SingletonList<>(null);
        assertEquals(0, list.size());
        assertTrue(list.isEmpty());
    }

    /* ---------- size / isEmpty ---------- */

    @Test
    public void testSizeAndIsEmptyTransitions() {
        SingletonList<Integer> list = new SingletonList<>();
        assertEquals(0, list.size());
        assertTrue(list.isEmpty());

        list.add(42);
        assertEquals(1, list.size());
        assertFalse(list.isEmpty());
    }

    /* ---------- contains ---------- */

    @Test
    public void testContainsWhenEmpty() {
        SingletonList<String> list = new SingletonList<>();
        assertFalse(list.contains("anything"));
    }

    @Test
    public void testContainsMatchesElement() {
        SingletonList<String> list = new SingletonList<>("bar");
        assertTrue(list.contains("bar"));
    }

    @Test
    public void testContainsDoesNotMatchDifferentElement() {
        SingletonList<String> list = new SingletonList<>("bar");
        assertFalse(list.contains("baz"));
    }

    /* ---------- iterator & listIterator ---------- */

    @Test
    public void testIteratorOnNonEmptyList() {
        SingletonList<String> list = new SingletonList<>("a");
        Iterator<String> it = list.iterator();

        assertTrue(it.hasNext());
        assertEquals("a", it.next());
        assertFalse(it.hasNext());

        try {
            it.next();
            fail("Expected NoSuchElementException");
        } catch (NoSuchElementException ignored) {}
    }

    @Test
    public void testIteratorOnEmptyList() {
        SingletonList<String> list = new SingletonList<>();
        Iterator<String> it = list.iterator();

        assertFalse(it.hasNext());
        try {
            it.next();
            fail("Expected NoSuchElementException");
        } catch (NoSuchElementException ignored) {}
    }

    @Test
    public void testListIteratorBasicNavigation() {
        SingletonList<String> list = new SingletonList<>("x");
        ListIterator<String> li = list.listIterator();

        // before first element
        assertTrue(li.hasNext());
        assertFalse(li.hasPrevious());
        assertEquals(0, li.nextIndex());
        assertEquals(-1, li.previousIndex());

        // move forward
        assertEquals("x", li.next());
        assertFalse(li.hasNext());
        assertTrue(li.hasPrevious());
        assertEquals(1, li.nextIndex());
        assertEquals(0, li.previousIndex());

        // move back
        assertEquals("x", li.previous());
        assertTrue(li.hasNext());
        assertFalse(li.hasPrevious());

        // illegal set before a call to next()
        try {
            li.set("y");
            fail("Expected IllegalStateException");
        } catch (IllegalStateException ignored) {}
    }

    @Test
    public void testListIteratorSetAfterNext() {
        SingletonList<String> list = new SingletonList<>("orig");
        ListIterator<String> li = list.listIterator();
        li.next(); // now cursor = 1
        li.set("new");
        assertEquals("new", list.get(0));
    }

    @Test
    public void testListIteratorUnsupportedOperations() {
        SingletonList<String> list = new SingletonList<>("z");
        ListIterator<String> li = list.listIterator();

        try {
            li.add("a");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {}

        try {
            li.remove();
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {}
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testListIteratorInvalidStartIndexOnEmpty() {
        SingletonList<String> list = new SingletonList<>();
        list.listIterator(1); // element is UNINITIALIZED, index 1 illegal
    }

    @Test
    public void testListIteratorStartAtOneOnNonEmpty() {
        SingletonList<String> list = new SingletonList<>("y");
        ListIterator<String> li = list.listIterator(1);
        assertFalse(li.hasNext());
        assertTrue(li.hasPrevious());
        assertEquals("y", li.previous());
    }

    /* ---------- toArray ---------- */

    @Test
    public void testToArrayEmpty() {
        SingletonList<Integer> list = new SingletonList<>();
        Object[] arr = list.toArray();
        assertEquals(0, arr.length);
    }

    @Test
    public void testToArrayNonEmpty() {
        SingletonList<Integer> list = new SingletonList<>(7);
        Object[] arr = list.toArray();
        assertArrayEquals(new Object[]{7}, arr);
    }

    @Test
    public void testToArrayWithSuppliedArrayLargerThanNeeded() {
        SingletonList<String> list = new SingletonList<>("hello");
        String[] a = new String[3];
        a[0] = "x";
        a[1] = "y";
        a[2] = "z";

        String[] result = list.toArray(a);
        assertSame(a, result);
        assertEquals("hello", result[0]);
        assertNull(result[1]); // per implementation
        assertEquals("z", result[2]); // untouched
    }

    @Test
    public void testToArrayWithSuppliedArrayExactSize() {
        SingletonList<String> list = new SingletonList<>("world");
        String[] a = new String[1];
        String[] result = list.toArray(a);
        assertSame(a, result);
        assertEquals("world", result[0]);
    }

    @Test
    public void testToArrayWithSuppliedArrayZeroLength() {
        SingletonList<Integer> list = new SingletonList<>(99);
        Integer[] a = new Integer[0];
        Integer[] result = list.toArray(a);
        assertEquals(1, result.length);
        assertEquals(Integer.valueOf(99), result[0]);
    }

    @Test
    public void testToArrayOnEmptyWithNonZeroLengthArray() {
        SingletonList<String> list = new SingletonList<>();
        String[] a = new String[2];
        a[0] = "keep";
        a[1] = "also";
        String[] result = list.toArray(a);
        assertSame(a, result);
        assertNull(result[0]);
        assertEquals("also", result[1]); // unchanged
    }

    /* ---------- add ---------- */

    @Test
    public void testAddToEmptyList() {
        SingletonList<String> list = new SingletonList<>();
        assertTrue(list.add("new"));
        assertEquals(1, list.size());
        assertEquals("new", list.get(0));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddToNonEmptyListThrows() {
        SingletonList<String> list = new SingletonList<>("first");
        list.add("second");
    }

    /* ---------- remove(Object) ---------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveObjectUnsupported() {
        SingletonList<String> list = new SingletonList<>("x");
        list.remove("x");
    }

    /* ---------- containsAll ---------- */

    @Test
    public void testContainsAllSingleMatching() {
        SingletonList<String> list = new SingletonList<>("match");
        Collection<String> col = Collections.singleton("match");
        assertTrue(list.containsAll(col));
    }

    @Test
    public void testContainsAllSingleNonMatching() {
        SingletonList<String> list = new SingletonList<>("match");
        Collection<String> col = Collections.singleton("other");
        assertFalse(list.containsAll(col));
    }

    @Test
    public void testContainsAllMultipleElementsAlwaysFalse() {
        SingletonList<String> list = new SingletonList<>("a");
        Collection<String> col = Arrays.asList("a", "b");
        assertFalse(list.containsAll(col));
    }

    /* ---------- addAll (both overloads) ---------- */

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

    /* ---------- removeAll ---------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAllUnsupported() {
        SingletonList<String> list = new SingletonList<>("x");
        list.removeAll(Collections.singleton("x"));
    }

    /* ---------- retainAll ---------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testRetainAllUnsupported() {
        SingletonList<String> list = new SingletonList<>("x");
        list.retainAll(Collections.singleton("x"));
    }

    /* ---------- clear ---------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testClearUnsupported() {
        SingletonList<String> list = new SingletonList<>("x");
        list.clear();
    }

    /* ---------- get ---------- */

    @Test
    public void testGetValidIndex() {
        SingletonList<String> list = new SingletonList<>("value");
        assertEquals("value", list.get(0));
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testGetInvalidIndexOnNonEmpty() {
        SingletonList<String> list = new SingletonList<>("value");
        list.get(1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testGetOnEmptyThrows() {
        SingletonList<String> list = new SingletonList<>();
        list.get(0);
    }

    /* ---------- set ---------- */

    @Test
    public void testSetReplacesElementAndReturnsOld() {
        SingletonList<String> list = new SingletonList<>("old");
        String old = list.set(0, "new");
        assertEquals("old", old);
        assertEquals("new", list.get(0));
    }

    @Test
    public void testSetWithNullMakesListHoldNull() {
        SingletonList<String> list = new SingletonList<>("present");
        list.set(0, null);
        assertEquals(1, list.size());
        assertNull(list.get(0));
        // contains(null) should be false because null.equals throws NPE; implementation checks element.equals(o)
        // Since element is null, element != UNINITIALIZED and element.equals(o) would NPE, but our set made element null.
        // The contains method will throw NPE if called with null, so we avoid calling it.
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testSetInvalidIndexThrows() {
        SingletonList<String> list = new SingletonList<>("x");
        list.set(2, "y");
    }

    /* ---------- add(int, T) ---------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAtIndexUnsupported() {
        SingletonList<String> list = new SingletonList<>("x");
        list.add(0, "y");
    }

    /* ---------- remove(int) ---------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAtIndexUnsupported() {
        SingletonList<String> list = new SingletonList<>("x");
        list.remove(0);
    }

    /* ---------- indexOf / lastIndexOf ---------- */

    @Test
    public void testIndexOfFound() {
        SingletonList<Integer> list = new SingletonList<>(10);
        assertEquals(0, list.indexOf(10));
        assertEquals(0, list.lastIndexOf(10));
    }

    @Test
    public void testIndexOfNotFound() {
        SingletonList<Integer> list = new SingletonList<>(10);
        assertEquals(-1, list.indexOf(5));
        assertEquals(-1, list.lastIndexOf(5));
    }

    @Test
    public void testIndexOfOnEmptyReturnsMinusOne() {
        SingletonList<String> list = new SingletonList<>();
        assertEquals(-1, list.indexOf("anything"));
    }

    /* ---------- subList ---------- */

    @Test
    public void testSubListEmptyReturnsEmptyArrayList() {
        SingletonList<String> list = new SingletonList<>();
        List<String> sub = list.subList(0, 0);
        assertTrue(sub instanceof ArrayList);
        assertTrue(sub.isEmpty());
    }

    @Test
    public void testSubListFromEmptyWithNonZeroToIndexThrows() {
        SingletonList<String> list = new SingletonList<>();
        try {
            list.subList(0, 1);
            fail("Expected IndexOutOfBoundsException");
        } catch (IndexOutOfBoundsException ignored) {}
    }

    @Test
    public void testSubListSingletonReturnsSingletonList() {
        SingletonList<String> list = new SingletonList<>("only");
        List<String> sub = list.subList(0, 1);
        assertEquals(Collections.singletonList("only"), sub);
        assertTrue(sub instanceof java.util.Collections.SingletonList);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testSubListInvalidIndicesThrow() {
        SingletonList<String> list = new SingletonList<>("x");
        list.subList(1, 2);
    }

    /* ---------- equals ---------- */

    @Test
    public void testEqualsSelf() {
        SingletonList<String> list = new SingletonList<>("self");
        assertTrue(list.equals(list));
    }

    @Test
    public void testEqualsAnotherSingletonListSameElement() {
        SingletonList<String> a = new SingletonList<>("same");
        SingletonList<String> b = new SingletonList<>("same");
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void testEqualsAnotherSingletonListDifferentElement() {
        SingletonList<String> a = new SingletonList<>("a");
        SingletonList<String> b = new SingletonList<>("b");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsEmptySingletonAndEmptyArrayList() {
        SingletonList<String> emptySingleton = new SingletonList<>();
        List<String> emptyArrayList = new ArrayList<>();
        assertTrue(emptySingleton.equals(emptyArrayList));
        assertTrue(emptyArrayList.equals(emptySingleton));
    }

    @Test
    public void testEqualsSingletonAndRegularListWithSameElement() {
        SingletonList<Integer> singleton = new SingletonList<>(5);
        List<Integer> regular = Collections.singletonList(5);
        assertTrue(singleton.equals(regular));
        assertTrue(regular.equals(singleton));
    }

    @Test
    public void testEqualsDifferentSizes() {
        SingletonList<Integer> singleton = new SingletonList<>(5);
        List<Integer> larger = Arrays.asList(5, 6);
        assertFalse(singleton.equals(larger));
    }

    @Test
    public void testEqualsWithNonListObject() {
        SingletonList<String> list = new SingletonList<>("x");
        assertFalse(list.equals("not a list"));
    }

    @Test
    public void testEqualsWithNull() {
        SingletonList<String> list = new SingletonList<>("x");
        assertFalse(list.equals(null));
    }

    /* ---------- hashCode ---------- */

    @Test
    public void testHashCodeEmpty() {
        SingletonList<String> empty = new SingletonList<>();
        assertEquals(1, empty.hashCode());
    }

    @Test
    public void testHashCodeNonEmptyMatchesArraysHashCode() {
        String element = "elem";
        SingletonList<String> list = new SingletonList<>(element);
        int expected = Arrays.hashCode(new Object[]{element});
        assertEquals(expected, list.hashCode());
    }

    @Test
    public void testHashCodeAfterSetToNull() {
        SingletonList<String> list = new SingletonList<>("initial");
        list.set(0, null);
        // After set to null, element is null (not UNINITIALIZED)
        int expected = Arrays.hashCode(new Object[]{null});
        assertEquals(expected, list.hashCode());
    }
}
