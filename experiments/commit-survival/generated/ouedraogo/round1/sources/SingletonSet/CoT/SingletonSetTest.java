package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.util.*;

public class SingletonSetTest {

    /* --------------------  Constructors -------------------- */

    @Test
    public void testConstructorWithNonNullElement() {
        SingletonSet<String> set = new SingletonSet<>("hello");
        assertEquals(1, set.size());
        assertFalse(set.isEmpty());
        assertTrue(set.contains("hello"));
    }

    @Test
    public void testConstructorWithNullElementCreatesEmptySet() {
        SingletonSet<String> set = new SingletonSet<>(null);
        assertEquals(0, set.size());
        assertTrue(set.isEmpty());
        assertFalse(set.contains(null));
    }

    @Test
    public void testNoArgConstructorCreatesEmptySet() {
        SingletonSet<Integer> set = new SingletonSet<>();
        assertEquals(0, set.size());
        assertTrue(set.isEmpty());
    }

    /* --------------------  size() & isEmpty() -------------------- */

    @Test
    public void testSizeAndIsEmptyAfterAdd() {
        SingletonSet<Integer> set = new SingletonSet<>();
        assertEquals(0, set.size());
        assertTrue(set.isEmpty());

        set.add(42);
        assertEquals(1, set.size());
        assertFalse(set.isEmpty());
    }

    /* --------------------  contains(Object) -------------------- */

    @Test
    public void testContainsPresentAndAbsent() {
        SingletonSet<String> set = new SingletonSet<>("test");
        assertTrue(set.contains("test"));
        assertFalse(set.contains("other"));
        assertFalse(set.contains(null));
    }

    @Test
    public void testContainsOnEmptySet() {
        SingletonSet<String> set = new SingletonSet<>();
        assertFalse(set.contains("anything"));
    }

    /* --------------------  iterator() -------------------- */

    @Test
    public void testIteratorOnNonEmptySet() {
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

    @Test(expected = NoSuchElementException.class)
    public void testIteratorNextThrowsWhenExhausted() {
        SingletonSet<Integer> set = new SingletonSet<>(7);
        Iterator<Integer> it = set.iterator();
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(7), it.next());
        assertFalse(it.hasNext());
        it.next(); // second call -> exception
    }

    /* --------------------  toArray() -------------------- */

    @Test
    public void testToArrayOnEmptySet() {
        SingletonSet<String> set = new SingletonSet<>();
        Object[] arr = set.toArray();
        assertNotNull(arr);
        assertEquals(0, arr.length);
    }

    @Test
    public void testToArrayOnNonEmptySet() {
        SingletonSet<String> set = new SingletonSet<>("value");
        Object[] arr = set.toArray();
        assertArrayEquals(new Object[]{"value"}, arr);
    }

    /* --------------------  toArray(T1[]) -------------------- */

    @Test
    public void testToArrayWithSuppliedArrayLargerThanZeroWhenEmpty() {
        SingletonSet<String> set = new SingletonSet<>();
        String[] supplied = new String[2];
        supplied[0] = "preserve";
        String[] result = set.toArray(supplied);
        // should return the same array unchanged
        assertSame(supplied, result);
        assertEquals("preserve", result[0]);
    }

    @Test
    public void testToArrayWithSuppliedArrayLargerThanZeroWhenNonEmpty() {
        SingletonSet<String> set = new SingletonSet<>("x");
        String[] supplied = new String[3];
        supplied[0] = "old0";
        supplied[1] = "old1";
        supplied[2] = "old2";

        String[] result = set.toArray(supplied);

        assertSame(supplied, result);
        assertEquals("x", result[0]);
        assertNull(result[1]); // per implementation, second slot set to null
        assertEquals("old2", result[2]); // untouched because length>1 only first two are touched
    }

    @Test
    public void testToArrayWithZeroLengthArrayWhenNonEmpty() {
        SingletonSet<Integer> set = new SingletonSet<>(99);
        Integer[] zeroLen = new Integer[0];
        Integer[] result = set.toArray(zeroLen);
        assertNotSame(zeroLen, result);
        assertEquals(1, result.length);
        assertEquals(Integer.valueOf(99), result[0]);
    }

    @Test
    public void testToArrayWithZeroLengthArrayWhenEmpty() {
        SingletonSet<Integer> set = new SingletonSet<>();
        Integer[] zeroLen = new Integer[0];
        Integer[] result = set.toArray(zeroLen);
        // contract: returns the supplied array unchanged because set is empty
        assertSame(zeroLen, result);
    }

    /* --------------------  add(T) -------------------- */

    @Test
    public void testAddToEmptySetSucceeds() {
        SingletonSet<String> set = new SingletonSet<>();
        assertTrue(set.add("new"));
        assertEquals(1, set.size());
        assertTrue(set.contains("new"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddToNonEmptySetThrows() {
        SingletonSet<String> set = new SingletonSet<>("first");
        set.add("second"); // should throw
    }

    @Test
    public void testAddNullElementAndSubsequentContainsThrowsNPE() {
        SingletonSet<String> set = new SingletonSet<>();
        assertTrue(set.add(null)); // allowed

        // size and isEmpty should reflect a non‑empty set
        assertEquals(1, set.size());
        assertFalse(set.isEmpty());

        // contains(null) will try to call element.equals(null) and therefore NPE
        try {
            set.contains(null);
            fail("Expected NullPointerException when calling contains(null) after adding null");
        } catch (NullPointerException expected) {
            // expected behaviour
        }
    }

    /* --------------------  remove(Object) -------------------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAlwaysThrows() {
        SingletonSet<String> set = new SingletonSet<>("x");
        set.remove("x");
    }

    /* --------------------  containsAll(Collection) -------------------- */

    @Test
    public void testContainsAllTrueWhenExactlyMatchingSingleton() {
        SingletonSet<Integer> set = new SingletonSet<>(5);
        Collection<Integer> col = Collections.singletonList(5);
        assertTrue(set.containsAll(col));
    }

    @Test
    public void testContainsAllFalseWhenSizeMismatch() {
        SingletonSet<Integer> set = new SingletonSet<>(5);
        Collection<Integer> col = Arrays.asList(5, 6);
        assertFalse(set.containsAll(col));
    }

    @Test
    public void testContainsAllFalseWhenElementDiffers() {
        SingletonSet<String> set = new SingletonSet<>("a");
        Collection<String> col = Collections.singletonList("b");
        assertFalse(set.containsAll(col));
    }

    @Test
    public void testContainsAllFalseOnEmptySet() {
        SingletonSet<String> set = new SingletonSet<>();
        Collection<String> col = Collections.singletonList("anything");
        assertFalse(set.containsAll(col));
    }

    /* --------------------  addAll, retainAll, removeAll, clear -------------------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAllThrows() {
        SingletonSet<String> set = new SingletonSet<>("x");
        set.addAll(Arrays.asList("a", "b"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRetainAllThrows() {
        SingletonSet<String> set = new SingletonSet<>("x");
        set.retainAll(Collections.singleton("x"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAllThrows() {
        SingletonSet<String> set = new SingletonSet<>("x");
        set.removeAll(Collections.singleton("x"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testClearThrows() {
        SingletonSet<String> set = new SingletonSet<>("x");
        set.clear();
    }
}
