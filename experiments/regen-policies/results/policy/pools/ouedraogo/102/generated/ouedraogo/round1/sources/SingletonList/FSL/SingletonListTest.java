package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;

public class SingletonListTest {

    /* ---------- Construction and basic state ---------- */

    @Test
    public void testEmptyConstructionAndSize() {
        SingletonList<String> empty = new SingletonList<>();
        assertEquals(0, empty.size());
        assertTrue(empty.isEmpty());
        assertEquals(Collections.emptyList(), empty);
    }

    @Test
    public void testConstructionWithNonNullElement() {
        SingletonList<String> list = new SingletonList<>("one");
        assertEquals(1, list.size());
        assertFalse(list.isEmpty());
        assertEquals("one", list.get(0));
    }

    @Test
    public void testConstructionWithNullTreatsAsEmpty() {
        SingletonList<String> list = new SingletonList<>(null);
        assertEquals(0, list.size());
        assertTrue(list.isEmpty());
        // Adding a real element later should work
        assertTrue(list.add("first"));
        assertEquals(1, list.size());
        assertEquals("first", list.get(0));
    }

    /* ---------- contains & index methods ---------- */

    @Test
    public void testContainsAndIndex() {
        SingletonList<Integer> list = new SingletonList<>(42);
        assertTrue(list.contains(42));
        assertFalse(list.contains(0));
        assertEquals(0, list.indexOf(42));
        assertEquals(0, list.lastIndexOf(42));
        assertEquals(-1, list.indexOf(99));
    }

    @Test
    public void testContainsAll() {
        SingletonList<String> list = new SingletonList<>("a");
        Collection<String> oneMatch = Collections.singletonList("a");
        Collection<String> twoElements = Arrays.asList("a", "b");
        assertTrue(list.containsAll(oneMatch));
        assertFalse(list.containsAll(twoElements));
        assertFalse(list.containsAll(Collections.emptyList()));
    }

    /* ---------- add behavior ---------- */

    @Test
    public void testAddToEmptyList() {
        SingletonList<String> list = new SingletonList<>();
        assertTrue(list.add("x"));
        assertEquals(1, list.size());
        assertEquals("x", list.get(0));
    }

