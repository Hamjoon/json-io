package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SingletonSetTest {

    @Test
    public void testEmptyConstructorAndSize() {
        SingletonSet<String> set = new SingletonSet<>();
        assertEquals("Empty set should have size 0", 0, set.size());
        assertTrue("Empty set should be empty", set.isEmpty());
    }

    @Test
    public void testConstructorWithNonNullElement() {
        SingletonSet<Integer> set = new SingletonSet<>(42);
        assertEquals(1, set.size());
        assertFalse(set.isEmpty());
        assertTrue(set.contains(42));
    }

    @Test
    public void testConstructorWithNullTreatedAsUninitialized() {
        SingletonSet<Object> set = new SingletonSet<>(null);
        assertEquals(0, set.size());
        assertTrue(set.isEmpty());
        assertFalse(set.contains(null));
    }

    @Test
    public void testContainsBehavior() {
        SingletonSet<String> set = new SingletonSet<>("hello");
        assertTrue(set.contains("hello"));
        assertFalse(set.contains("world"));
        assertFalse(set.contains(null));
    }

    @Test
    public void testIteratorOnNonEmptySet() {
        SingletonSet<String> set = new SingletonSet<>("elem");
        Iterator<String> it = set.iterator();
        assertTrue(it.hasNext());
        assertEquals("elem", it.next());
        assertFalse(it.hasNext());
        try {
            it.next();
            fail("Expected NoSuchElementException after iteration finished");
        } catch (NoSuchElementException expected) {
            // expected
        }
    }

    @Test
    public void testIteratorOnEmptySet() {
        SingletonSet<String> set = new SingletonSet<>();
        Iterator<String> it = set.iterator();
        assertFalse(it.hasNext());
        try {
            it.next();
            fail("Expected NoSuchElementException on empty iterator");
        } catch (NoSuchElementException expected) {
            // expected
        }
    }

    @Test
    public void testToArrayEmpty() {
        SingletonSet<String> set = new SingletonSet<>();
        Object[] array = set.toArray();
        assertNotNull(array);
        assertEquals(0, array.length);
    }

    @Test
    public void testToArrayNonEmpty() {
        SingletonSet<String> set = new SingletonSet<>("value");
        Object[] array = set.toArray();
        assertArrayEquals(new Object[]{"value"}, array);
    }

    @Test
    public void testToArrayGenericArrayLongerThanNeeded() {
        SingletonSet<Integer> set = new SingletonSet<>(7);
        Integer[] supplied = new Integer[3];
        supplied[1] = 99; // filler to ensure it gets cleared
        Integer[] result = set.toArray(supplied);
        assertSame("Should return the supplied array when it has room", supplied, result);
        assertEquals(Integer.valueOf(7), result[0]);
        assertNull("Second element must be null per contract", result[1]);
    }

    @Test
    public void testToArrayGenericArrayExactSize() {
        SingletonSet<String> set = new SingletonSet<>("test");
        String[] supplied = new String[1];
        String[] result = set.toArray(supplied);
        assertSame("Should return the supplied array when length == 1", supplied, result);
        assertEquals("test", result[0]);
    }

    @Test
    public void testToArrayGenericArrayZeroLength() {
        SingletonSet<String> set = new SingletonSet<>("z");
        String[] supplied = new String[0];
        String[] result = set.toArray(supplied);
        assertNotSame("Should create a new array when supplied length is 0", supplied, result);
        assertEquals(1, result.length);
        assertEquals("z", result[0]);
    }

    @Test
    public void testAddToEmptySet() {
        SingletonSet<String> set = new SingletonSet<>();
        assertTrue("Adding first element should return true", set.add("first"));
        assertEquals(1, set.size());
        assertTrue(set.contains("first"));
        // Adding second element should throw
        try {
            set.add("second");
            fail("Expected UnsupportedOperationException when adding second element");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testAddNullElementIsTreatedAsUninitialized() {
        SingletonSet<Object> set = new SingletonSet<>(null);
        assertEquals(0, set.size());
        // Adding a real element now should succeed
        assertTrue(set.add("real"));
        assertEquals(1, set.size());
        assertTrue(set.contains("real"));
    }

    @Test
    public void testRemoveUnsupported() {
        SingletonSet<String> set = new SingletonSet<>("x");
        try {
            set.remove("x");
            fail("Expected UnsupportedOperationException for remove");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testContainsAll() {
        SingletonSet<String> set = new SingletonSet<>("only");
        List<String> matching = Collections.singletonList("only");
        List<String> nonMatching = Arrays.asList("only", "extra");
        List<String> different = Collections.singletonList("different");

        assertTrue(set.containsAll(matching));
        assertFalse(set.containsAll(nonMatching));
        assertFalse(set.containsAll(different));
    }

    @Test
    public void testAddAllUnsupported() {
        SingletonSet<Integer> set = new SingletonSet<>(1);
        try {
            set.addAll(Arrays.asList(2, 3));
            fail("Expected UnsupportedOperationException for addAll");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testRetainAllUnsupported() {
        SingletonSet<String> set = new SingletonSet<>("keep");
        try {
            set.retainAll(Collections.singleton("keep"));
            fail("Expected UnsupportedOperationException for retainAll");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testRemoveAllUnsupported() {
        SingletonSet<String> set = new SingletonSet<>("remove");
        try {
            set.removeAll(Collections.singleton("remove"));
            fail("Expected UnsupportedOperationException for removeAll");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testClearUnsupported() {
        SingletonSet<String> set = new SingletonSet<>("clear");
        try {
            set.clear();
            fail("Expected UnsupportedOperationException for clear");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testEqualsAndHashCodeNotImplementedButSetContract() {
        // Since SingletonSet does not override equals/hashCode, default Object identity is used.
        SingletonSet<String> set1 = new SingletonSet<>("a");
        SingletonSet<String> set2 = new SingletonSet<>("a");
        assertFalse("Different instances should not be equal", set1.equals(set2));
        assertNotEquals(set1.hashCode(), set2.hashCode());
    }
}
