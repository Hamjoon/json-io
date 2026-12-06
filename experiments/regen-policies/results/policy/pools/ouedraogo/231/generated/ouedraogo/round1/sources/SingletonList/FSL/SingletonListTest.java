package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class SingletonListTest {

    /* ---------- Constructors & basic state ---------- */

    @Test
    public void testEmptyConstructor() {
        SingletonList<String> list = new SingletonList<>();
        assertEquals(0, list.size());
        assertTrue(list.isEmpty());
        assertFalse(list.contains("anything"));
        assertArrayEquals(new Object[0], list.toArray());
    }

    @Test
    public void testConstructorWithNonNull() {
        SingletonList<String> list = new SingletonList<>("one");
        assertEquals(1, list.size());
        assertFalse(list.isEmpty());
        assertTrue(list.contains("one"));
        assertFalse(list.contains("two"));
        assertEquals("one", list.get(0));
        assertArrayEquals(new Object[]{"one"}, list.toArray());
    }

    @Test
    public void testConstructorWithNullTreatsAsEmpty() {
        SingletonList<String> list = new SingletonList<>(null);
        assertEquals(0, list.size());
        assertTrue(list.isEmpty());
        assertFalse(list.contains(null));
        assertArrayEquals(new Object[0], list.toArray());
    }

    /* ---------- add() behaviour ---------- */

    @Test
    public void testAddWhenEmptySucceeds() {
        SingletonList<String> list = new SingletonList<>();
        assertTrue(list.add("first"));
        assertEquals(1, list.size());
        assertEquals("first", list.get(0));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddWhenAlreadyContainsThrows() {
        SingletonList<String> list = new SingletonList<>("existing");
        list.add("another");
    }

    /* ---------- Unsupported mutating operations ---------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveUnsupported() {
        new SingletonList<>("x").remove("x");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAllUnsupported() {
        new SingletonList<>("x").addAll(Collections.singleton("y"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAllAtIndexUnsupported() {
        new SingletonList<>("x").addAll(0, Collections.singleton("y"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAllUnsupported() {
        new SingletonList<>("x").removeAll(Collections.singleton("x"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRetainAllUnsupported() {
        new SingletonList<>("x").retainAll(Collections.singleton("x"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testClearUnsupported() {
        new SingletonList<>("x").clear();
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAtIndexUnsupported() {
        new SingletonList<>("x").add(0, "y");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAtIndexUnsupported() {
        new SingletonList<>("x").remove(0);
    }

    /* ---------- containsAll ---------- */

    @Test
    public void testContainsAllSingleMatching() {
        SingletonList<String> list = new SingletonList<>("match");
        assertTrue(list.containsAll(Collections.singleton("match")));
    }

    @Test
    public void testContainsAllSingleNonMatching() {
        SingletonList<String> list = new SingletonList<>("match");
        assertFalse(list.containsAll(Collections.singleton("other")));
    }

    @Test
    public void testContainsAllEmptyCollection() {
        SingletonList<String> list = new SingletonList<>("any");
        assertFalse(list.containsAll(Collections.emptyList()));
    }

    @Test
    public void testContainsAllMultipleElements() {
        SingletonList<String> list = new SingletonList<>("any");
        List<String> many = Arrays.asList("any", "extra");
        assertFalse(list.containsAll(many));
    }

    /* ---------- get & set ---------- */

    @Test
    public void testGetValidIndex() {
        SingletonList<String> list = new SingletonList<>("value");
        assertEquals("value", list.get(0));
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testGetInvalidIndex() {
        new SingletonList<>("value").get(1);
    }

    @Test
    public void testSetReplacesElementAndReturnsOld() {
        SingletonList<String> list = new SingletonList<>("old");
        String old = list.set(0, "new");
        assertEquals("old", old);
        assertEquals("new", list.get(0));
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testSetInvalidIndex() {
        new SingletonList<>("x").set(1, "y");
    }

    /* ---------- indexOf / lastIndexOf ---------- */

    @Test
    public void testIndexOfFound() {
        SingletonList<String> list = new SingletonList<>("search");
        assertEquals(0, list.indexOf("search"));
    }

    @Test
    public void testIndexOfNotFound() {
        SingletonList<String> list = new SingletonList<>("search");
        assertEquals(-1, list.indexOf("other"));
    }

    @Test
    public void testLastIndexOfDelegatesToIndexOf() {
        SingletonList<String> list = new SingletonList<>("same");
        assertEquals(list.indexOf("same"), list.lastIndexOf("same"));
    }

    /* ---------- toArray(T[]) variations ---------- */

    @Test
    public void testToArrayWithExactSizeArray() {
        SingletonList<String> list = new SingletonList<>("elem");
        String[] target = new String[1];
        String[] result = list.toArray(target);
        assertSame(target, result);
        assertArrayEquals(new String[]{"elem"}, result);
    }

    @Test
    public void testToArrayWithLargerArray() {
        SingletonList<String> list = new SingletonList<>("elem");
        String[] target = new String[3];
        String[] result = list.toArray(target);
        assertSame(target, result);
        assertEquals("elem", result[0]);
        assertNull(result[1]); // spec: set next element to null
        assertNull(result[2]); // untouched but remains null
    }

    @Test
    public void testToArrayWithZeroLengthArrayCreatesNew() {
        SingletonList<String> list = new SingletonList<>("elem");
        String[] result = list.toArray(new String[0]);
        assertNotSame(new String[0], result);
        assertArrayEquals(new String[]{"elem"}, result);
    }

    @Test
    public void testToArrayWhenEmptyReturnsOriginalIfPossible() {
        SingletonList<String> list = new SingletonList<>();
        String[] target = new String[2];
        String[] result = list.toArray(target);
        assertSame(target, result);
        assertNull(result[0]); // first element set to null per contract
    }

    /* ---------- iterator & listIterator ---------- */

    @Test
    public void testIteratorHasNextAndNext() {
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
    public void testListIteratorForwardAndBackward() {
        SingletonList<String> list = new SingletonList<>("elem");
        ListIterator<String> li = list.listIterator();

        // forward
        assertTrue(li.hasNext());
        assertEquals(0, li.nextIndex());
        assertEquals("elem", li.next());
        assertFalse(li.hasNext());
        assertEquals(1, li.nextIndex());

        // backward
        assertTrue(li.hasPrevious());
        assertEquals(0, li.previousIndex());
        assertEquals("elem", li.previous());
        assertFalse(li.hasPrevious());
        assertEquals(-1, li.previousIndex());
    }

    @Test(expected = NoSuchElementException.class)
    public void testListIteratorNextWhenEmptyThrows() {
        new SingletonList<String>().listIterator().next();
    }

    @Test(expected = NoSuchElementException.class)
    public void testListIteratorPreviousWhenAtStartThrows() {
        new SingletonList<>("x").listIterator().previous();
    }

    @Test
    public void testListIteratorSetAfterNext() {
        SingletonList<String> list = new SingletonList<>("old");
        ListIterator<String> li = list.listIterator();
        li.next();               // move cursor to after element
        li.set("new");           // replace via iterator
        assertEquals("new", list.get(0));
    }

    @Test(expected = IllegalStateException.class)
    public void testListIteratorSetWithoutNextThrows() {
        new SingletonList<>("x").listIterator().set("y");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testListIteratorRemoveUnsupported() {
        new SingletonList<>("x").listIterator().remove();
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testListIteratorAddUnsupported() {
        new SingletonList<>("x").listIterator().add("y");
    }

    @Test
    public void testListIteratorStartIndexZero() {
        ListIterator<String> li = new SingletonList<>("z").listIterator(0);
        assertTrue(li.hasNext());
    }

    @Test
    public void testListIteratorStartIndexOneOnNonEmpty() {
        ListIterator<String> li = new SingletonList<>("z").listIterator(1);
        assertFalse(li.hasNext());
        assertTrue(li.hasPrevious());
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testListIteratorInvalidStartIndex() {
        new SingletonList<>("z").listIterator(2);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testListIteratorInvalidStartIndexWhenEmpty() {
        new SingletonList<String>().listIterator(1);
    }

    /* ---------- subList ---------- */

    @Test
    public void testSubListEmptyWhenFromAndToZero() {
        List<String> sub = new SingletonList<>("a").subList(0, 0);
        assertTrue(sub.isEmpty());
    }

    @Test
    public void testSubListEmptyWhenUnderlyingIsEmpty() {
        List<String> sub = new SingletonList<String>().subList(0, 0);
        assertTrue(sub.isEmpty());
    }

    @Test
    public void testSubListFullSingleton() {
        List<String> sub = new SingletonList<>("only").subList(0, 1);
        assertEquals(1, sub.size());
        assertEquals("only", sub.get(0));
        assertTrue(sub instanceof Collections.SingletonList);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testSubListInvalidRangeThrows() {
        new SingletonList<>("x").subList(1, 2);
    }

    /* ---------- equals & hashCode ---------- */

    @Test
    public void testEqualsReflexive() {
        SingletonList<String> list = new SingletonList<>("val");
        assertTrue(list.equals(list));
    }

    @Test
    public void testEqualsAgainstEmptyList() {
        SingletonList<String> list = new SingletonList<>();
        assertTrue(list.equals(Collections.emptyList()));
    }

    @Test
    public void testEqualsAgainstSingletonListSameElement() {
        SingletonList<String> list = new SingletonList<>("same");
        List<String> other = Collections.singletonList("same");
        assertTrue(list.equals(other));
        assertTrue(other.equals(list));
    }

    @Test
    public void testEqualsAgainstSingletonListDifferentElement() {
        SingletonList<String> list = new SingletonList<>("a");
        List<String> other = Collections.singletonList("b");
        assertFalse(list.equals(other));
    }

    @Test
    public void testEqualsAgainstNonListObject() {
        assertFalse(new SingletonList<>("x").equals("not a list"));
    }

    @Test
    public void testHashCodeMatchesArraysHashCodeWhenNonEmpty() {
        String element = "elem";
        SingletonList<String> list = new SingletonList<>(element);
        int expected = Arrays.hashCode(new Object[]{element});
        assertEquals(expected, list.hashCode());
    }

    @Test
    public void testHashCodeForEmptyList() {
        SingletonList<String> list = new SingletonList<>();
        assertEquals(1, list.hashCode());
    }
}
