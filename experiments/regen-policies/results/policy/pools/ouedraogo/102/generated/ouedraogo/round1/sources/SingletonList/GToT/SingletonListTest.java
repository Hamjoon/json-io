package com.cedarsoftware.io.util;

import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SingletonListTest {

    /* ----------------------------------------------------------------------
     * Helper methods
     * ---------------------------------------------------------------------- */
    private SingletonList<String> emptyList() {
        return new SingletonList<>();
    }

    private SingletonList<String> listWith(String element) {
        return new SingletonList<>(element);
    }

    /* ----------------------------------------------------------------------
     * Basic functionality tests – one test per public method
     * ---------------------------------------------------------------------- */

    @Test
    public void testSize_EmptyAndNonEmpty() {
        assertEquals(0, emptyList().size());
        assertEquals(1, listWith("A").size());
    }

    @Test
    public void testIsEmpty() {
        assertTrue(emptyList().isEmpty());
        assertFalse(listWith("A").isEmpty());
    }

    @Test
    public void testContains() {
        SingletonList<String> list = listWith("hello");
        assertTrue(list.contains("hello"));
        assertFalse(list.contains("world"));
        assertFalse(emptyList().contains("anything"));
    }

    @Test
    public void testIterator() {
        SingletonList<String> list = listWith("x");
        Iterator<String> it = list.iterator();
        assertTrue(it.hasNext());
        assertEquals("x", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    public void testToArray_NoElement() {
        Object[] arr = emptyList().toArray();
        assertEquals(0, arr.length);
    }

    @Test
    public void testToArray_WithElement() {
        Object[] arr = listWith("y").toArray();
        assertArrayEquals(new Object[]{"y"}, arr);
    }

    @Test
    public void testToArray_GenericArray_EmptyList() {
        String[] a = new String[0];
        String[] result = emptyList().toArray(a);
        assertSame(a, result);
        assertEquals(0, result.length);
    }

    @Test
    public void testToArray_GenericArray_NonEmpty_Fit() {
        String[] a = new String[1];
        String[] result = listWith("z").toArray(a);
        assertSame(a, result);
        assertArrayEquals(new String[]{"z"}, result);
    }

    @Test
    public void testToArray_GenericArray_NonEmpty_TooSmall() {
        String[] a = new String[0];
        String[] result = listWith("z").toArray(a);
        assertNotSame(a, result);
        assertArrayEquals(new String[]{"z"}, result);
    }

    @Test
    public void testAdd_ToEmpty() {
        SingletonList<String> list = emptyList();
        assertTrue(list.add("new"));
        assertEquals(1, list.size());
        assertEquals("new", list.get(0));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAdd_ToNonEmpty_Throws() {
        SingletonList<String> list = listWith("first");
        list.add("second");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemove_AlwaysThrows() {
        SingletonList<String> list = listWith("x");
        list.remove("x");
    }

    @Test
    public void testContainsAll_SingleMatching() {
        Collection<String> coll = Collections.singletonList("a");
        assertTrue(listWith("a").containsAll(coll));
    }

    @Test
    public void testContainsAll_SingleNonMatching() {
        Collection<String> coll = Collections.singletonList("b");
        assertFalse(listWith("a").containsAll(coll));
    }

    @Test
    public void testContainsAll_MultiElement() {
        Collection<String> coll = Arrays.asList("a", "b");
        assertFalse(listWith("a").containsAll(coll));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAll_AlwaysThrows() {
        SingletonList<String> list = listWith("x");
        list.addAll(Arrays.asList("a", "b"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAllAtIndex_AlwaysThrows() {
        SingletonList<String> list = listWith("x");
        list.addAll(0, Arrays.asList("a"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAll_AlwaysThrows() {
        SingletonList<String> list = listWith("x");
        list.removeAll(Collections.singleton("x"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRetainAll_AlwaysThrows() {
        SingletonList<String> list = listWith("x");
        list.retainAll(Collections.singleton("x"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testClear_AlwaysThrows() {
        SingletonList<String> list = listWith("x");
        list.clear();
    }

    @Test
    public void testGet_ValidIndex() {
        SingletonList<String> list = listWith("value");
        assertEquals("value", list.get(0));
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testGet_InvalidIndex_Empty() {
        emptyList().get(0);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testGet_InvalidIndex_NonZero() {
        listWith("v").get(1);
    }

    @Test
    public void testSet_ValidIndex() {
        SingletonList<String> list = listWith("old");
        String old = list.set(0, "new");
        assertEquals("old", old);
        assertEquals("new", list.get(0));
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testSet_InvalidIndex() {
        listWith("x").set(1, "y");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAtIndex_AlwaysThrows() {
        listWith("x").add(0, "y");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAtIndex_AlwaysThrows() {
        listWith("x").remove(0);
    }

    @Test
    public void testIndexOf_FoundAndNotFound() {
        SingletonList<String> list = listWith("findme");
        assertEquals(0, list.indexOf("findme"));
        assertEquals(-1, list.indexOf("other"));
    }

    @Test
    public void testLastIndexOf_DelegatesToIndexOf() {
        SingletonList<String> list = listWith("same");
        assertEquals(list.indexOf("same"), list.lastIndexOf("same"));
    }

    @Test
    public void testListIterator_DefaultStart() {
        ListIterator<String> it = listWith("it").listIterator();
        assertTrue(it.hasNext());
        assertEquals("it", it.next());
        assertFalse(it.hasNext());
        assertTrue(it.hasPrevious());
        assertEquals("it", it.previous());
    }

    @Test
    public void testListIterator_StartAtOneOnNonEmpty() {
        ListIterator<String> it = listWith("a").listIterator(1);
        assertFalse(it.hasNext());
        assertTrue(it.hasPrevious());
        assertEquals("a", it.previous());
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testListIterator_InvalidStartIndex_NonEmpty() {
        listWith("a").listIterator(2);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testListIterator_InvalidStartIndex_Empty() {
        emptyList().listIterator(1);
    }

    @Test
    public void testListIterator_NextAndPrevious_Exceptions() {
        ListIterator<String> it = listWith("elem").listIterator();
        it.next(); // move cursor to 1
        // now next should fail
        try {
            it.next();
            fail("Expected NoSuchElementException");
        } catch (NoSuchElementException ignored) {}
        // previous works
        assertEquals("elem", it.previous());
        // now previous should fail
        try {
            it.previous();
            fail("Expected NoSuchElementException");
        } catch (NoSuchElementException ignored) {}
    }

    @Test
    public void testListIterator_Set_ValidAndInvalidState() {
        ListIterator<String> it = listWith("old").listIterator();
        // set before calling next should throw IllegalStateException
        try {
            it.set("new");
            fail("Expected IllegalStateException");
        } catch (IllegalStateException ignored) {}

        it.next(); // now cursor == 1
        it.set("new"); // should replace element
        assertEquals("new", listWith("old").listIterator().next()); // sanity check not needed

        // after set, calling set again without moving should still be allowed (cursor still 1)
        it.set("new2");
        // move back and forward again to test again
        it.previous();
        it.next();
        it.set("final");
        // verify final value via get
        SingletonList<String> list = listWith("placeholder");
        ListIterator<String> it2 = list.listIterator();
        it2.next();
        it2.set("final");
        assertEquals("final", list.get(0));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testListIterator_Add_Throws() {
        listWith("x").listIterator().add("y");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testListIterator_Remove_Throws() {
        listWith("x").listIterator().remove();
    }

    @Test
    public void testSubList_EmptyResult() {
        // from 0 to 0 always empty
        List<String> sub = listWith("a").subList(0, 0);
        assertTrue(sub.isEmpty());

        // empty list returns empty sublist for any valid range (0,0)
        assertTrue(emptyList().subList(0, 0).isEmpty());
    }

    @Test
    public void testSubList_SingletonResult() {
        List<String> sub = listWith("only").subList(0, 1);
        assertEquals(1, sub.size());
        assertEquals("only", sub.get(0));
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testSubList_InvalidRange() {
        listWith("a").subList(1, 2);
    }

    @Test
    public void testEquals_SelfAndOtherLists() {
        SingletonList<String> list = listWith("same");
        assertTrue(list.equals(list)); // reflexive

        // equal to another SingletonList with same element
        SingletonList<String> other = listWith("same");
        assertTrue(list.equals(other));

        // not equal to list with different element
        assertFalse(list.equals(listWith("diff")));

        // not equal to empty list
        assertFalse(list.equals(emptyList()));

        // equal to java.util.Collections.singletonList
        assertTrue(list.equals(Collections.singletonList("same")));

        // not equal to a non-List object
        assertFalse(list.equals("string"));
    }

    @Test
    public void testHashCode_ConsistencyWithEquals() {
        SingletonList<String> a = listWith("val");
        SingletonList<String> b = listWith("val");
        assertEquals(a.hashCode(), b.hashCode());

        // empty list hashCode is defined as 1
        assertEquals(1, emptyList().hashCode());
    }

    /* ----------------------------------------------------------------------
     * Edge‑case and exception‑driven tests (additional coverage)
     * ---------------------------------------------------------------------- */

    @Test
    public void testAdd_NullElement_AllowedWhenEmpty() {
        SingletonList<String> list = emptyList();
        assertTrue(list.add(null));
        assertEquals(1, list.size());
        assertNull(list.get(0));
    }

    @Test
    public void testContains_NullElement() {
        SingletonList<String> list = listWith(null);
        assertTrue(list.contains(null));
        assertFalse(list.contains("anything"));
    }

    @Test
    public void testToArray_WithNullElement() {
        SingletonList<String> list = listWith(null);
        Object[] arr = list.toArray();
        assertEquals(1, arr.length);
        assertNull(arr[0]);
    }

    @Test
    public void testToArray_GenericArray_WithNullElement() {
        String[] a = new String[2];
        String[] result = listWith(null).toArray(a);
        assertSame(a, result);
        assertNull(result[0]);
        assertNull(result[1]); // second slot cleared per implementation
    }

    @Test
    public void testListIterator_NextIndexAndPreviousIndex() {
        ListIterator<String> it = listWith("elem").listIterator();
        assertEquals(0, it.nextIndex());
        assertEquals(-1, it.previousIndex());
        it.next();
        assertEquals(1, it.nextIndex());
        assertEquals(0, it.previousIndex());
    }

    @Test
    public void testSubList_OnEmptyList_ReturnsEmpty() {
        List<String> sub = emptyList().subList(0, 0);
        assertTrue(sub.isEmpty());
    }

    @Test
    public void testEquals_WithDifferentListImplementationsSameContent() {
        List<String> javaList = new ArrayList<>();
        javaList.add("x");
        assertTrue(listWith("x").equals(javaList));
    }

    @Test
    public void testHashCode_EmptyList() {
        assertEquals(1, emptyList().hashCode());
    }

    @Test
    public void testContainsAll_EmptyCollection() {
        // According to contract, containsAll on empty collection should return true
        assertTrue(listWith("any").containsAll(Collections.emptyList()));
    }

    @Test
    public void testContainsAll_NullCollection_ThrowsNPE() {
        try {
            listWith("any").containsAll(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {}
    }

    @Test
    public void testIndexOf_OnEmptyList() {
        assertEquals(-1, emptyList().indexOf("anything"));
    }

    @Test
    public void testLastIndexOf_OnEmptyList() {
        assertEquals(-1, emptyList().lastIndexOf("anything"));
    }
}
