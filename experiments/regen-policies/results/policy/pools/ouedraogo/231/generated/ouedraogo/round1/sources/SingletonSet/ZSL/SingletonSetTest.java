package com.cedarsoftware.io.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.*;

public class SingletonSetTest {

    /* --------------------------------------------------------------
     * size() and isEmpty()
     * -------------------------------------------------------------- */
    @Test
    public void testSizeAndIsEmptyWhenInitialized() {
        SingletonSet<String> set = new SingletonSet<>("hello");
        assertEquals("Size should be 1 when element is present", 1, set.size());
        assertFalse("Set should not be empty when element is present", set.isEmpty());
    }

    @Test
    public void testSizeAndIsEmptyWhenUninitialized() {
        SingletonSet<String> set = new SingletonSet<>();
        assertEquals("Size should be 0 when no element is set", 0, set.size());
        assertTrue("Set should be empty when no element is set", set.isEmpty());
    }

    /* --------------------------------------------------------------
     * contains()
     * -------------------------------------------------------------- */
    @Test
    public void testContainsWhenInitialized() {
        SingletonSet<Integer> set = new SingletonSet<>(42);
        assertTrue("Set should contain the stored element", set.contains(42));
        assertFalse("Set should not contain a different element", set.contains(99));
    }

    @Test
    public void testContainsWhenElementIsNull() {
        // Passing null to constructor stores UNINITIALIZED, so contains(null) must be false
        SingletonSet<Object> set = new SingletonSet<>(null);
        assertFalse("Set should not contain null when constructed with null", set.contains(null));
    }

    @Test
    public void testContainsWhenUninitialized() {
        SingletonSet<String> set = new SingletonSet<>();
        assertFalse("Empty set should not contain any element", set.contains("anything"));
    }

    /* --------------------------------------------------------------
     * iterator()
     * -------------------------------------------------------------- */
    @Test
    public void testIteratorWhenInitialized() {
        SingletonSet<String> set = new SingletonSet<>("item");
        Iterator<String> it = set.iterator();

        assertTrue("Iterator should have next element", it.hasNext());
        assertEquals("Iterator should return the stored element", "item", it.next());
        assertFalse("Iterator should be exhausted after one element", it.hasNext());

        try {
            it.next();
            fail("Calling next() on exhausted iterator should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected
        }
    }

    @Test
    public void testIteratorWhenUninitialized() {
        SingletonSet<String> set = new SingletonSet<>();
        Iterator<String> it = set.iterator();

        assertFalse("Iterator should have no elements for empty set", it.hasNext());

        try {
            it.next();
            fail("Calling next() on empty iterator should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected
        }
    }

    /* --------------------------------------------------------------
     * toArray()
     * -------------------------------------------------------------- */
    @Test
    public void testToArrayWhenInitialized() {
        SingletonSet<String> set = new SingletonSet<>("value");
        Object[] array = set.toArray();

        assertEquals("Array length should be 1", 1, array.length);
        assertEquals("Array element should be the stored value", "value", array[0]);
    }

    @Test
    public void testToArrayWhenUninitialized() {
        SingletonSet<String> set = new SingletonSet<>();
        Object[] array = set.toArray();

        assertEquals("Array length should be 0 for empty set", 0, array.length);
    }

    /* --------------------------------------------------------------
     * toArray(T1[])
     * -------------------------------------------------------------- */
    @Test
    public void testToArrayWithSuppliedArrayLargerThanOne() {
        SingletonSet<Integer> set = new SingletonSet<>(7);
        Integer[] supplied = new Integer[3];
        supplied[0] = -1;
        supplied[1] = -2;
        supplied[2] = -3;

        Integer[] result = set.toArray(supplied);

        assertSame("Result should be the same array instance when length > 0", supplied, result);
        assertEquals("First element should be the set element", Integer.valueOf(7), result[0]);
        assertNull("Second element should be set to null per contract", result[1]);
        // third element unchanged (implementation does not modify it)
        assertEquals("Third element should remain unchanged", Integer.valueOf(-3), result[2]);
    }

    @Test
    public void testToArrayWithSuppliedArrayExactSize() {
        SingletonSet<String> set = new SingletonSet<>("hello");
        String[] supplied = new String[1];
        String[] result = set.toArray(supplied);

        assertSame("Result should be the same array instance when length == 1", supplied, result);
        assertEquals("Array should contain the element", "hello", result[0]);
    }

    @Test
    public void testToArrayWithSuppliedArrayZeroLength() {
        SingletonSet<String> set = new SingletonSet<>("world");
        String[] supplied = new String[0];
        String[] result = set.toArray(supplied);

        assertNotSame("Result should be a new array when supplied length is 0", supplied, result);
        assertEquals("Result array length should be 1", 1, result.length);
        assertEquals("Result array should contain the element", "world", result[0]);
    }

    @Test
    public void testToArrayWhenUninitializedReturnsSuppliedArray() {
        SingletonSet<String> set = new SingletonSet<>();
        String[] supplied = new String[] { "a", "b" };
        String[] result = set.toArray(supplied);

        assertSame("Result should be the same array instance when set is empty", supplied, result);
        // No modification expected
        assertArrayEquals("Array contents should be unchanged", new String[] { "a", "b" }, result);
    }

    /* --------------------------------------------------------------
     * add()
     * -------------------------------------------------------------- */
    @Test
    public void testAddWhenEmpty() {
        SingletonSet<String> set = new SingletonSet<>();
        assertTrue("Adding to an empty set should return true", set.add("first"));
        assertEquals("Size should become 1 after add", 1, set.size());
        assertTrue("Set should contain the newly added element", set.contains("first"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddWhenAlreadyHasElementThrows() {
        SingletonSet<String> set = new SingletonSet<>("existing");
        set.add("new"); // should throw
    }

    /* --------------------------------------------------------------
     * remove()
     * -------------------------------------------------------------- */
    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAlwaysThrows() {
        SingletonSet<Integer> set = new SingletonSet<>(10);
        set.remove(10);
    }

    /* --------------------------------------------------------------
     * containsAll()
     * -------------------------------------------------------------- */
    @Test
    public void testContainsAllPositive() {
        SingletonSet<String> set = new SingletonSet<>("only");
        Collection<String> coll = Collections.singletonList("only");
        assertTrue("containsAll should return true for a collection with the same single element", set.containsAll(coll));
    }

    @Test
    public void testContainsAllNegativeDifferentSize() {
        SingletonSet<String> set = new SingletonSet<>("only");
        Collection<String> coll = Arrays.asList("only", "extra");
        assertFalse("containsAll should return false when collection size != 1", set.containsAll(coll));
    }

    @Test
    public void testContainsAllNegativeDifferentElement() {
        SingletonSet<String> set = new SingletonSet<>("only");
        Collection<String> coll = Collections.singletonList("different");
        assertFalse("containsAll should return false when collection does not contain the element", set.containsAll(coll));
    }

    /* --------------------------------------------------------------
     * addAll(), retainAll(), removeAll(), clear()
     * -------------------------------------------------------------- */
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
