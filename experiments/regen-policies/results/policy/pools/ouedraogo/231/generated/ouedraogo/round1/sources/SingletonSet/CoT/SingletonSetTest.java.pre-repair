package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class SingletonSetTest {

    // -----------------------------------------------------------------
    // 1. List of public methods (including constructors) with signatures
    // -----------------------------------------------------------------
    // public SingletonSet(T element)
    // public SingletonSet()
    // public int size()
    // public boolean isEmpty()
    // public boolean contains(Object o)
    // public Iterator<T> iterator()
    // public Object[] toArray()
    // public <T1> T1[] toArray(T1[] a)
    // public boolean add(T t)
    // public boolean remove(Object o)
    // public boolean containsAll(Collection<?> c)
    // public boolean addAll(Collection<? extends T> c)
    // public boolean retainAll(Collection<?> c)
    // public boolean removeAll(Collection<?> c)
    // public void clear()

    // -----------------------------------------------------------------
    // 2. Basic functionality tests for each public method
    // -----------------------------------------------------------------

    @Test
    public void testConstructorWithNonNullElement() {
        SingletonSet<String> set = new SingletonSet<>("hello");
        assertEquals(1, set.size());
        assertFalse(set.isEmpty());
        assertTrue(set.contains("hello"));
    }

    @Test
    public void testNoArgConstructorCreatesEmptySet() {
        SingletonSet<String> set = new SingletonSet<>();
        assertEquals(0, set.size());
        assertTrue(set.isEmpty());
    }

    @Test
    public void testSizeAndIsEmpty() {
        SingletonSet<Integer> empty = new SingletonSet<>();
        assertEquals(0, empty.size());
        assertTrue(empty.isEmpty());

        SingletonSet<Integer> single = new SingletonSet<>(42);
        assertEquals(1, single.size());
        assertFalse(single.isEmpty());
    }

    @Test
    public void testContains() {
        SingletonSet<String> set = new SingletonSet<>("test");
        assertTrue(set.contains("test"));
        assertFalse(set.contains("other"));
        assertFalse(set.contains(null));
    }

    @Test
    public void testIteratorWhenNonEmpty() {
        SingletonSet<String> set = new SingletonSet<>("elem");
        Iterator<String> it = set.iterator();
        assertTrue(it.hasNext());
        assertEquals("elem", it.next());
        assertFalse(it.hasNext());
    }

    @Test(expected = NoSuchElementException.class)
    public void testIteratorNextThrowsWhenEmpty() {
        SingletonSet<String> set = new SingletonSet<>();
        Iterator<String> it = set.iterator();
        assertFalse(it.hasNext());
        it.next(); // should throw
    }

    @Test
    public void testToArrayWithoutArgument() {
        SingletonSet<Integer> empty = new SingletonSet<>();
        assertArrayEquals(new Object[0], empty.toArray());

        SingletonSet<Integer> single = new SingletonSet<>(99);
        assertArrayEquals(new Object[]{99}, single.toArray());
    }

    @Test
    public void testToArrayWithSuppliedArray_LargerThanNeeded() {
        SingletonSet<String> set = new SingletonSet<>("abc");
        String[] supplied = new String[3];
        String[] result = set.toArray(supplied);
        assertSame(supplied, result);
        assertEquals("abc", result[0]);
        assertNull(result[1]); // spec: null after element if array larger
        assertNull(result[2]); // untouched but still null
    }

    @Test
    public void testToArrayWithSuppliedArray_ExactSize() {
        SingletonSet<Integer> set = new SingletonSet<>(7);
        Integer[] supplied = new Integer[1];
        Integer[] result = set.toArray(supplied);
        assertSame(supplied, result);
        assertEquals(Integer.valueOf(7), result[0]);
    }

    @Test
    public void testToArrayWithSuppliedArray_ZeroLength() {
        SingletonSet<String> set = new SingletonSet<>("x");
        String[] supplied = new String[0];
        String[] result = set.toArray(supplied);
        assertNotSame(supplied, result); // a new array must be created
        assertEquals(1, result.length);
        assertEquals("x", result[0]);
    }

    @Test
    public void testAddWhenEmpty() {
        SingletonSet<String> set = new SingletonSet<>();
        assertTrue(set.add("first"));
        assertEquals(1, set.size());
        assertTrue(set.contains("first"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddWhenAlreadyHasElement() {
        SingletonSet<String> set = new SingletonSet<>("one");
        set.add("two"); // should throw
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAlwaysThrows() {
        SingletonSet<String> set = new SingletonSet<>("value");
        set.remove("value");
    }

    @Test
    public void testContainsAll() {
        SingletonSet<Integer> set = new SingletonSet<>(10);
        Collection<Integer> matching = Collections.singletonList(10);
        Collection<Integer> nonMatching = Arrays.asList(10, 20);
        Collection<Integer> empty = Collections.emptyList();

        assertTrue(set.containsAll(matching));
        assertFalse(set.containsAll(nonMatching));
        assertFalse(set.containsAll(empty));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAllThrows() {
        SingletonSet<String> set = new SingletonSet<>("a");
        set.addAll(Arrays.asList("b", "c"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRetainAllThrows() {
        SingletonSet<String> set = new SingletonSet<>("a");
        set.retainAll(Collections.singleton("a"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAllThrows() {
        SingletonSet<String> set = new SingletonSet<>("a");
        set.removeAll(Collections.singleton("a"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testClearThrows() {
        SingletonSet<String> set = new SingletonSet<>("a");
        set.clear();
    }

    // -----------------------------------------------------------------
    // 3. Edge‑case and exception handling tests
    // -----------------------------------------------------------------

    @Test
    public void testConstructorWithNullTreatsAsUninitialized() {
        SingletonSet<String> set = new SingletonSet<>(null);
        // Null is stored as UNINITIALIZED, so set behaves as empty
        assertEquals(0, set.size());
        assertTrue(set.isEmpty());
        assertFalse(set.contains(null));
    }

    @Test
    public void testAddNullWhenEmpty() {
        SingletonSet<String> set = new SingletonSet<>();
        assertTrue(set.add(null)); // allowed, element becomes null
        assertEquals(1, set.size());
        // contains(null) would throw NPE, so we test via iterator and toArray instead
        Iterator<String> it = set.iterator();
        assertTrue(it.hasNext());
        assertNull(it.next());
        assertArrayEquals(new Object[]{null}, set.toArray());
    }

    @Test(expected = NullPointerException.class)
    public void testContainsThrowsWhenElementIsNull() {
        SingletonSet<String> set = new SingletonSet<>();
        set.add(null); // now element == null
        set.contains("anything"); // element.equals(o) => NPE
    }

    @Test(expected = NullPointerException.class)
    public void testToArrayWithNullArgumentThrowsNPE() {
        SingletonSet<String> set = new SingletonSet<>("x");
        set.toArray((String[]) null);
    }

    @Test
    public void testIteratorHasNextAfterCreationWhenEmpty() {
        SingletonSet<Integer> empty = new SingletonSet<>();
        Iterator<Integer> it = empty.iterator();
        assertFalse(it.hasNext());
    }

    @Test
    public void testIteratorHasNextAfterCreationWhenNonEmpty() {
        SingletonSet<Integer> single = new SingletonSet<>(5);
        Iterator<Integer> it = single.iterator();
        assertTrue(it.hasNext());
        // second call to hasNext should still be true before next()
        assertTrue(it.hasNext());
    }

    @Test(expected = NoSuchElementException.class)
    public void testIteratorNextThrowsAfterElementConsumed() {
        SingletonSet<String> set = new SingletonSet<>("once");
        Iterator<String> it = set.iterator();
        assertEquals("once", it.next());
        // second call should throw
        it.next();
    }

    @Test
    public void testToArrayOnEmptySetReturnsEmptyArray() {
        SingletonSet<Object> empty = new SingletonSet<>();
        assertEquals(0, empty.toArray().length);
    }

    @Test
    public void testToArrayGenericsPreserveComponentType() {
        SingletonSet<String> set = new SingletonSet<>("gen");
        String[] arr = set.toArray(new String[0]);
        assertEquals(String.class, arr.getClass().getComponentType());
        assertEquals("gen", arr[0]);
    }

    @Test
    public void testContainsAllWithCollectionHavingNullElement() {
        SingletonSet<String> set = new SingletonSet<>();
        // Empty set (UNINITIALIZED) should not match a collection containing null
        Collection<String> coll = Collections.singletonList(null);
        assertFalse(set.containsAll(coll));
    }

    // -----------------------------------------------------------------
    // 4. Consolidated test file – all tests above are part of this file
    // -----------------------------------------------------------------
}
