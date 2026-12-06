package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.ArrayList;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link SingletonSet}.
 *
 * The tests are organised as follows:
 *
 * <ul>
 *   <li>Verification of the public API (method signatures)</li>
 *   <li>Basic functional tests for each method</li>
 *   <li>Edge‑case &amp; exception tests (null handling, iterator exhaustion,
 *       array‑size variations, unsupported operations, etc.)</li>
 * </ul>
 *
 * No mocking frameworks are used – all objects are created via the
 * constructors provided in the source class.
 */
public class SingletonSetTest {

    /* ---------------------------------------------------------------------- */
    /*  1.  Public method signatures (extracted for documentation purposes)  */
    /* ---------------------------------------------------------------------- */
    //   public SingletonSet(T element)
    //   public SingletonSet()
    //   public int size()
    //   public boolean isEmpty()
    //   public boolean contains(Object o)
    //   public Iterator<T> iterator()
    //   public Object[] toArray()
    //   public <T1> T1[] toArray(T1[] a)
    //   public boolean add(T t)
    //   public boolean remove(Object o)
    //   public boolean containsAll(Collection<?> c)
    //   public boolean addAll(Collection<? extends T> c)
    //   public boolean retainAll(Collection<?> c)
    //   public boolean removeAll(Collection<?> c)
    //   public void clear()
    /* ---------------------------------------------------------------------- */

