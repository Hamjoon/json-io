package com.cedarsoftware.io.util;

import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test suite for {@link SingletonSet}.
 *
 * Public API extracted from the source:
 * <ul>
 *   <li>SingletonSet(T element)</li>
 *   <li>SingletonSet()</li>
 *   <li>int size()</li>
 *   <li>boolean isEmpty()</li>
 *   <li>boolean contains(Object o)</li>
 *   <li>Iterator<T> iterator()</li>
 *   <li>Object[] toArray()</li>
 *   <li>&lt;T1&gt; T1[] toArray(T1[] a)</li>
 *   <li>boolean add(T t)</li>
 *   <li>boolean remove(Object o)</li>
 *   <li>boolean containsAll(Collection<?> c)</li>
 *   <li>boolean addAll(Collection<? extends T> c)</li>
 *   <li>boolean retainAll(Collection<?> c)</li>
 *   <li>boolean removeAll(Collection<?> c)</li>
 *   <li>void clear()</li>
 * </ul>
 *
 * The tests below cover:
 * <ul>
 *   <li>basic behaviour of each method</li>
 *   <li>edge cases (empty set, null element, array size variations)</li>
 *   <li>exceptional paths (UnsupportedOperationException, NoSuchElementException)</li>
 * </ul>
 */
public class SingletonSetTest {

    /* --------------------------------------------------------------------- */
    /* --------------------------- Constructors ---------------------------- */
    /* --------------------------------------------------------------------- */

    @Test
    public void testConstructorWithNonNullElement() {
        SingletonSet<String> set = new SingletonSet<>("foo");
        assertFalse(set.isEmpty());
        assertEquals(1, set.size());
        assertTrue(set.contains("foo"));
    }

    @Test
    public void testConstructorWithNullElementTreatsAsEmpty() {
        SingletonSet<String> set = new SingletonSet<>(null);
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
        assertFalse(set.contains(null));
    }

