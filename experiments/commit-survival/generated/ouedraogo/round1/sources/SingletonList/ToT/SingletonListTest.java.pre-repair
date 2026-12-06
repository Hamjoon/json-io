package com.cedarsoftware.io.util;

import org.junit.Test;
import org.junit.Before;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.NoSuchElementException;
import java.util.Objects;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SingletonListTest {

    private static final String ELEMENT = "element";
    private static final String OTHER = "other";

    private SingletonList<String> emptyList;
    private SingletonList<String> singletonList;

    @Before
    public void setUp() {
        emptyList = new SingletonList<>();               // UNINITIALIZED
        singletonList = new SingletonList<>(ELEMENT);   // contains ELEMENT
    }

    /* ---------- size & isEmpty ---------- */
    @Test
    public void testSizeAndIsEmpty() {
        assertEquals(0, emptyList.size());
        assertTrue(emptyList.isEmpty());

        assertEquals(1, singletonList.size());
        assertFalse(singletonList.isEmpty());
    }

    /* ---------- contains ---------- */
    @Test
    public void testContains() {
        assertFalse(emptyList.contains(ELEMENT));
        assertFalse(emptyList.contains(null));

        assertTrue(singletonList.contains(ELEMENT));
        assertFalse(singletonList.contains(OTHER));
        assertFalse(singletonList.contains(null));
    }

    /* ---------- iterator ---------- */
    @Test
    public void testIterator() {
        Iterator<String> it = emptyList.iterator();
        assertFalse(it.hasNext());

        it = singletonList.iterator();
        assertTrue(it.hasNext());
        assertEquals(ELEMENT, it.next());
        assertFalse(it.hasNext());
        try {
            it.next();
            fail("Expected NoSuchElementException");
        } catch (NoSuchElementException ignored) { }
    }

    /* ---------- toArray (Object[]) ---------- */
    @Test
    public void testToArrayObject() {
        Object[] emptyArr = emptyList.toArray();
        assertEquals(0, emptyArr.length);

        Object[] singletonArr = singletonList.toArray();
        assertArrayEquals(new Object[]{ELEMENT}, singletonArr);
    }

    /* ---------- toArray(T[]) ---------- */
    @Test
    public void testToArrayTyped() {
        // Empty list, array larger than needed
        String[] larger = new String[3];
        larger[0] = "x";
        larger[1] = "y";
        larger[2] = "z";
        String[] result = emptyList.toArray(larger);
        assertSame(larger, result);
        assertNull(result[0]); // first slot cleared

        // Empty list, zero‑length array
        String[] zero = new String[0];
        String[] created = emptyList.toArray(zero);
        assertEquals(0, created.length);

        // Non‑empty list, array length == 1
        String[] one = new String[1];
        String[] filled = singletonList.toArray(one);
        assertSame(one, filled);
        assertEquals(ELEMENT, filled[0]);

        // Non‑empty list, array length > 1
        String[] many = new String[3];
        many[0] = "old";
        many[1] = "old2";
        many[2] = "old3";
        String[] manyResult = singletonList.toArray(many);
        assertSame(many, manyResult);
        assertEquals(ELEMENT, manyResult[0]);
        assertNull(manyResult[1]);

        // Non‑empty list, zero‑length array (new array created)
        String[] zeroLen = new String[0];
        String[] newArr = singletonList.toArray(zeroLen);
        assertEquals(1, newArr.length);
        assertEquals(ELEMENT, newArr[0]);
    }

    /* ---------- add ---------- */
    @Test
    public void testAddToEmpty() {
        SingletonList<String> list = new SingletonList<>();
        assertTrue(list.add("new"));
        assertEquals(1, list.size());
        assertEquals("new", list.get(0));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddToNonEmptyThrows() {
        singletonList.add("another");
    }

    /* ---------- remove (unsupported) ---------- */
    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveUnsupported() {
        emptyList.remove("anything");
    }

    /* ---------- containsAll ---------- */
    @Test
    public void testContainsAll() {
        List<String> singleMatch = Collections.singletonList(ELEMENT);
        List<String> singleMismatch = Collections.singletonList(OTHER);
        List<String> twoElements = Arrays.asList(ELEMENT, OTHER);

        assertTrue(singletonList.containsAll(singleMatch));
        assertFalse(singletonList.containsAll(singleMismatch));
        assertFalse(singletonList.containsAll(twoElements));

        assertTrue(emptyList.containsAll(Collections.emptyList()));
        assertFalse(emptyList.containsAll(singleMatch));
    }

    /* ---------- addAll (unsupported) ---------- */
    @Test(expected = UnsupportedOperationException.class)
    public void testAddAllUnsupported() {
        singletonList.addAll(Collections.singletonList("x"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAllAtIndexUnsupported() {
        singletonList.addAll(0, Collections.singletonList("x"));
    }

    /* ---------- removeAll (unsupported) ---------- */
    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAllUnsupported() {
        singletonList.removeAll(Collections.singletonList(ELEMENT));
    }

    /* ---------- retainAll (unsupported) ---------- */
    @Test(expected = UnsupportedOperationException.class)
    public void testRetainAllUnsupported() {
        singletonList.retainAll(Collections.singletonList(ELEMENT));
    }

    /* ---------- clear (unsupported) ---------- */
    @Test(expected = UnsupportedOperationException.class)
    public void testClearUnsupported() {
        singletonList.clear();
    }

    /* ---------- get ---------- */
    @Test
    public void testGet() {
        assertEquals(ELEMENT, singletonList.get(0));
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testGetEmptyThrows() {
        emptyList.get(0);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testGetBadIndexThrows() {
        singletonList.get(1);
    }

    /* ---------- set ---------- */
    @Test
    public void testSetReplacesElement() {
        String old = singletonList.set(0, OTHER);
        assertEquals(ELEMENT, old);
        assertEquals(OTHER, singletonList.get(0));
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testSetBadIndexThrows() {
        singletonList.set(1, "x");
    }

    /* ---------- add(index, element) (unsupported) ---------- */
    @Test(expected = UnsupportedOperationException.class)
    public void testAddAtIndexUnsupported() {
        singletonList.add(0, "x");
    }

    /* ---------- remove(index) (unsupported) ---------- */
    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAtIndexUnsupported() {
        singletonList.remove(0);
    }

    /* ---------- indexOf / lastIndexOf ---------- */
    @Test
    public void testIndexOf() {
        assertEquals(0, singletonList.indexOf(ELEMENT));
        assertEquals(-1, singletonList.indexOf(OTHER));
        assertEquals(-1, emptyList.indexOf(ELEMENT));
    }

    @Test
    public void testLastIndexOf() {
        assertEquals(0, singletonList.lastIndexOf(ELEMENT));
        assertEquals(-1, singletonList.lastIndexOf(OTHER));
    }

    /* ---------- listIterator() ---------- */
    @Test
    public void testListIteratorEmpty() {
        ListIterator<String> it = emptyList.listIterator();
        assertFalse(it.hasNext());
        assertFalse(it.hasPrevious());
        try {
            it.next();
            fail("Expected NoSuchElementException");
        } catch (NoSuchElementException ignored) { }
        try {
            it.previous();
            fail("Expected NoSuchElementException");
        } catch (NoSuchElementException ignored) { }
    }

    @Test
    public void testListIteratorNonEmpty() {
        ListIterator<String> it = singletonList.listIterator();
        assertTrue(it.hasNext());
        assertFalse(it.hasPrevious());
        assertEquals(0, it.nextIndex());
        assertEquals(-1, it.previousIndex());

        // next()
        assertEquals(ELEMENT, it.next());
        assertFalse(it.hasNext());
        assertTrue(it.hasPrevious());
        assertEquals(1, it.nextIndex());
        assertEquals(0, it.previousIndex());

        // previous()
        assertEquals(ELEMENT, it.previous());
        assertTrue(it.hasNext());
        assertFalse(it.hasPrevious());

        // set() allowed only after next()
        it.next(); // move forward again
        it.set(OTHER);
        assertEquals(OTHER, singletonList.get(0));

        // illegal set()
        it.previous(); // back to before element
        try {
            it.set("illegal");
            fail("Expected IllegalStateException");
        } catch (IllegalStateException ignored) { }

        // remove() and add() unsupported
        try {
            it.remove();
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }

        try {
            it.add("x");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    /* ---------- listIterator(int) ---------- */
    @Test
    public void testListIteratorWithIndex() {
        // Empty list: only index 0 is allowed
        ListIterator<String> itEmpty0 = emptyList.listIterator(0);
        assertFalse(itEmpty0.hasNext());

        // Non‑empty list: index 0 (before element) and index 1 (after element) are allowed
        ListIterator<String> it0 = singletonList.listIterator(0);
        assertTrue(it0.hasNext());
        assertEquals(ELEMENT, it0.next());

        ListIterator<String> it1 = singletonList.listIterator(1);
        assertFalse(it1.hasNext());
        assertTrue(it1.hasPrevious());
        assertEquals(ELEMENT, it1.previous());
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testListIteratorBadIndexThrows() {
        singletonList.listIterator(2);
    }

    /* ---------- subList ---------- */
    @Test
    public void testSubListEmpty() {
        List<String> sub = emptyList.subList(0, 0);
        assertTrue(sub.isEmpty());
        assertEquals(0, sub.size());
    }

    @Test
    public void testSubListFull() {
        List<String> sub = singletonList.subList(0, 1);
        assertEquals(1, sub.size());
        assertEquals(ELEMENT, sub.get(0));
        assertTrue(sub instanceof java.util.Collections.SingletonList);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testSubListBadRangeThrows() {
        singletonList.subList(1, 2);
    }

    /* ---------- equals ---------- */
    @Test
    public void testEqualsSelf() {
        assertTrue(singletonList.equals(singletonList));
    }

    @Test
    public void testEqualsOtherListSameElement() {
        List<String> other = Collections.singletonList(ELEMENT);
        assertTrue(singletonList.equals(other));
        assertTrue(other.equals(singletonList));
    }

    @Test
    public void testEqualsOtherListDifferentElement() {
        List<String> other = Collections.singletonList(OTHER);
        assertFalse(singletonList.equals(other));
    }

    @Test
    public void testEqualsEmpty() {
        List<String> other = Collections.emptyList();
        assertTrue(emptyList.equals(other));
        assertTrue(other.equals(emptyList));
    }

    @Test
    public void testEqualsNonList() {
        assertFalse(singletonList.equals("not a list"));
    }

    /* ---------- hashCode ---------- */
    @Test
    public void testHashCodeEmpty() {
        assertEquals(1, emptyList.hashCode());
    }

    @Test
    public void testHashCodeNonEmpty() {
        int expected = java.util.Arrays.hashCode(new Object[]{ELEMENT});
        assertEquals(expected, singletonList.hashCode());
    }
}
