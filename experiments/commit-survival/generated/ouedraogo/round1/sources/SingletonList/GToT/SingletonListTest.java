package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.*;

public class SingletonListTest {

    /* ---------------------------------------------------------------------- */
    /*  1.  Public method signatures                                            */
    /* ---------------------------------------------------------------------- */
    // size()
    // isEmpty()
    // contains(Object o)
    // iterator()
    // toArray()
    // <T1> T1[] toArray(T1[] a)
    // add(T t)
    // remove(Object o)
    // containsAll(Collection<?> c)
    // addAll(Collection<? extends T> c)
    // addAll(int index, Collection<? extends T> c)
    // removeAll(Collection<?> c)
    // retainAll(Collection<?> c)
    // clear()
    // get(int index)
    // set(int index, T element)
    // add(int index, T element)
    // remove(int index)
    // indexOf(Object o)
    // lastIndexOf(Object o)
    // listIterator()
    // listIterator(int index)
    // subList(int fromIndex, int toIndex)
    // equals(Object o)
    // hashCode()

    /* ---------------------------------------------------------------------- */
    /*  2.  Basic functionality tests                                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSizeAndIsEmpty() {
        SingletonList<String> empty = new SingletonList<>();
        assertEquals(0, empty.size());
        assertTrue(empty.isEmpty());

        SingletonList<String> singleton = new SingletonList<>("one");
        assertEquals(1, singleton.size());
        assertFalse(singleton.isEmpty());
    }

    @Test
    public void testContains() {
        SingletonList<Integer> list = new SingletonList<>(42);
        assertTrue(list.contains(42));
        assertFalse(list.contains(99));
        assertFalse(new SingletonList<Integer>().contains(42));
    }

    @Test
    public void testIteratorBasic() {
        SingletonList<String> list = new SingletonList<>("hello");
        Iterator<String> it = list.iterator();
        assertTrue(it.hasNext());
        assertEquals("hello", it.next());
        assertFalse(it.hasNext());
    }

    @Test(expected = NoSuchElementException.class)
    public void testIteratorNextWhenEmpty() {
        SingletonList<String> empty = new SingletonList<>();
        empty.iterator().next(); // should throw
    }

    @Test
    public void testToArrayEmpty() {
        SingletonList<String> empty = new SingletonList<>();
        Object[] arr = empty.toArray();
        assertEquals(0, arr.length);
    }

    @Test
    public void testToArraySingleton() {
        SingletonList<String> list = new SingletonList<>("test");
        Object[] arr = list.toArray();
        assertArrayEquals(new Object[]{"test"}, arr);
    }

    @Test
    public void testToArrayGenericVariousLengths() {
        SingletonList<String> list = new SingletonList<>("elem");

        // a length 0 array -> new array of size 1 is created
        String[] a0 = new String[0];
        String[] r0 = list.toArray(a0);
        assertArrayEquals(new String[]{"elem"}, r0);
        assertEquals(1, r0.length);

        // a length 1 array -> element placed at index 0
        String[] a1 = new String[1];
        String[] r1 = list.toArray(a1);
        assertSame(a1, r1);
        assertEquals("elem", r1[0]);

        // a length >1 array -> element at 0, null at 1
        String[] a2 = new String[3];
        String[] r2 = list.toArray(a2);
        assertSame(a2, r2);
        assertEquals("elem", r2[0]);
        assertNull(r2[1]);
    }

    @Test
    public void testAddWhenEmpty() {
        SingletonList<Integer> list = new SingletonList<>();
        assertTrue(list.add(5));
        assertEquals(Integer.valueOf(5), list.get(0));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddWhenNotEmptyThrows() {
        SingletonList<Integer> list = new SingletonList<>(1);
        list.add(2); // should throw
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveThrows() {
        new SingletonList<>("x").remove("x");
    }

    @Test
    public void testContainsAll() {
        SingletonList<String> list = new SingletonList<>("a");
        Collection<String> collOne = Collections.singleton("a");
        Collection<String> collTwo = Arrays.asList("a", "b");
        assertTrue(list.containsAll(collOne));
        assertFalse(list.containsAll(collTwo));
        assertFalse(list.containsAll(Collections.emptyList()));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAllThrows() {
        new SingletonList<String>().addAll(Arrays.asList("a", "b"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAllAtIndexThrows() {
        new SingletonList<String>().addAll(0, Arrays.asList("a"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAllThrows() {
        new SingletonList<String>().removeAll(Collections.singleton("x"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRetainAllThrows() {
        new SingletonList<String>().retainAll(Collections.singleton("x"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testClearThrows() {
        new SingletonList<String>().clear();
    }

    @Test
    public void testGetValid() {
        SingletonList<String> list = new SingletonList<>("val");
        assertEquals("val", list.get(0));
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testGetInvalidIndex() {
        new SingletonList<String>("x").get(1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testGetWhenEmpty() {
        new SingletonList<String>().get(0);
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
        new SingletonList<String>("x").set(1, "y");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAtIndexThrows() {
        new SingletonList<String>("x").add(0, "y");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAtIndexThrows() {
        new SingletonList<String>("x").remove(0);
    }

    @Test
    public void testIndexOfAndLastIndexOf() {
        SingletonList<String> list = new SingletonList<>("elem");
        assertEquals(0, list.indexOf("elem"));
        assertEquals(0, list.lastIndexOf("elem"));
        assertEquals(-1, list.indexOf("other"));
        assertEquals(-1, list.lastIndexOf("other"));
    }

    /* ---------------------------------------------------------------------- */
    /*  3.  ListIterator tests                                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testListIteratorBasic() {
        SingletonList<Integer> list = new SingletonList<>(10);
        ListIterator<Integer> it = list.listIterator();

        // initially cursor = 0
        assertTrue(it.hasNext());
        assertFalse(it.hasPrevious());
        assertEquals(0, it.nextIndex());
        assertEquals(-1, it.previousIndex());

        // next()
        assertEquals(Integer.valueOf(10), it.next());
        assertFalse(it.hasNext());
        assertTrue(it.hasPrevious());
        assertEquals(1, it.nextIndex());
        assertEquals(0, it.previousIndex());

        // previous()
        assertEquals(Integer.valueOf(10), it.previous());
        assertTrue(it.hasNext());
        assertFalse(it.hasPrevious());

        // set() after a successful next()
        it.next(); // move to element again
        it.set(20);
        assertEquals(Integer.valueOf(20), list.get(0));

        // illegal state for set()
        ListIterator<Integer> fresh = list.listIterator();
        try {
            fresh.set(30);
            fail("Expected IllegalStateException for set() before next()");
        } catch (IllegalStateException ignored) { }

        // remove() and add() are unsupported
        try {
            fresh.remove();
            fail("Expected UnsupportedOperationException for remove()");
        } catch (UnsupportedOperationException ignored) { }

        try {
            fresh.add(40);
            fail("Expected UnsupportedOperationException for add()");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testListIteratorBounds() {
        // Empty list: only index 0 is allowed
        SingletonList<String> empty = new SingletonList<>();
        ListIterator<String> it0 = empty.listIterator(0);
        assertFalse(it0.hasNext());

        try {
            empty.listIterator(1);
            fail("Expected IndexOutOfBoundsException for index 1 on empty list");
        } catch (IndexOutOfBoundsException ignored) { }

        // Non‑empty list: index 0 and 1 are allowed
        SingletonList<String> list = new SingletonList<>("x");
        ListIterator<String> it1 = list.listIterator(0);
        assertTrue(it1.hasNext());

        ListIterator<String> it2 = list.listIterator(1);
        assertFalse(it2.hasNext());
    }

    /* ---------------------------------------------------------------------- */
    /*  4.  SubList tests                                                     */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSubListEmptyList() {
        SingletonList<String> empty = new SingletonList<>();
        List<String> sub = empty.subList(0, 0);
        assertTrue(sub.isEmpty());
    }