    @Test
    public void testNoArgConstructorCreatesEmptySet() {
        SingletonSet<Integer> set = new SingletonSet<>();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    /* --------------------------------------------------------------------- */
    /* ---------------------------- size / isEmpty ------------------------ */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSizeWhenEmpty() {
        SingletonSet<Object> set = new SingletonSet<>();
        assertEquals(0, set.size());
    }

    @Test
    public void testSizeWhenContainsElement() {
        SingletonSet<String> set = new SingletonSet<>("bar");
        assertEquals(1, set.size());
    }

    @Test
    public void testIsEmptyWhenEmpty() {
        SingletonSet<Object> set = new SingletonSet<>();
        assertTrue(set.isEmpty());
    }

    @Test
    public void testIsEmptyWhenNotEmpty() {
        SingletonSet<String> set = new SingletonSet<>("baz");
        assertFalse(set.isEmpty());
    }

    /* --------------------------------------------------------------------- */
    /* ---------------------------- contains ------------------------------- */
    /* --------------------------------------------------------------------- */

    @Test
    public void testContainsMatchingElement() {
        SingletonSet<Integer> set = new SingletonSet<>(42);
        assertTrue(set.contains(42));
    }

    @Test
    public void testContainsNonMatchingElement() {
        SingletonSet<Integer> set = new SingletonSet<>(42);
        assertFalse(set.contains(7));
    }

    @Test
    public void testContainsOnEmptySet() {
        SingletonSet<String> set = new SingletonSet<>();
        assertFalse(set.contains("anything"));
    }

    @Test
    public void testContainsNullWhenElementIsNull() {
        // After adding null, contains(null) will throw NPE (as per implementation)
        SingletonSet<String> set = new SingletonSet<>();
        set.add(null);
        try {
            set.contains(null);
            fail("Expected NullPointerException when element is null");
        } catch (NullPointerException ignored) {
            // expected
        }
    }

    /* --------------------------------------------------------------------- */
    /* ----------------------------- iterator ------------------------------ */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIteratorHasNextAndNextWhenNotEmpty() {
        SingletonSet<String> set = new SingletonSet<>("item");
        Iterator<String> it = set.iterator();
        assertTrue(it.hasNext());
        assertEquals("item", it.next());
        assertFalse(it.hasNext());
    }

    @Test(expected = NoSuchElementException.class)
    public void testIteratorNextThrowsWhenEmpty() {
        SingletonSet<String> set = new SingletonSet<>();
        Iterator<String> it = set.iterator();
        it.next(); // should throw NoSuchElementException
    }

    @Test(expected = NoSuchElementException.class)
    public void testIteratorNextThrowsWhenCalledTwice() {
        SingletonSet<Integer> set = new SingletonSet<>(99);
        Iterator<Integer> it = set.iterator();
        assertEquals(Integer.valueOf(99), it.next());
        it.next(); // second call -> exception
    }

    /* --------------------------------------------------------------------- */
    /* ------------------------------ toArray ----------------------------- */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToArrayEmptySet() {
        SingletonSet<String> set = new SingletonSet<>();
        Object[] arr = set.toArray();
        assertArrayEquals(new Object[0], arr);
    }

    @Test
    public void testToArrayNonEmptySet() {
        SingletonSet<String> set = new SingletonSet<>("hello");
        Object[] arr = set.toArray();
        assertArrayEquals(new Object[]{"hello"}, arr);
    }

    @Test
    public void testGenericToArrayWithSufficientLengthArray() {
        SingletonSet<Integer> set = new SingletonSet<>(5);
        Integer[] target = new Integer[2];
        Integer[] result = set.toArray(target);
        assertSame(target, result);
        assertEquals(Integer.valueOf(5), result[0]);
        assertNull(result[1]); // spec: extra slot set to null
    }

    @Test
    public void testGenericToArrayWithExactLengthArray() {
        SingletonSet<String> set = new SingletonSet<>("x");
        String[] target = new String[1];
        String[] result = set.toArray(target);
        assertSame(target, result);
        assertEquals("x", result[0]);
    }

    @Test
    public void testGenericToArrayWithZeroLengthArrayCreatesNewArray() {
        SingletonSet<Double> set = new SingletonSet<>(3.14);
        Double[] target = new Double[0];
        Double[] result = set.toArray(target);
        assertNotSame(target, result);
        assertEquals(1, result.length);
        assertEquals(Double.valueOf(3.14), result[0]);
    }

    @Test
    public void testGenericToArrayWhenSetIsEmptyReturnsInputArray() {
        SingletonSet<String> set = new SingletonSet<>();
        String[] target = new String[]{"a", "b"};
        String[] result = set.toArray(target);
        assertSame(target, result);
        // content unchanged
        assertArrayEquals(new String[]{"a", "b"}, result);
    }

    /* --------------------------------------------------------------------- */
    /* ------------------------------- add -------------------------------- */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddToEmptySetSucceeds() {
        SingletonSet<String> set = new SingletonSet<>();
        assertTrue(set.add("first"));
        assertEquals(1, set.size());
        assertTrue(set.contains("first"));
    }

    @Test
    public void testAddNullToEmptySetSucceeds() {
        SingletonSet<String> set = new SingletonSet<>();
        assertTrue(set.add(null));
        assertEquals(1, set.size());
        // contains(null) throws NPE – we verify that the element is indeed null via reflection
        // (not required, but demonstrates the state)
        try {
            java.lang.reflect.Field f = SingletonSet.class.getDeclaredField("element");
            f.setAccessible(true);
            Object stored = f.get(set);
            assertNull(stored);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }

    @Test
    public void testAddWhenAlreadyContainsElementThrows() {
        SingletonSet<Integer> set = new SingletonSet<>(10);
        try {
            set.add(20);
            fail("Expected UnsupportedOperationException when adding to a non‑empty SingletonSet");
        } catch (UnsupportedOperationException e) {
            assertThat(e.getMessage(), containsString("Cannot add item to singleton set"));
        }
    }

    /* --------------------------------------------------------------------- */
    /* ------------------------------ remove ------------------------------ */
    /* --------------------------------------------------------------------- */

    @Test
    public void testRemoveAlwaysThrowsUnsupportedOperationException() {
        SingletonSet<String> set = new SingletonSet<>("x");
        try {
            set.remove("x");
            fail("Expected UnsupportedOperationException from remove()");
        } catch (UnsupportedOperationException e) {
            assertThat(e.getMessage(), containsString("Cannot remove item from singleton set"));
        }
    }

    /* --------------------------------------------------------------------- */
    /* ---------------------------- containsAll --------------------------- */
    /* --------------------------------------------------------------------- */

    @Test
    public void testContainsAllWhenExactlyOneMatchingElement() {
        SingletonSet<String> set = new SingletonSet<>("match");
        Collection<String> coll = Collections.singletonList("match");
        assertTrue(set.containsAll(coll));
    }

    @Test
    public void testContainsAllWhenCollectionSizeNotOne() {
        SingletonSet<String> set = new SingletonSet<>("match");
        Collection<String> coll = Arrays.asList("match", "extra");
        assertFalse(set.containsAll(coll));
    }

    @Test
    public void testContainsAllWhenSingleElementDoesNotMatch() {
        SingletonSet<String> set = new SingletonSet<>("match");
        Collection<String> coll = Collections.singletonList("different");
        assertFalse(set.containsAll(coll));
    }

    @Test
    public void testContainsAllOnEmptySetAlwaysFalse() {
        SingletonSet<String> set = new SingletonSet<>();
        Collection<String> coll = Collections.singletonList("anything");
        assertFalse(set.containsAll(coll));
    }

    /* --------------------------------------------------------------------- */
    /* ----------------------------- addAll -------------------------------- */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddAllThrowsUnsupportedOperationException() {
        SingletonSet<Integer> set = new SingletonSet<>(1);
        List<Integer> toAdd = Arrays.asList(2, 3);
        try {
            set.addAll(toAdd);
            fail("Expected UnsupportedOperationException from addAll()");
        } catch (UnsupportedOperationException e) {
            assertThat(e.getMessage(), containsString("Cannot add items to singleton set"));
        }
    }

    /* --------------------------------------------------------------------- */
    /* --------------------------- retainAll -------------------------------- */
    /* --------------------------------------------------------------------- */

    @Test
    public void testRetainAllThrowsUnsupportedOperationException() {
        SingletonSet<String> set = new SingletonSet<>("keep");
        try {
            set.retainAll(Collections.singleton("keep"));
            fail("Expected UnsupportedOperationException from retainAll()");
        } catch (UnsupportedOperationException e) {
            assertThat(e.getMessage(), containsString("Cannot modify singleton set"));
        }
    }

    /* --------------------------------------------------------------------- */
    /* --------------------------- removeAll -------------------------------- */
    /* --------------------------------------------------------------------- */

    @Test
    public void testRemoveAllThrowsUnsupportedOperationException() {
        SingletonSet<String> set = new SingletonSet<>("x");
        try {
            set.removeAll(Collections.singleton("x"));
            fail("Expected UnsupportedOperationException from removeAll()");
        } catch (UnsupportedOperationException e) {
            assertThat(e.getMessage(), containsString("Cannot remove items from singleton set"));
        }
    }

    /* --------------------------------------------------------------------- */
    /* ------------------------------ clear --------------------------------- */
    /* --------------------------------------------------------------------- */

    @Test
    public void testClearThrowsUnsupportedOperationException() {
        SingletonSet<String> set = new SingletonSet<>("y");
        try {
            set.clear();
            fail("Expected UnsupportedOperationException from clear()");
        } catch (UnsupportedOperationException e) {
            assertThat(e.getMessage(), containsString("Cannot clear singleton set"));
        }
    }
}