    /* ---------------------------------------------------------------------- */
    /*  2.  Basic functionality tests                                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testConstructionWithNonNullElement() {
        SingletonSet<String> set = new SingletonSet<>("hello");
        assertEquals(1, set.size());
        assertFalse(set.isEmpty());
        assertTrue(set.contains("hello"));
    }

    @Test
    public void testConstructionWithNullTreatsAsUninitialized() {
        SingletonSet<String> set = new SingletonSet<>(null);
        assertEquals(0, set.size());
        assertTrue(set.isEmpty());
        assertFalse(set.contains(null));
    }

    @Test
    public void testDefaultConstructorCreatesEmptySet() {
        SingletonSet<Integer> set = new SingletonSet<>();
        assertEquals(0, set.size());
        assertTrue(set.isEmpty());
    }

    @Test
    public void testAddWhenEmpty() {
        SingletonSet<String> set = new SingletonSet<>();
        assertTrue(set.add("world"));
        assertEquals(1, set.size());
        assertTrue(set.contains("world"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddWhenAlreadyContainsElementThrows() {
        SingletonSet<String> set = new SingletonSet<>("first");
        set.add("second"); // should throw
    }

    @Test
    public void testIteratorSingleElement() {
        SingletonSet<Integer> set = new SingletonSet<>(42);
        Iterator<Integer> it = set.iterator();
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(42), it.next());
        assertFalse(it.hasNext());
    }

    @Test(expected = NoSuchElementException.class)
    public void testIteratorNextBeyondElementThrows() {
        SingletonSet<Integer> set = new SingletonSet<>(99);
        Iterator<Integer> it = set.iterator();
        it.next(); // first (valid)
        it.next(); // second -> exception
        return; // never reached
    }

    @Test
    public void testToArrayWhenEmpty() {
        SingletonSet<String> set = new SingletonSet<>();
        Object[] arr = set.toArray();
        assertNotNull(arr);
        assertEquals(0, arr.length);
    }

    @Test
    public void testToArrayWhenNonEmpty() {
        SingletonSet<String> set = new SingletonSet<>("elem");
        Object[] arr = set.toArray();
        assertArrayEquals(new Object[]{"elem"}, arr);
    }

    @Test
    public void testToArrayWithSuppliedArrayLargerThanOne() {
        SingletonSet<String> set = new SingletonSet<>("x");
        String[] supplied = new String[3];
        String[] result = set.toArray(supplied);
        assertSame(supplied, result);
        assertEquals("x", result[0]);
        assertNull(result[1]); // per contract: set next slot to null
        // remaining slots unchanged (null by default)
        assertNull(result[2]);
    }

    @Test
    public void testToArrayWithSuppliedArrayExactlyOne() {
        SingletonSet<Integer> set = new SingletonSet<>(7);
        Integer[] supplied = new Integer[1];
        Integer[] result = set.toArray(supplied);
        assertSame(supplied, result);
        assertEquals(Integer.valueOf(7), result[0]);
    }

    @Test
    public void testToArrayWithZeroLengthSuppliedArray() {
        SingletonSet<String> set = new SingletonSet<>("z");
        String[] supplied = new String[0];
        String[] result = set.toArray(supplied);
        assertNotSame(supplied, result);
        assertEquals(1, result.length);
        assertEquals("z", result[0]);
    }

    @Test
    public void testContainsAllWithMatchingSingleton() {
        SingletonSet<String> set = new SingletonSet<>("match");
        List<String> list = Collections.singletonList("match");
        assertTrue(set.containsAll(list));
    }

    @Test
    public void testContainsAllWithNonMatchingOrDifferentSize() {
        SingletonSet<String> set = new SingletonSet<>("a");
        // different size
        List<String> two = Arrays.asList("a", "b");
        assertFalse(set.containsAll(two));

        // same size but different element
        List<String> oneDiff = Collections.singletonList("b");
        assertFalse(set.containsAll(oneDiff));
    }

    /* ---------------------------------------------------------------------- */
    /*  3.  Edge‑case & exception tests                                        */
    /* ---------------------------------------------------------------------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAlwaysThrows() {
        SingletonSet<String> set = new SingletonSet<>("x");
        set.remove("x");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAllAlwaysThrows() {
        SingletonSet<String> set = new SingletonSet<>("x");
        set.addAll(Arrays.asList("a", "b"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRetainAllAlwaysThrows() {
        SingletonSet<String> set = new SingletonSet<>("x");
        set.retainAll(Collections.singleton("x"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAllAlwaysThrows() {
        SingletonSet<String> set = new SingletonSet<>("x");
        set.removeAll(Collections.singleton("x"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testClearAlwaysThrows() {
        SingletonSet<String> set = new SingletonSet<>("x");
        set.clear();
    }

    @Test
    public void testAddNullWhenSetIsEmpty() {
        SingletonSet<String> set = new SingletonSet<>();
        assertTrue(set.add(null));
        assertEquals(1, set.size());
        // contains(null) will NPE because element is null and equals is called.
        // Verify that calling contains(null) throws NPE.
        try {
            set.contains(null);
            fail("Expected NullPointerException when calling contains(null) on a set whose element is null");
        } catch (NullPointerException expected) {
            // expected path
        }
        // contains on a different object should be false, not NPE
        assertFalse(set.contains("anything"));
    }

    @Test
    public void testIteratorHasNextReflectsEmptyState() {
        SingletonSet<String> empty = new SingletonSet<>();
        assertFalse(empty.iterator().hasNext());

        SingletonSet<String> nonEmpty = new SingletonSet<>("val");
        Iterator<String> it = nonEmpty.iterator();
        assertTrue(it.hasNext());
        it.next(); // exhaust
        assertFalse(it.hasNext());
    }

    @Test
    public void testToArrayGenericArrayTypePreservation() {
        SingletonSet<Integer> set = new SingletonSet<>(123);
        Integer[] target = new Integer[2];
        Integer[] result = set.toArray(target);
        assertSame(target, result);
        assertEquals(Integer.valueOf(123), result[0]);
        assertNull(result[1]);
    }

    @Test
    public void testContainsWithDifferentObjectTypes() {
        SingletonSet<Number> set = new SingletonSet<>(Integer.valueOf(5));
        assertTrue(set.contains(Integer.valueOf(5)));
        assertFalse(set.contains(Long.valueOf(5L)));
        // null should be false (element is not UNINITIALIZED)
        assertFalse(set.contains(null));
    }

    @Test
    public void testSizeAndIsEmptyAfterAddAndAfterConstructionWithNull() {
        // start empty
        SingletonSet<String> set = new SingletonSet<>();
        assertEquals(0, set.size());
        assertTrue(set.isEmpty());

        // add a non‑null element
        set.add("foo");
        assertEquals(1, set.size());
        assertFalse(set.isEmpty());

        // new set constructed with null should be empty
        SingletonSet<String> nullConstructed = new SingletonSet<>(null);
        assertEquals(0, nullConstructed.size());
        assertTrue(nullConstructed.isEmpty());
    }

    /* ---------------------------------------------------------------------- */
    /*  4.  Verify that the class really implements Set (compile‑time check)   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testImplementsSetInterface() {
        SingletonSet<String> set = new SingletonSet<>("x");
        assertTrue(set instanceof Set);
    }
}
