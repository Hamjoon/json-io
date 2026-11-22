package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class SingletonSetTest {

    /* -------------------- size() & isEmpty() -------------------- */

    @Test
    public void testSizeAndIsEmpty_Uninitialized() {
        SingletonSet<String> set = new SingletonSet<>();
        assertEquals("Size should be 0 when uninitialized", 0, set.size());
        assertTrue("Set should be empty when uninitialized", set.isEmpty());
    }

    @Test
    public void testSizeAndIsEmpty_Initialized() {
        SingletonSet<Integer> set = new SingletonSet<>(42);
        assertEquals("Size should be 1 when element is present", 1, set.size());
        assertFalse("Set should not be empty when element is present", set.isEmpty());
    }

    /* -------------------- contains(Object) -------------------- */

    @Test
    public void testContains_Uninitialized() {
        SingletonSet<String> set = new SingletonSet<>();
        assertFalse("Uninitialized set must not contain anything", set.contains("anything"));
    }

    @Test
    public void testContains_MatchingElement() {
        SingletonSet<String> set = new SingletonSet<>("hello");
        assertTrue("Set should contain its element", set.contains("hello"));
    }

    @Test
    public void testContains_NonMatchingElement() {
        SingletonSet<String> set = new SingletonSet<>("hello");
        assertFalse("Set should not contain a different element", set.contains("world"));
    }

    @Test
    public void testContains_NullElement() {
        // The constructor treats null as “uninitialized”, so contains(null) must be false
        SingletonSet<String> set = new SingletonSet<>(null);
        assertFalse("Null should be treated as uninitialized, thus not contained", set.contains(null));
    }

    /* -------------------- iterator() -------------------- */

    @Test
    public void testIterator_Uninitialized() {
        SingletonSet<String> set = new SingletonSet<>();
        Iterator<String> it = set.iterator();
        assertFalse("Iterator of empty set must report no next element", it.hasNext());
        try {
            it.next();
            fail("Calling next() on empty iterator should throw NoSuchElementException");
        } catch (NoSuchElementException e) {
            // expected
        }
    }

    @Test
    public void testIterator_Initialized() {
        SingletonSet<Integer> set = new SingletonSet<>(99);
        Iterator<Integer> it = set.iterator();
        assertTrue("Iterator should have next before consumption", it.hasNext());
        assertEquals(Integer.valueOf(99), it.next());
        assertFalse("Iterator should have no next after one element is consumed", it.hasNext());
        try {
            it.next();
            fail("Calling next() after element is exhausted should throw NoSuchElementException");
        } catch (NoSuchElementException e) {
            // expected
        }
    }

    /* -------------------- toArray() -------------------- */

    @Test
    public void testToArray_Uninitialized() {
        SingletonSet<String> set = new SingletonSet<>();
        Object[] arr = set.toArray();
        assertNotNull("Resulting array must not be null", arr);
        assertEquals("Array length should be 0 for empty set", 0, arr.length);
    }

    @Test
    public void testToArray_Initialized() {
        SingletonSet<String> set = new SingletonSet<>("foo");
        Object[] arr = set.toArray();
        assertArrayEquals(new Object[] {"foo"}, arr);
    }

    /* -------------------- toArray(T1[]) -------------------- */

    @Test
    public void testToArray_TypedArray_ExactSize() {
        SingletonSet<String> set = new SingletonSet<>("bar");
        String[] supplied = new String[1];
        String[] result = set.toArray(supplied);
        assertSame("When supplied array is big enough, the same instance should be returned", supplied, result);
        assertEquals("First element must be the set element", "bar", result[0]);
    }

    @Test
    public void testToArray_TypedArray_LargerThanNeeded() {
        SingletonSet<Integer> set = new SingletonSet<>(7);
        Integer[] supplied = new Integer[3];
        Integer[] result = set.toArray(supplied);
        assertSame("Same array should be returned when length > 0", supplied, result);
        assertEquals(Integer.valueOf(7), result[0]);
        assertNull("Second slot must be set to null as per contract", result[1]);
        assertEquals("Third slot remains untouched (null)", null, result[2]);
    }

    @Test
    public void testToArray_TypedArray_ZeroLength() {
        SingletonSet<String> set = new SingletonSet<>("zoo");
        String[] supplied = new String[0];
        String[] result = set.toArray(supplied);
        assertNotSame("A new array must be created when supplied length is 0", supplied, result);
        assertEquals(1, result.length);
        assertEquals("zoo", result[0]);
    }

    @Test
    public void testToArray_TypedArray_Uninitialized() {
        SingletonSet<String> set = new SingletonSet<>();
        String[] supplied = new String[2];
        String[] result = set.toArray(supplied);
        assertSame("When set is empty, the supplied array should be returned unchanged", supplied, result);
        assertNull("First element must stay null", result[0]);
        assertNull("Second element must stay null", result[1]);
    }

    /* -------------------- add(T) -------------------- */

    @Test
    public void testAdd_ToUninitializedSet() {
        SingletonSet<String> set = new SingletonSet<>();
        assertTrue("Adding to an empty SingletonSet must return true", set.add("new"));
        assertEquals(1, set.size());
        assertTrue(set.contains("new"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAdd_ToInitializedSet_Throws() {
        SingletonSet<String> set = new SingletonSet<>("first");
        set.add("second"); // should throw
    }

    /* -------------------- remove(Object) -------------------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testRemove_AlwaysThrows() {
        SingletonSet<Integer> set = new SingletonSet<>(1);
        set.remove(1);
    }

    /* -------------------- containsAll(Collection<?>) -------------------- */

    @Test
    public void testContainsAll_SingleMatchingElement() {
        SingletonSet<String> set = new SingletonSet<>("alpha");
        Collection<String> coll = Collections.singleton("alpha");
        assertTrue(set.containsAll(coll));
    }

    @Test
    public void testContainsAll_SingleNonMatchingElement() {
        SingletonSet<String> set = new SingletonSet<>("alpha");
        Collection<String> coll = Collections.singleton("beta");
        assertFalse(set.containsAll(coll));
    }

    @Test
    public void testContainsAll_MultipleElements() {
        SingletonSet<String> set = new SingletonSet<>("alpha");
        Collection<String> coll = Arrays.asList("alpha", "beta");
        assertFalse("containsAll must be false when collection size != 1", set.containsAll(coll));
    }

    @Test
    public void testContainsAll_EmptyCollection() {
        SingletonSet<String> set = new SingletonSet<>("anything");
        Collection<String> coll = Collections.emptyList();
        assertFalse("containsAll must be false when collection size != 1 (even if empty)", set.containsAll(coll));
    }

    /* -------------------- addAll(Collection<? extends T>) -------------------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAll_AlwaysThrows() {
        SingletonSet<String> set = new SingletonSet<>("x");
        set.addAll(Arrays.asList("a", "b"));
    }

    /* -------------------- retainAll(Collection<?>) -------------------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testRetainAll_AlwaysThrows() {
        SingletonSet<String> set = new SingletonSet<>("keep");
        set.retainAll(Collections.singleton("keep"));
    }

    /* -------------------- removeAll(Collection<?>) -------------------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAll_AlwaysThrows() {
        SingletonSet<String> set = new SingletonSet<>("removeMe");
        set.removeAll(Collections.singleton("removeMe"));
    }

    /* -------------------- clear() -------------------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testClear_AlwaysThrows() {
        SingletonSet<String> set = new SingletonSet<>("cannotClear");
        set.clear();
    }

    /* -------------------- Additional Edge Cases -------------------- */

    @Test
    public void testNullElementIsTreatedAsUninitialized() {
        // The constructor maps null -> UNINITIALIZED, so size should be 0
        SingletonSet<String> set = new SingletonSet<>(null);
        assertEquals(0, set.size());
        assertTrue(set.isEmpty());

        // Adding a real null after construction should be allowed (null is a valid element)
        SingletonSet<String> mutable = new SingletonSet<>();
        mutable.add(null);
        assertEquals(1, mutable.size());
        assertTrue(mutable.contains(null));
    }

    @Test
    public void testIteratorDoesNotExposeInternalStateAfterModificationAttempt() {
        SingletonSet<String> set = new SingletonSet<>("immutable");
        Iterator<String> it = set.iterator();
        assertTrue(it.hasNext());
        assertEquals("immutable", it.next());

        // Attempt to add another element should fail, but iterator must stay consistent
        try {
            set.add("another");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }

        // Iterator should still report no more elements
        assertFalse(it.hasNext());
    }
}
