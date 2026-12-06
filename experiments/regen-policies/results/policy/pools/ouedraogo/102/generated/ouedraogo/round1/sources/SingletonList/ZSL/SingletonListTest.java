package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class SingletonListTest {

    /*------------------- Constructor & Basic State -------------------*/

    @Test
    public void testEmptyConstructorCreatesEmptyList() {
        SingletonList<String> list = new SingletonList<>();
        assertEquals(0, list.size());
        assertTrue(list.isEmpty());
        assertFalse(list.contains("anything"));
        assertArrayEquals(new Object[0], list.toArray());
    }

    @Test
    public void testConstructorWithNonNullElement() {
        SingletonList<String> list = new SingletonList<>("hello");
        assertEquals(1, list.size());
        assertFalse(list.isEmpty());
        assertTrue(list.contains("hello"));
        assertEquals("hello", list.get(0));
    }

    @Test
    public void testConstructorWithNullTreatsAsEmpty() {
        SingletonList<String> list = new SingletonList<>(null);
        assertEquals(0, list.size());
        assertTrue(list.isEmpty());
        assertFalse(list.contains(null));
        // Adding null later should make it non‑empty
        assertTrue(list.add(null));
        assertEquals(1, list.size());
        assertTrue(list.contains(null));
        assertNull(list.get(0));
    }

    /*------------------- add / set / get -------------------*/

    @Test
    public void testAddWhenEmptySucceeds() {
        SingletonList<Integer> list = new SingletonList<>();
        assertTrue(list.add(42));
        assertEquals(1, list.size());
        assertEquals(Integer.valueOf(42), list.get(0));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddWhenAlreadyHasElementThrows() {
        SingletonList<Integer> list = new SingletonList<>(1);
        list.add(2); // should throw
    }

    @Test
    public void testSetReplacesElementAndReturnsOld() {
        SingletonList<String> list = new SingletonList<>("old");
        String old = list.set(0, "new");
        assertEquals("old", old);
        assertEquals("new", list.get(0));
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testSetInvalidIndexThrows() {
        SingletonList<String> list = new SingletonList<>("x");
        list.set(1, "y");
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testGetInvalidIndexThrows() {
        SingletonList<String> list = new SingletonList<>("x");
        list.get(1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testGetWhenEmptyThrows() {
        SingletonList<String> list = new SingletonList<>();
        list.get(0);
    }

    /*------------------- contains, indexOf, lastIndexOf -------------------*/

    @Test
    public void testContainsAndIndexMethods() {
        SingletonList<String> list = new SingletonList<>("elem");
        assertTrue(list.contains("elem"));
        assertEquals(0, list.indexOf("elem"));
        assertEquals(0, list.lastIndexOf("elem"));
        assertFalse(list.contains("other"));
        assertEquals(-1, list.indexOf("other"));
    }

    @Test
    public void testContainsAll() {
        SingletonList<String> list = new SingletonList<>("a");
        Collection<String> one = Collections.singletonList("a");
        Collection<String> two = Arrays.asList("a", "b");
        assertTrue(list.containsAll(one));
        assertFalse(list.containsAll(two));
    }

    /*------------------- toArray Variants -------------------*/

    @Test
    public void testToArrayWhenEmpty() {
        SingletonList<String> list = new SingletonList<>();
        assertArrayEquals(new Object[0], list.toArray());
    }

    @Test
    public void testToArrayWhenNonEmpty() {
        SingletonList<String> list = new SingletonList<>("x");
        assertArrayEquals(new Object[]{"x"}, list.toArray());
    }

    @Test
    public void testGenericToArrayWithExactSizeArray() {
        SingletonList<String> list = new SingletonList<>("y");
        String[] arr = new String[1];
        String[] result = list.toArray(arr);
        assertSame(arr, result);
        assertArrayEquals(new String[]{"y"}, result);
    }

    @Test
    public void testGenericToArrayWithLargerArray() {
        SingletonList<Integer> list = new SingletonList<>(5);
        Integer[] arr = new Integer[3];
        Integer[] result = list.toArray(arr);
        assertSame(arr, result);
        assertEquals(Integer.valueOf(5), result[0]);
        assertNull(result[1]); // spec says set next element to null
    }

    @Test
    public void testGenericToArrayWithZeroLengthArray() {
        SingletonList<String> list = new SingletonList<>("z");
        String[] result = list.toArray(new String[0]);
        assertNotSame(new String[0], result); // new array allocated
        assertArrayEquals(new String[]{"z"}, result);
    }

    @Test
    public void testGenericToArrayWhenEmptyAndArrayHasSpace() {
        SingletonList<String> list = new SingletonList<>();
        String[] arr = new String[2];
        String[] result = list.toArray(arr);
        assertSame(arr, result);
        assertNull(result[0]); // first element set to null per contract
    }

    /*------------------- Unsupported Operations -------------------*/

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveThrows() {
        new SingletonList<>("x").remove("x");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAllThrows() {
        new SingletonList<>("x").addAll(Arrays.asList("a", "b"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAllAtIndexThrows() {
        new SingletonList<>("x").addAll(0, Arrays.asList("a"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAllThrows() {
        new SingletonList<>("x").removeAll(Collections.singleton("x"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRetainAllThrows() {
        new SingletonList<>("x").retainAll(Collections.singleton("x"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testClearThrows() {
        new SingletonList<>("x").clear();
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAtIndexThrows() {
        new SingletonList<>("x").add(0, "y");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAtIndexThrows() {
        new SingletonList<>("x").remove(0);
    }

    /*------------------- Iterator & ListIterator -------------------*/

    @Test
    public void testIteratorWorksWhenNonEmpty() {
        SingletonList<String> list = new SingletonList<>("it");
        Iterator<String> it = list.iterator();
        assertTrue(it.hasNext());
        assertEquals("it", it.next());
        assertFalse(it.hasNext());
        try {
            it.next();
            fail("Expected NoSuchElementException");
        } catch (NoSuchElementException ignored) {}
    }

    @Test
    public void testIteratorWorksWhenEmpty() {
        SingletonList<String> list = new SingletonList<>();
        Iterator<String> it = list.iterator();
        assertFalse(it.hasNext());
        try {
            it.next();
            fail("Expected NoSuchElementException");
        } catch (NoSuchElementException ignored) {}
    }

    @Test
    public void testListIteratorForwardAndBackward() {
        SingletonList<String> list = new SingletonList<>("li");
        ListIterator<String> lit = list.listIterator();

        // forward
        assertTrue(lit.hasNext());
        assertEquals(0, lit.nextIndex());
        assertEquals("li", lit.next());
        assertFalse(lit.hasNext());
        assertEquals(1, lit.nextIndex());

        // backward
        assertTrue(lit.hasPrevious());
        assertEquals(0, lit.previousIndex());
        assertEquals("li", lit.previous());
        assertFalse(lit.hasPrevious());
        assertEquals(-1, lit.previousIndex());
    }

    @Test
    public void testListIteratorSetUpdatesUnderlyingElement() {
        SingletonList<String> list = new SingletonList<>("first");
        ListIterator<String> lit = list.listIterator();
        lit.next(); // move cursor to after element
        lit.set("second");
        assertEquals("second", list.get(0));
    }

    @Test(expected = IllegalStateException.class)
    public void testListIteratorSetWithoutMovingCursorThrows() {
        SingletonList<String> list = new SingletonList<>("a");
        ListIterator<String> lit = list.listIterator();
        // cursor still at start; set should fail
        lit.set("b");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testListIteratorRemoveThrows() {
        SingletonList<String> list = new SingletonList<>("a");
        ListIterator<String> lit = list.listIterator();
        lit.next();
        lit.remove();
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testListIteratorAddThrows() {
        new SingletonList<>("a").listIterator().add("b");
    }

    @Test
    public void testListIteratorStartAtIndexZero() {
        SingletonList<String> list = new SingletonList<>("z");
        ListIterator<String> lit = list.listIterator(0);
        assertTrue(lit.hasNext());
    }

    @Test
    public void testListIteratorStartAtIndexOneWhenNonEmpty() {
        SingletonList<String> list = new SingletonList<>("z");
        ListIterator<String> lit = list.listIterator(1);
        assertFalse(lit.hasNext());
        assertTrue(lit.hasPrevious());
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testListIteratorStartAtInvalidIndexThrows() {
        new SingletonList<>("z").listIterator(2);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testListIteratorStartAtOneWhenEmptyThrows() {
        new SingletonList<>().listIterator(1);
    }

    /*------------------- subList -------------------*/

    @Test
    public void testSubListOnEmptyReturnsEmptyArrayList() {
        SingletonList<String> empty = new SingletonList<>();
        List<String> sub = empty.subList(0, 0);
        assertTrue(sub instanceof ArrayList);
        assertTrue(sub.isEmpty());
    }

    @Test
    public void testSubListOnEmptyWithNonZeroRangeReturnsEmptyArrayList() {
        SingletonList<String> empty = new SingletonList<>();
        List<String> sub = empty.subList(0, 1);
        assertTrue(sub instanceof ArrayList);
        assertTrue(sub.isEmpty());
    }

    @Test
    public void testSubListOnSingletonReturnsSingletonList() {
        SingletonList<String> list = new SingletonList<>("solo");
        List<String> sub = list.subList(0, 1);
        assertEquals(Collections.singletonList("solo"), sub);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testSubListInvalidRangeThrows() {
        new SingletonList<>("x").subList(1, 2);
    }

    /*------------------- equals & hashCode -------------------*/

    @Test
    public void testEqualsWithSelf() {
        SingletonList<String> list = new SingletonList<>("eq");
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
    public void testEqualsWithRegularListHavingSameSingleElement() {
        SingletonList<Integer> singleton = new SingletonList<>(5);
        List<Integer> regular = Collections.singletonList(5);
        assertTrue(singleton.equals(regular));
        assertTrue(regular.equals(singleton));
    }

    @Test
    public void testEqualsWithEmptySingletonAndEmptyList() {
        SingletonList<String> empty = new SingletonList<>();
        List<String> emptyList = Collections.emptyList();
        assertTrue(empty.equals(emptyList));
        assertTrue(emptyList.equals(empty));
    }

    @Test
    public void testEqualsWithDifferentSizeLists() {
        SingletonList<String> singleton = new SingletonList<>("x");
        List<String> twoElements = Arrays.asList("x", "y");
        assertFalse(singleton.equals(twoElements));
    }

    @Test
    public void testHashCodeEmpty() {
        SingletonList<String> empty = new SingletonList<>();
        assertEquals(1, empty.hashCode());
    }

    @Test
    public void testHashCodeNonEmptyMatchesArraysHashCode() {
        String element = "hashMe";
        SingletonList<String> list = new SingletonList<>(element);
        int expected = Arrays.hashCode(new Object[]{element});
        assertEquals(expected, list.hashCode());
    }
}
