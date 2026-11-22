package com.cedarsoftware.io.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.*;

public class SingletonListTest {

    /* ---------- Constructor and basic state tests ---------- */

    @Test
    public void testEmptyConstructorCreatesUninitializedList() {
        SingletonList<String> list = new SingletonList<>();
        assertEquals(0, list.size());
        assertTrue(list.isEmpty());
        assertFalse(list.contains("anything"));
    }

    @Test
    public void testConstructorWithNonNullElement() {
        SingletonList<Integer> list = new SingletonList<>(42);
        assertEquals(1, list.size());
        assertFalse(list.isEmpty());
        assertTrue(list.contains(42));
        assertEquals(Integer.valueOf(42), list.get(0));
    }

    @Test
    public void testConstructorWithNullTreatsAsUninitialized() {
        SingletonList<Object> list = new SingletonList<>(null);
        assertEquals(0, list.size());
        assertTrue(list.isEmpty());
        assertFalse(list.contains(null));
    }

    /* ---------- add method ---------- */

    @Test
    public void testAddToEmptyListSucceeds() {
        SingletonList<String> list = new SingletonList<>();
        assertTrue(list.add("hello"));
        assertEquals(1, list.size());
        assertEquals("hello", list.get(0));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddToNonEmptyListThrows() {
        SingletonList<String> list = new SingletonList<>("first");
        list.add("second"); // should throw
    }

    /* ---------- get, set and index methods ---------- */

    @Test
    public void testGetValidIndex() {
        SingletonList<String> list = new SingletonList<>("elem");
        assertEquals("elem", list.get(0));
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testGetInvalidIndexOnEmpty() {
        SingletonList<String> list = new SingletonList<>();
        list.get(0);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testGetInvalidIndexOnNonEmpty() {
        SingletonList<String> list = new SingletonList<>("x");
        list.get(1);
    }

    @Test
    public void testSetReplacesElementAndReturnsOld() {
        SingletonList<String> list = new SingletonList<>("old");
        String old = list.set(0, "new");
        assertEquals("old", old);
        assertEquals("new", list.get(0));
        assertEquals(1, list.size());
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testSetInvalidIndexThrows() {
        SingletonList<String> list = new SingletonList<>("a");
        list.set(1, "b");
    }

    @Test
    public void testIndexOfAndLastIndexOf() {
        SingletonList<String> list = new SingletonList<>("value");
        assertEquals(0, list.indexOf("value"));
        assertEquals(0, list.lastIndexOf("value"));
        assertEquals(-1, list.indexOf("other"));
        assertEquals(-1, list.lastIndexOf("other"));
    }

    /* ---------- contains and containsAll ---------- */

    @Test
    public void testContainsMatchesElement() {
        SingletonList<Integer> list = new SingletonList<>(5);
        assertTrue(list.contains(5));
        assertFalse(list.contains(6));
    }

    @Test
    public void testContainsAllWithSingleMatchingElement() {
        SingletonList<String> list = new SingletonList<>("one");
        Collection<String> coll = Collections.singletonList("one");
        assertTrue(list.containsAll(coll));
    }

    @Test
    public void testContainsAllWithSingleNonMatchingElement() {
        SingletonList<String> list = new SingletonList<>("one");
        Collection<String> coll = Collections.singletonList("two");
        assertFalse(list.containsAll(coll));
    }

    @Test
    public void testContainsAllWithMultipleElementsAlwaysFalse() {
        SingletonList<String> list = new SingletonList<>("one");
        Collection<String> coll = Arrays.asList("one", "two");
        assertFalse(list.containsAll(coll));
    }

    /* ---------- toArray tests ---------- */

    @Test
    public void testToArrayWhenEmpty() {
        SingletonList<String> list = new SingletonList<>();
        Object[] arr = list.toArray();
        assertEquals(0, arr.length);
    }

    @Test
    public void testToArrayWhenNonEmpty() {
        SingletonList<String> list = new SingletonList<>("elem");
        Object[] arr = list.toArray();
        assertArrayEquals(new Object[]{"elem"}, arr);
    }

    @Test
    public void testToArrayWithSuppliedArrayLargerThanNeeded() {
        SingletonList<Integer> list = new SingletonList<>(10);
        Integer[] dest = new Integer[3];
        Integer[] result = list.toArray(dest);
        assertSame(dest, result);
        assertEquals(Integer.valueOf(10), result[0]);
        assertNull(result[1]); // per implementation
    }

    @Test
    public void testToArrayWithSuppliedArrayExactSize() {
        SingletonList<String> list = new SingletonList<>("x");
        String[] dest = new String[1];
        String[] result = list.toArray(dest);
        assertSame(dest, result);
        assertEquals("x", result[0]);
    }

    @Test
    public void testToArrayWithZeroLengthArrayCreatesNewArray() {
        SingletonList<String> list = new SingletonList<>("y");
        String[] result = list.toArray(new String[0]);
        assertEquals(1, result.length);
        assertEquals("y", result[0]);
    }

    @Test
    public void testToArrayWhenEmptyWithNonZeroLengthArray() {
        SingletonList<String> list = new SingletonList<>();
        String[] dest = new String[2];
        String[] result = list.toArray(dest);
        assertSame(dest, result);
        assertNull(result[0]);
    }

    /* ---------- Unsupported operations ---------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveObjectUnsupported() {
        new SingletonList<>("a").remove("a");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAllUnsupported() {
        new SingletonList<>("a").addAll(Arrays.asList("b"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAllAtIndexUnsupported() {
        new SingletonList<>("a").addAll(0, Arrays.asList("b"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAllUnsupported() {
        new SingletonList<>("a").removeAll(Collections.singleton("a"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRetainAllUnsupported() {
        new SingletonList<>("a").retainAll(Collections.singleton("a"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testClearUnsupported() {
        new SingletonList<>("a").clear();
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAtIndexUnsupported() {
        new SingletonList<>("a").add(0, "b");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAtIndexUnsupported() {
        new SingletonList<>("a").remove(0);
    }

    /* ---------- Iterator and ListIterator behavior ---------- */

    @Test
    public void testIteratorTraversesSingleElement() {
        SingletonList<String> list = new SingletonList<>("elem");
        Iterator<String> it = list.iterator();
        assertTrue(it.hasNext());
        assertEquals("elem", it.next());
        assertFalse(it.hasNext());
    }

    @Test(expected = NoSuchElementException.class)
    public void testIteratorNextBeyondElementThrows() {
        SingletonList<String> list = new SingletonList<>("elem");
        Iterator<String> it = list.iterator();
        it.next(); // first element
        it.next(); // should throw
    }

    @Test
    public void testListIteratorHasPreviousAndPrevious() {
        SingletonList<String> list = new SingletonList<>("val");
        ListIterator<String> lit = list.listIterator(0);
        assertTrue(lit.hasNext());
        assertEquals(0, lit.nextIndex());
        assertEquals(-1, lit.previousIndex());

        // move forward
        lit.next();
        assertTrue(lit.hasPrevious());
        assertEquals(1, lit.nextIndex());
        assertEquals(0, lit.previousIndex());

        // move back
        assertEquals("val", lit.previous());
        assertFalse(lit.hasPrevious());
        assertEquals(0, lit.nextIndex());
    }

    @Test(expected = NoSuchElementException.class)
    public void testListIteratorPreviousBeforeStartThrows() {
        SingletonList<String> list = new SingletonList<>("x");
        ListIterator<String> lit = list.listIterator(0);
        lit.previous(); // should throw
    }

    @Test(expected = IllegalStateException.class)
    public void testListIteratorSetWithoutNextThrows() {
        SingletonList<String> list = new SingletonList<>("z");
        ListIterator<String> lit = list.listIterator(0);
        lit.set("new"); // illegal because cursor not after next()
    }

    @Test
    public void testListIteratorSetAfterNextUpdatesElement() {
        SingletonList<String> list = new SingletonList<>("old");
        ListIterator<String> lit = list.listIterator(0);
        lit.next(); // now cursor == 1
        lit.set("new");
        assertEquals("new", list.get(0));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testListIteratorRemoveUnsupported() {
        SingletonList<String> list = new SingletonList<>("a");
        ListIterator<String> lit = list.listIterator(0);
        lit.next();
        lit.remove();
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testListIteratorAddUnsupported() {
        SingletonList<String> list = new SingletonList<>("a");
        ListIterator<String> lit = list.listIterator(0);
        lit.add("b");
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testListIteratorInvalidStartIndexThrows() {
        new SingletonList<>("a").listIterator(2);
    }

    /* ---------- subList tests ---------- */

    @Test
    public void testSubListEmptyWhenListUninitialized() {
        SingletonList<String> empty = new SingletonList<>();
        List<String> sub = empty.subList(0, 0);
        assertTrue(sub.isEmpty());
        assertTrue(sub instanceof ArrayList);
    }

    @Test
    public void testSubListEmptyWhenFromEqualsToZeroOnNonEmpty() {
        SingletonList<String> list = new SingletonList<>("only");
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
    public void testSubListInvalidRangeThrows() {
        new SingletonList<>("a").subList(1, 2);
    }

    /* ---------- equals and hashCode ---------- */

    @Test
    public void testEqualsSameInstance() {
        SingletonList<String> list = new SingletonList<>("x");
        assertTrue(list.equals(list));
    }

    @Test
    public void testEqualsWithAnotherSingletonListSameElement() {
        SingletonList<String> a = new SingletonList<>("same");
        SingletonList<String> b = new SingletonList<>("same");
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void testEqualsWithAnotherSingletonListDifferentElement() {
        SingletonList<String> a = new SingletonList<>("a");
        SingletonList<String> b = new SingletonList<>("b");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsWithStandardJavaList() {
        List<String> javaList = Collections.singletonList("elem");
        SingletonList<String> singleton = new SingletonList<>("elem");
        assertTrue(singleton.equals(javaList));
        assertTrue(javaList.equals(singleton)); // List's equals is symmetric
    }

    @Test
    public void testEqualsEmptyLists() {
        SingletonList<String> empty1 = new SingletonList<>();
        SingletonList<String> empty2 = new SingletonList<>();
        assertTrue(empty1.equals(empty2));
        assertTrue(empty1.equals(Collections.emptyList()));
    }

    @Test
    public void testHashCodeEmpty() {
        SingletonList<String> empty = new SingletonList<>();
        assertEquals(1, empty.hashCode());
    }

    @Test
    public void testHashCodeNonEmptyMatchesArraysHashCode() {
        SingletonList<String> list = new SingletonList<>("hash");
        int expected = Arrays.hashCode(new Object[]{"hash"});
        assertEquals(expected, list.hashCode());
    }

    @Test
    public void testEqualsAgainstNonListObject() {
        SingletonList<String> list = new SingletonList<>("x");
        assertFalse(list.equals("not a list"));
    }

    /* ---------- size and isEmpty consistency ---------- */

    @Test
    public void testSizeAndIsEmptyAfterAdd() {
        SingletonList<String> list = new SingletonList<>();
        assertEquals(0, list.size());
        assertTrue(list.isEmpty());

        list.add("one");
        assertEquals(1, list.size());
        assertFalse(list.isEmpty());
    }
}