    @Test
    public void testAddToNonEmptyThrows() {
        SingletonList<String> list = new SingletonList<>("y");
        try {
            list.add("z");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    /* ---------- unsupported mutation methods ---------- */

    @Test
    public void testUnsupportedMutations() {
        SingletonList<String> list = new SingletonList<>("elem");
        List<Runnable> actions = Arrays.asList(
                () -> list.remove("elem"),
                () -> list.addAll(Collections.singleton("x")),
                () -> list.addAll(0, Collections.singleton("x")),
                () -> list.removeAll(Collections.singleton("elem")),
                () -> list.retainAll(Collections.singleton("elem")),
                () -> list.clear(),
                () -> list.add(0, "x"),
                () -> list.remove(0)
        );
        for (Runnable r : actions) {
            try {
                r.run();
                fail("Expected UnsupportedOperationException");
            } catch (UnsupportedOperationException ignored) {
            }
        }
    }

    /* ---------- get and set ---------- */

    @Test
    public void testGetValidAndInvalid() {
        SingletonList<String> list = new SingletonList<>("val");
        assertEquals("val", list.get(0));
        try {
            list.get(1);
            fail("Expected IndexOutOfBoundsException");
        } catch (IndexOutOfBoundsException ignored) {
        }
        try {
            new SingletonList<String>().get(0);
            fail("Expected IndexOutOfBoundsException for empty list");
        } catch (IndexOutOfBoundsException ignored) {
        }
    }

    @Test
    public void testSetReplacesElement() {
        SingletonList<String> list = new SingletonList<>("old");
        String previous = list.set(0, "new");
        assertEquals("old", previous);
        assertEquals("new", list.get(0));

        try {
            list.set(1, "oops");
            fail("Expected IndexOutOfBoundsException");
        } catch (IndexOutOfBoundsException ignored) {
        }
    }

    /* ---------- iterator and listIterator ---------- */

    @Test
    public void testIteratorTraversal() {
        SingletonList<String> list = new SingletonList<>("item");
        Iterator<String> it = list.iterator();
        assertTrue(it.hasNext());
        assertEquals("item", it.next());
        assertFalse(it.hasNext());
        try {
            it.next();
            fail("Expected NoSuchElementException");
        } catch (NoSuchElementException ignored) {
        }
    }

    @Test
    public void testListIteratorForwardAndBackward() {
        SingletonList<Integer> list = new SingletonList<>(10);
        ListIterator<Integer> li = list.listIterator();

        // initially cursor = 0
        assertTrue(li.hasNext());
        assertFalse(li.hasPrevious());
        assertEquals(0, li.nextIndex());
        assertEquals(-1, li.previousIndex());

        // move forward
        assertEquals(Integer.valueOf(10), li.next());
        assertFalse(li.hasNext());
        assertTrue(li.hasPrevious());
        assertEquals(1, li.nextIndex());
        assertEquals(0, li.previousIndex());

        // move backward
        assertEquals(Integer.valueOf(10), li.previous());
        assertTrue(li.hasNext());
        assertFalse(li.hasPrevious());

        // test set after next()
        li.next(); // cursor = 1 again
        li.set(20);
        assertEquals(Integer.valueOf(20), list.get(0));

        // test illegal set when cursor not after next()
        li = list.listIterator();
        try {
            li.set(30);
            fail("Expected IllegalStateException");
        } catch (IllegalStateException ignored) {
        }

        // remove and add are unsupported
        try {
            li.remove();
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
        try {
            li.add(99);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testListIteratorWithStartIndex() {
        // start index 0 on empty list -> allowed
        ListIterator<String> itEmpty = new SingletonList<String>().listIterator(0);
        assertFalse(itEmpty.hasNext());

        // start index 1 on empty list -> illegal
        try {
            new SingletonList<String>().listIterator(1);
            fail("Expected IndexOutOfBoundsException");
        } catch (IndexOutOfBoundsException ignored) {
        }

        // start index 1 on non‑empty list -> iterator positioned after element
        ListIterator<String> itFull = new SingletonList<>("z").listIterator(1);
        assertFalse(itFull.hasNext());
        assertTrue(itFull.hasPrevious());
        assertEquals("z", itFull.previous());
    }

    /* ---------- toArray variants ---------- */

    @Test
    public void testToArrayObject() {
        SingletonList<String> empty = new SingletonList<>();
        assertArrayEquals(new Object[0], empty.toArray());

        SingletonList<String> full = new SingletonList<>("a");
        assertArrayEquals(new Object[]{"a"}, full.toArray());
    }

    @Test
    public void testToArrayGenericArraySizedCorrectly() {
        SingletonList<String> list = new SingletonList<>("x");

        // provided array larger than needed
        String[] big = new String[3];
        big[0] = "init";
        String[] result = list.toArray(big);
        assertSame(big, result);
        assertEquals("x", result[0]);
        assertNull(result[1]); // per implementation
        assertEquals("init", result[2]); // untouched

        // provided array size 0 -> new array created
        String[] zero = new String[0];
        String[] created = list.toArray(zero);
        assertNotSame(zero, created);
        assertArrayEquals(new String[]{"x"}, created);
    }

    @Test
    public void testToArrayGenericArrayWhenEmpty() {
        SingletonList<String> empty = new SingletonList<>();

        String[] a = new String[2];
        a[0] = "foo";
        a[1] = "bar";
        String[] result = empty.toArray(a);
        assertSame(a, result);
        assertNull(result[0]); // first element set to null
        assertEquals("bar", result[1]); // second element unchanged
    }

    /* ---------- subList variations ---------- */

    @Test
    public void testSubListEmptyScenarios() {
        SingletonList<Integer> empty = new SingletonList<>();
        assertTrue(empty.subList(0, 0).isEmpty());

        SingletonList<Integer> singleton = new SingletonList<>(5);
        assertTrue(singleton.subList(0, 0).isEmpty());
    }

    @Test
    public void testSubListFullSingleton() {
        SingletonList<String> list = new SingletonList<>("only");
        List<String> sub = list.subList(0, 1);
        assertEquals(1, sub.size());
        assertEquals("only", sub.get(0));
        // The returned list should be immutable (singletonList)
        try {
            sub.add("x");
            fail("Expected UnsupportedOperationException from singleton list");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testSubListInvalidIndices() {
        SingletonList<String> list = new SingletonList<>("val");
        try {
            list.subList(1, 1);
            fail("Expected IndexOutOfBoundsException");
        } catch (IndexOutOfBoundsException ignored) {
        }
        try {
            list.subList(-1, 0);
            fail("Expected IndexOutOfBoundsException");
        } catch (IndexOutOfBoundsException ignored) {
        }
        try {
            list.subList(0, 2);
            fail("Expected IndexOutOfBoundsException");
        } catch (IndexOutOfBoundsException ignored) {
        }
    }

    /* ---------- equals and hashCode ---------- */

    @Test
    public void testEqualsWithVariousObjects() {
        SingletonList<String> a = new SingletonList<>("same");
        SingletonList<String> b = new SingletonList<>("same");
        List<String> javaSingleton = Collections.singletonList("same");
        List<String> javaEmpty = Collections.emptyList();

        assertTrue(a.equals(b));
        assertTrue(a.equals(javaSingleton));
        assertFalse(a.equals(javaEmpty));
        assertFalse(a.equals("not a list"));
        assertTrue(a.equals(a)); // reflexive
    }

    @Test
    public void testHashCodeConsistency() {
        SingletonList<Integer> list = new SingletonList<>(7);
        int expected = Arrays.hashCode(new Object[]{7});
        assertEquals(expected, list.hashCode());

        SingletonList<Integer> empty = new SingletonList<>();
        assertEquals(1, empty.hashCode());
    }

    /* ---------- additional edge cases ---------- */

    @Test
    public void testContainsWhenElementIsNullStoredExplicitly() {
        // Using add on an empty list to store a null value
        SingletonList<String> list = new SingletonList<>();
        list.add(null);
        assertEquals(1, list.size());
        assertTrue(list.contains(null));
        assertEquals(0, list.indexOf(null));
        assertEquals(0, list.lastIndexOf(null));
    }
}