    @Test
    public void testSubListSingletonValid() {
        SingletonList<String> list = new SingletonList<>("only");
        List<String> sub = list.subList(0, 1);
        assertEquals(1, sub.size());
        assertEquals("only", sub.get(0));
        assertTrue(sub instanceof java.util.Collections.SingletonList);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testSubListInvalidRange() {
        new SingletonList<>("x").subList(0, 2);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testSubListInvalidFromIndex() {
        new SingletonList<>("x").subList(1, 1);
    }

    /* ---------------------------------------------------------------------- */
    /*  5.  equals() and hashCode()                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testEqualsAndHashCode() {
        SingletonList<String> a = new SingletonList<>("same");
        SingletonList<String> b = new SingletonList<>("same");
        SingletonList<String> c = new SingletonList<>("different");
        SingletonList<String> empty = new SingletonList<>();

        // Equality
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertFalse(a.equals(c));
        assertFalse(a.equals(empty));
        assertTrue(empty.equals(new SingletonList<>()));

        // hashCode consistency
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a.hashCode(), c.hashCode());
        assertEquals(1, empty.hashCode()); // per implementation
    }

    @Test
    public void testEqualsWithOtherListImplementations() {
        List<String> javaList = Collections.singletonList("same");
        SingletonList<String> singleton = new SingletonList<>("same");
        assertTrue(singleton.equals(javaList));
        assertTrue(javaList.equals(singleton));
    }

    @Test
    public void testEqualsWithNonListObject() {
        assertFalse(new SingletonList<>("x").equals("not a list"));
    }
}
