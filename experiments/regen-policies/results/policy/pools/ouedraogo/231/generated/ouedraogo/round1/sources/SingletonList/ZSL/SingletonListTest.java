package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SingletonListTest {

    /* ---------- Construction & Basic State ---------- */

    @Test
    public void testEmptyConstructorCreatesUninitializedList() {
        SingletonList<String> list = new SingletonList<>();
        assertEquals(0, list.size());
        assertTrue(list.isEmpty());
        assertArrayEquals(new Object[0], list.toArray());
        assertEquals(0, list.toArray(new String[0]).length);
    }

    @Test
    public void testConstructorWithNullCreatesUninitializedList() {
        SingletonList<String> list = new SingletonList<>(null);
        assertEquals(0, list.size());
        assertTrue(list.isEmpty());
    }

    @Test
    public void testConstructorWithElementCreatesInitializedList() {
        SingletonList<String> list = new SingletonList<>("foo");
        assertEquals(1, list.size());
        assertFalse(list.isEmpty());
        assertTrue(list.contains("foo"));
        assertEquals("foo", list.get(0));
    }

    /* ---------- Size, Empty, Contains ---------- */

    @Test
    public void testContainsBehavesCorrectly() {
        SingletonList<Integer> list = new SingletonList<>(42);
        assertTrue(list.contains(42));
        assertFalse(list.contains(99));
        assertFalse(new SingletonList<Integer>().contains(42));
    }

    @Test
    public void testContainsAll() {
        SingletonList<String> list = new SingletonList<>("bar");
        Collection<String> oneMatch = Collections.singletonList("bar");
        Collection<String> oneNoMatch = Collections.singletonList("baz");
        Collection<String> many = Arrays.asList("bar", "baz");

        assertTrue(list.containsAll(oneMatch));
        assertFalse(list.containsAll(oneNoMatch));
        assertFalse(list.containsAll(many));
    }

    /* ---------- toArray ---------- */

    @Test
    public void testToArrayReturnsCorrectElements() {
        SingletonList<String> list = new SingletonList<>("alpha");
        Object[] arr = list.toArray();
        assertArrayEquals(new Object[]{"alpha"}, arr);
    }

    @Test
    public void testToArrayWithSuppliedArrayExactSize() {
        SingletonList<String> list = new SingletonList<>("beta");
        String[] a = new String[1];
        String[] result = list.toArray(a);
        assertSame(a, result);
        assertArrayEquals(new String[]{"beta"}, result);
    }

    @Test
    public void testToArrayWithSuppliedArrayLargerThanNeeded() {
        SingletonList<String> list = new SingletonList<>("gamma");
        String[] a = new String[3];
        String[] result = list.toArray(a);
        assertSame(a, result);
        assertEquals("gamma", result[0]);
        assertNull(result[1]);
        assertEquals(3, result.length);
    }

    @Test
    public void testToArrayWithZeroLengthArrayCreatesNewArray() {
        SingletonList<Integer> list = new SingletonList<>(7);
        Integer[] result = list.toArray(new Integer[0]);
        assertEquals(1, result.length);
        assertEquals(Integer.valueOf(7), result[0]);
    }

    @Test
    public void testToArrayOnEmptyListReturnsEmptyArrayEvenWhenSuppliedArrayIsLarger() {
        SingletonList<String> list = new SingletonList<>();
        String[] a = new String[2];
        String[] result = list.toArray(a);
        assertSame(a, result);
        assertNull(result[0]); // per implementation: a[0] = null when empty and length>0
        assertEquals(2, result.length);
    }

    /* ---------- Add & Set ---------- */

    @Test
    public void testAddToEmptyListSucceeds() {
        SingletonList<String> list = new SingletonList<>();
        assertTrue(list.add("first"));
        assertEquals(1, list.size());
        assertEquals("first", list.get(0));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddToInitializedListThrows() {
        SingletonList<String> list = new SingletonList<>("initial");
        list.add("second");
    }

    @Test
    public void testSetReplacesElement() {
        SingletonList<String> list = new SingletonList<>("old");
        String old = list.set(0, "new");
        assertEquals("old", old);
        assertEquals("new", list.get(0));
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testSetInvalidIndexThrows() {
        new SingletonList<>("x").set(1, "y");
    }

    /* ---------- Get ---------- */

    @Test
    public void testGetValidIndex() {
        SingletonList<String> list = new SingletonList<>("value");
        assertEquals("value", list.get(0));
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testGetInvalidIndexThrows() {
        new SingletonList<>("value").get(1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testGetOnEmptyListThrows() {
        new SingletonList<>().get(0);
    }

    /* ---------- Index Of ---------- */

    @Test
    public void testIndexOf() {
        SingletonList<String> list = new SingletonList<>("needle");
        assertEquals(0, list.indexOf("needle"));
        assertEquals(-1, list.indexOf("haystack"));
        assertEquals(-1, new SingletonList<>().indexOf("anything"));
    }

    @Test
    public void testLastIndexOfSameAsIndexOf() {
        SingletonList<Integer> list = new SingletonList<>(99);
        assertEquals(list.indexOf(99), list.lastIndexOf(99));
        assertEquals(list.indexOf(100), list.lastIndexOf(100));
    }

    /* ---------- Iterator ---------- */

    @Test
    public void testIteratorHasNextAndNext() {
        SingletonList<String> list = new SingletonList<>("single");
        Iterator<String> it = list.iterator();
        assertTrue(it.hasNext());
        assertEquals("single", it.next());
        assertFalse(it.hasNext());
    }

    @Test(expected = NoSuchElementException.class)
    public void testIteratorNextWhenEmptyThrows() {
        new SingletonList<>().iterator().next();
    }

    @Test(expected = NoSuchElementException.class)
    public void testIteratorNextWhenBeyondElementThrows() {
        SingletonList<String> list = new SingletonList<>("only");
        Iterator<String> it = list.iterator();
        it.next(); // consumes element
        it.next(); // should throw
        return;
    }

    /* ---------- ListIterator ---------- */

    @Test
    public void testListIteratorStartAtZero() {
        SingletonList<String> list = new SingletonList<>("z");
        ListIterator<String> li = list.listIterator(0);
        assertTrue(li.hasNext());
        assertFalse(li.hasPrevious());
        assertEquals(0, li.nextIndex());
        assertEquals(-1, li.previousIndex());

        assertEquals("z", li.next());
        assertFalse(li.hasNext());
        assertTrue(li.hasPrevious());
        assertEquals(1, li.nextIndex());
        assertEquals(0, li.previousIndex());

        assertEquals("z", li.previous());
        assertTrue(li.hasNext());
        assertFalse(li.hasPrevious());
    }

    @Test
    public void testListIteratorStartAtOneWhenElementPresent() {
        SingletonList<String> list = new SingletonList<>("end");
        ListIterator<String> li = list.listIterator(1);
        assertFalse(li.hasNext());
        assertTrue(li.hasPrevious());
        assertEquals(1, li.nextIndex());
        assertEquals(0, li.previousIndex());

        assertEquals("end", li.previous());
        assertTrue(li.hasNext());
        assertFalse(li.hasPrevious());
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testListIteratorInvalidStartIndexThrows() {
        new SingletonList<>("x").listIterator(2);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testListIteratorStartAtOneOnEmptyListThrows() {
        new SingletonList<>().listIterator(1);
    }

    @Test
    public void testListIteratorSetUpdatesElement() {
        SingletonList<String> list = new SingletonList<>("old");
        ListIterator<String> li = list.listIterator();
        li.next(); // move cursor to after element
        li.set("new");
        assertEquals("new", list.get(0));
    }

    @Test(expected = IllegalStateException.class)
    public void testListIteratorSetWithoutCallingNextThrows() {
        SingletonList<String> list = new SingletonList<>("a");
        ListIterator<String> li = list.listIterator();
        li.set("b"); // illegal state because cursor not after next()
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testListIteratorRemoveUnsupported() {
        SingletonList<String> list = new SingletonList<>("x");
        ListIterator<String> li = list.listIterator();
        li.remove();
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testListIteratorAddUnsupported() {
        new SingletonList<>("y").listIterator().add("z");
    }

    /* ---------- SubList ---------- */

    @Test
    public void testSubListEmptyWhenListIsEmpty() {
        List<String> sub = new SingletonList<>().subList(0, 0);
        assertTrue(sub.isEmpty());
        assertTrue(sub instanceof ArrayList);
    }

    @Test
    public void testSubListEmptyWhenRequestedRangeIsZeroLength() {
        SingletonList<String> list = new SingletonList<>("elem");
        List<String> sub = list.subList(0, 0);
        assertTrue(sub.isEmpty());
        assertTrue(sub instanceof ArrayList);
    }

    @Test
    public void testSubListFullRangeReturnsSingleton() {
        SingletonList<String> list = new SingletonList<>("only");
        List<String> sub = list.subList(0, 1);
        assertEquals(1, sub.size());
        assertEquals("only", sub.get(0));
        assertTrue(sub instanceof java.util.Collections.SingletonList);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testSubListInvalidRangeThrows() {
        new SingletonList<>("x").subList(1, 2);
    }

    /* ---------- Equality & HashCode ---------- */

    @Test
    public void testEqualsSameInstance() {
        SingletonList<Integer> list = new SingletonList<>(5);
        assertTrue(list.equals(list));
    }

    @Test
    public void testEqualsWithAnotherSingletonList() {
        SingletonList<Integer> a = new SingletonList<>(10);
        SingletonList<Integer> b = new SingletonList<>(10);
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void testEqualsWithDifferentElement() {
        SingletonList<Integer> a = new SingletonList<>(1);
        SingletonList<Integer> b = new SingletonList<>(2);
        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsWithEmptyListAndEmptyArrayList() {
        SingletonList<String> emptySingleton = new SingletonList<>();
        List<String> emptyArrayList = new ArrayList<>();
        assertTrue(emptySingleton.equals(emptyArrayList));
        assertTrue(emptyArrayList.equals(emptySingleton));
    }

    @Test
    public void testEqualsWithNonListObjectReturnsFalse() {
        assertFalse(new SingletonList<>("x").equals("not a list"));
    }

    @Test
    public void testHashCodeMatchesContract() {
        SingletonList<String> list = new SingletonList<>("hash");
        int expected = Arrays.hashCode(new Object[]{"hash"});
        assertEquals(expected, list.hashCode());

        SingletonList<String> empty = new SingletonList<>();
        assertEquals(1, empty.hashCode());
    }

    /* ---------- Unsupported Operations ---------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveUnsupported() {
        new SingletonList<>("z").remove("z");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAllUnsupported() {
        new SingletonList<>("z").addAll(Collections.singleton("a"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAllAtIndexUnsupported() {
        new SingletonList<>("z").addAll(0, Collections.singleton("a"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAllUnsupported() {
        new SingletonList<>("z").removeAll(Collections.singleton("z"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRetainAllUnsupported() {
        new SingletonList<>("z").retainAll(Collections.singleton("z"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testClearUnsupported() {
        new SingletonList<>("z").clear();
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAtIndexUnsupported() {
        new SingletonList<>("z").add(0, "x");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAtIndexUnsupported() {
        new SingletonList<>("z").remove(0);
    }
}
