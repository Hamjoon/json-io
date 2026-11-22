package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class CollectionFactoryTest {

    private final CollectionFactory factory = new CollectionFactory();

    /* -------------------- basic happy‑path tests -------------------- */

    @Test
    public void testDequeReturnsArrayDeque() {
        Object result = factory.newInstance(Deque.class, null, null);
        assertTrue("Result should be an ArrayDeque", result instanceof ArrayDeque);
        assertEquals(ArrayDeque.class, result.getClass());
    }

    @Test
    public void testQueueReturnsLinkedList() {
        // PriorityQueue implements Queue but NOT Deque
        Object result = factory.newInstance(PriorityQueue.class, null, null);
        assertTrue("Result should be a LinkedList", result instanceof LinkedList);
        assertEquals(LinkedList.class, result.getClass());
    }

    @Test
    public void testListReturnsArrayList() {
        // ArrayList implements List but not Deque/Queue
        Object result = factory.newInstance(ArrayList.class, null, null);
        assertTrue("Result should be an ArrayList", result instanceof ArrayList);
        assertEquals(ArrayList.class, result.getClass());
    }

    @Test
    public void testNavigableSetReturnsTreeSet() {
        Object result = factory.newInstance(NavigableSet.class, null, null);
        assertTrue("Result should be a TreeSet", result instanceof TreeSet);
        assertEquals(TreeSet.class, result.getClass());
    }

    @Test
    public void testSortedSetReturnsTreeSet() {
        // SortedSet is a super‑interface of NavigableSet, but we test directly
        Object result = factory.newInstance(SortedSet.class, null, null);
        assertTrue("Result should be a TreeSet", result instanceof TreeSet);
        assertEquals(TreeSet.class, result.getClass());
    }

    @Test
    public void testSetReturnsLinkedHashSet() {
        Object result = factory.newInstance(Set.class, null, null);
        assertTrue("Result should be a LinkedHashSet", result instanceof LinkedHashSet);
        assertEquals(LinkedHashSet.class, result.getClass());
    }

    @Test
    public void testCollectionReturnsArrayList() {
        // Use a concrete class that implements Collection but not any of the above.
        // java.util.ArrayList already matches List, so we use an anonymous Collection implementation.
        Collection<Integer> anon = new Collection<Integer>() {
            public int size() { return 0; }
            public boolean isEmpty() { return true; }
            public boolean contains(Object o) { return false; }
            public Iterator<Integer> iterator() { return Collections.emptyIterator(); }
            public Object[] toArray() { return new Object[0]; }
            public <T> T[] toArray(T[] a) { return a; }
            public boolean add(Integer e) { return false; }
            public boolean remove(Object o) { return false; }
            public boolean containsAll(Collection<?> c) { return false; }
            public boolean addAll(Collection<? extends Integer> c) { return false; }
            public boolean removeAll(Collection<?> c) { return false; }
            public boolean retainAll(Collection<?> c) { return false; }
            public void clear() {}
        };
        Object result = factory.newInstance(anon.getClass(), null, null);
        assertTrue("Result should be an ArrayList (fallback)", result instanceof ArrayList);
        assertEquals(ArrayList.class, result.getClass());
    }

    /* -------------------- precedence test -------------------- */

    @Test
    public void testLinkedListMatchesDequeFirst() {
        // LinkedList implements Deque, Queue, List – the first matching clause is Deque
        Object result = factory.newInstance(LinkedList.class, null, null);
        assertTrue("LinkedList should be treated as Deque → ArrayDeque", result instanceof ArrayDeque);
        assertEquals(ArrayDeque.class, result.getClass());
    }

    /* -------------------- edge‑case / exception tests -------------------- */

    @Test(expected = NullPointerException.class)
    public void testNullClassThrowsNPE() {
        factory.newInstance(null, null, null);
    }

    @Test
    public void testUnsupportedClassThrowsJsonIoException() {
        try {
            factory.newInstance(String.class, null, null);
            fail("Expected JsonIoException to be thrown for non‑collection class");
        } catch (JsonIoException ex) {
            assertTrue("Exception message should contain the class name",
                    ex.getMessage().contains(String.class.getName()));
        }
    }
}
