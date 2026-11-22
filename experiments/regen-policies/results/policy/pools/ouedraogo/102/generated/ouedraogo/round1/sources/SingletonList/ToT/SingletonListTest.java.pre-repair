package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class SingletonListTest {

    /* -------------------- size() & isEmpty() -------------------- */
    @Test
    public void testSizeAndIsEmpty() {
        SingletonList<String> empty = new SingletonList<>();
        assertEquals(0, empty.size());
        assertTrue(empty.isEmpty());

        SingletonList<String> withElement = new SingletonList<>("foo");
        assertEquals(1, withElement.size());
        assertFalse(withElement.isEmpty());
    }

    /* -------------------- contains(Object) -------------------- */
    @Test
    public void testContains() {
        SingletonList<Integer> list = new SingletonList<>(42);
        assertTrue(list.contains(42));
        assertFalse(list.contains(7));

        SingletonList<Integer> empty = new SingletonList<>();
        assertFalse(empty.contains(42));
    }

    /* -------------------- iterator() -------------------- */
    @Test
    public void testIterator() {
        SingletonList<String> list = new SingletonList<>("bar");
        Iterator<String> it = list.iterator();

        assertTrue(it.hasNext());
        assertEquals("bar", it.next());
        assertFalse(it.hasNext());

        try {
            it.next();
            fail("Expected NoSuchElementException");
        } catch (NoSuchElementException ignored) { }

        // empty list iterator
        SingletonList<String> empty = new SingletonList<>();
        Iterator<String> emptyIt = empty.iterator();
        assertFalse(emptyIt.hasNext());
        try {
            emptyIt.next();
            fail("Expected NoSuchElementException for empty iterator");
        } catch (NoSuchElementException ignored) { }
    }

    /* -------------------- toArray() -------------------- */
    @Test
    public void testToArray() {
        SingletonList<String> empty = new SingletonList<>();
        assertArrayEquals(new Object[0], empty.toArray());

        SingletonList<String> list = new SingletonList<>("baz");
        assertArrayEquals(new Object[]{"baz"}, list.toArray());
    }

    /* -------------------- toArray(T[] a) -------------------- */
    @Test
    public void testToArrayWithSuppliedArray() {
        SingletonList<String> list = new SingletonList<>("hello");

        // a larger than needed
        String[] bigger = new String[3];
        String[] result1 = list.toArray(bigger);
        assertSame(bigger, result1);
        assertEquals("hello", result1[0]);
        assertNull(result1[1]);
        assertNull(result1[2]);

        // a exact size
        String[] exact = new String[1];
        String[] result2 = list.toArray(exact);
        assertSame(exact, result2);
        assertEquals("hello", result2[0]);

        // a smaller (zero length) -> new array created
        String[] smaller = new String[0];
        String[] result3 = list.toArray(smaller);
        assertNotSame(smaller, result3);
        assertEquals(1, result3.length);
        assertEquals("hello", result3[0]);

        // empty list with non‑empty array
        SingletonList<String> empty = new SingletonList<>();
        String[] arr = new String[2];
        String[] emptyResult = empty.toArray(arr);
        assertSame(arr, emptyResult);
        assertNull(arr[0]); // first slot cleared per contract
    }

    /* -------------------- add(T) -------------------- */
    @Test
    public void testAdd() {
        SingletonList<Integer> empty = new SingletonList<>();
        assertTrue(empty.add(99));
        assertEquals(1, empty.size());
        assertEquals(Integer.valueOf(99), empty.get(0));

        try {
            empty.add(100);
            fail("Expected UnsupportedOperationException when adding second element");
        } catch (UnsupportedOperationException ignored) { }
    }

    /* -------------------- remove(Object) -------------------- */
    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveObjectUnsupported() {
        new SingletonList<>("x").remove("x");
    }

    /* -------------------- containsAll(Collection) -------------------- */
    @Test
    public void testContainsAll() {
        SingletonList<String> list = new SingletonList<>("alpha");
        Collection<String> singleMatch = Collections.singleton("alpha");
        Collection<String> singleNoMatch = Collections.singleton("beta");
        Collection<String> multi = Arrays.asList("alpha", "beta");

        assertTrue(list.containsAll(singleMatch));
        assertFalse(list.containsAll(singleNoMatch));
        assertFalse(list.containsAll(multi));
    }

    /* -------------------- addAll(Collection) -------------------- */
    @Test(expected = UnsupportedOperationException.class)
    public void testAddAllUnsupported() {
        new SingletonList<>("y").addAll(Collections.singleton("z"));
    }

    /* -------------------- addAll(int, Collection) -------------------- */
    @Test(expected = UnsupportedOperationException.class)
    public void testAddAllAtIndexUnsupported() {
        new SingletonList<>("y").addAll(0, Collections.singleton("z"));
    }

    /* -------------------- removeAll(Collection) -------------------- */
    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAllUnsupported() {
        new SingletonList<>("z").removeAll(Collections.singleton("z"));
    }

    /* -------------------- retainAll(Collection) -------------------- */
    @Test(expected = UnsupportedOperationException.class)
    public void testRetainAllUnsupported() {
        new SingletonList<>("z").retainAll(Collections.singleton("z"));
    }

    /* -------------------- clear() -------------------- */
    @Test(expected = UnsupportedOperationException.class)
    public void testClearUnsupported() {
        new SingletonList<>("clearMe").clear();
    }

    /* -------------------- get(int) -------------------- */
    @Test
    public void testGet() {
        SingletonList<String> list = new SingletonList<>("elem");
        assertEquals("elem", list.get(0));

        try {
            list.get(1);
            fail("Expected IndexOutOfBoundsException for index 1");
        } catch (IndexOutOfBoundsException ignored) { }

        try {
            new SingletonList<>().get(0);
            fail("Expected IndexOutOfBoundsException for empty list");
        } catch (IndexOutOfBoundsException ignored) { }
    }

    /* -------------------- set(int, T) -------------------- */
    @Test
    public void testSet() {
        SingletonList<String> list = new SingletonList<>("old");
        String previous = list.set(0, "new");
        assertEquals("old", previous);
        assertEquals("new", list.get(0));

        // Setting on an empty list (index 0 is still valid)
        SingletonList<String> empty = new SingletonList<>();
        String prevEmpty = empty.set(0, "first");
        assertTrue(prevEmpty == SingletonList.UNINITIALIZED);
        assertEquals("first", empty.get(0));
    }

    /* -------------------- add(int, T) -------------------- */
    @Test(expected = UnsupportedOperationException.class)
    public void testAddAtIndexUnsupported() {
        new SingletonList<>("a").add(0, "b");
    }

    /* -------------------- remove(int) -------------------- */
    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAtIndexUnsupported() {
        new SingletonList<>("a").remove(0);
    }

    /* -------------------- indexOf(Object) & lastIndexOf(Object) -------------------- */
    @Test
    public void testIndexOf() {
        SingletonList<Integer> list = new SingletonList<>(10);
        assertEquals(0, list.indexOf(10));
        assertEquals(-1, list.indexOf(5));

        SingletonList<Integer> empty = new SingletonList<>();
        assertEquals(-1, empty.indexOf(10));
    }

    @Test
    public void testLastIndexOf() {
        SingletonList<String> list = new SingletonList<>("same");
        assertEquals(0, list.lastIndexOf("same"));
        assertEquals(-1, list.lastIndexOf("other"));
    }

    /* -------------------- listIterator() -------------------- */
    @Test
    public void testListIteratorBasic() {
        SingletonList<String> list = new SingletonList<>("it");
        ListIterator<String> it = list.listIterator();

        assertTrue(it.hasNext());
        assertEquals(0, it.nextIndex());
        assertEquals("it", it.next());
        assertFalse(it.hasNext());
        assertEquals(1, it.nextIndex());

        // previous side
        assertTrue(it.hasPrevious());
        assertEquals(0, it.previousIndex());
        assertEquals("it", it.previous());
        assertFalse(it.hasPrevious());

        // set after moving forward
        it.next(); // move to after element
        it.set("changed");
        assertEquals("changed", list.get(0));

        // illegal set when cursor not after next()
        it = list.listIterator();
        try {
            it.set("illegal");
            fail("Expected IllegalStateException for set without next()");
        } catch (IllegalStateException ignored) { }

        // unsupported add
        try {
            it.add("x");
            fail("Expected UnsupportedOperationException for add()");
        } catch (UnsupportedOperationException ignored) { }

        // unsupported remove
        try {
            it.remove();
            fail("Expected UnsupportedOperationException for remove()");
        } catch (UnsupportedOperationException ignored) { }
    }

    /* -------------------- listIterator(int) -------------------- */
    @Test
    public void testListIteratorWithIndex() {
        // empty list: only index 0 allowed
        SingletonList<String> empty = new SingletonList<>();
        ListIterator<String> emptyIt = empty.listIterator(0);
        assertFalse(emptyIt.hasNext());

        try {
            empty.listIterator(1);
            fail("Expected IndexOutOfBoundsException for empty list index 1");
        } catch (IndexOutOfBoundsException ignored) { }

        // non‑empty list
        SingletonList<String> list = new SingletonList<>("elem");
        ListIterator<String> it0 = list.listIterator(0);
        assertTrue(it0.hasNext());
        assertEquals("elem", it0.next());

        ListIterator<String> it1 = list.listIterator(1);
        assertFalse(it1.hasNext());
        assertTrue(it1.hasPrevious());
        assertEquals("elem", it1.previous());

        try {
            list.listIterator(2);
            fail("Expected IndexOutOfBoundsException for index 2");
        } catch (IndexOutOfBoundsException ignored) { }
    }

    /* -------------------- subList(int, int) -------------------- */
    @Test
    public void testSubList() {
        // empty list returns empty sublist for any valid range
        SingletonList<String> empty = new SingletonList<>();
        List<String> subEmpty = empty.subList(0, 0);
        assertTrue(subEmpty.isEmpty());

        // non‑empty list, empty range
        SingletonList<String> list = new SingletonList<>("only");
        List<String> subZero = list.subList(0, 0);
        assertTrue(subZero.isEmpty());

        // full range returns singleton list
        List<String> subFull = list.subList(0, 1);
        assertEquals(1, subFull.size());
        assertEquals("only", subFull.get(0));
        assertTrue(subFull instanceof Collections.SingletonList);

        // invalid ranges
        try {
            list.subList(1, 1);
            fail("Expected IndexOutOfBoundsException for fromIndex 1");
        } catch (IndexOutOfBoundsException ignored) { }

        try {
            list.subList(0, 2);
            fail("Expected IndexOutOfBoundsException for toIndex 2");
        } catch (IndexOutOfBoundsException ignored) { }
    }

    /* -------------------- equals(Object) -------------------- */
    @Test
    public void testEquals() {
        SingletonList<String> a = new SingletonList<>("x");
        SingletonList<String> b = new SingletonList<>("x");
        SingletonList<String> c = new SingletonList<>("y");
        SingletonList<String> empty = new SingletonList<>();

        // reflexive
        assertTrue(a.equals(a));

        // symmetric with another SingletonList
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // different element
        assertFalse(a.equals(c));

        // compare with standard List
        List<String> stdSingleton = Collections.singletonList("x");
        assertTrue(a.equals(stdSingleton));
        assertTrue(stdSingleton.equals(a));

        // compare empty lists
        assertTrue(empty.equals(new SingletonList<>()));
        assertTrue(empty.equals(Collections.emptyList()));

        // different size
        assertFalse(a.equals(Collections.emptyList()));

        // non‑list object
        assertFalse(a.equals("not a list"));
    }

    /* -------------------- hashCode() -------------------- */
    @Test
    public void testHashCode() {
        SingletonList<Integer> list = new SingletonList<>(5);
        int expected = Arrays.hashCode(new Object[]{5});
        assertEquals(expected, list.hashCode());

        SingletonList<Integer> empty = new SingletonList<>();
        assertEquals(1, empty.hashCode());
    }
}
