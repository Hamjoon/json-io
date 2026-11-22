package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class CollectionFactoryTest {

    private final CollectionFactory factory = new CollectionFactory();

    /*** 1. PUBLIC METHOD LIST ***/
    // public Object newInstance(Class<?> c, JsonObject jObj, Resolver resolver)

    /*** 2. BASIC FUNCTIONALITY TESTS ***/

    @Test
    public void testNewInstance_Deque_ReturnsArrayDeque() {
        Object result = factory.newInstance(Deque.class, null, null);
        assertTrue("Result should be an ArrayDeque", result instanceof ArrayDeque);
    }

    @Test
    public void testNewInstance_Queue_ReturnsLinkedList() {
        Object result = factory.newInstance(Queue.class, null, null);
        assertTrue("Result should be a LinkedList", result instanceof LinkedList);
    }

    @Test
    public void testNewInstance_List_ReturnsArrayList() {
        Object result = factory.newInstance(List.class, null, null);
        assertTrue("Result should be an ArrayList", result instanceof ArrayList);
    }

    @Test
    public void testNewInstance_NavigableSet_ReturnsTreeSet() {
        Object result = factory.newInstance(NavigableSet.class, null, null);
        assertTrue("Result should be a TreeSet", result instanceof TreeSet);
    }

    @Test
    public void testNewInstance_SortedSet_ReturnsTreeSet() {
        Object result = factory.newInstance(SortedSet.class, null, null);
        assertTrue("Result should be a TreeSet", result instanceof TreeSet);
    }

    @Test
    public void testNewInstance_Set_ReturnsLinkedHashSet() {
        Object result = factory.newInstance(Set.class, null, null);
        assertTrue("Result should be a LinkedHashSet", result instanceof LinkedHashSet);
    }

    @Test
    public void testNewInstance_Collection_ReturnsArrayList() {
        Object result = factory.newInstance(Collection.class, null, null);
        assertTrue("Result should be an ArrayList", result instanceof ArrayList);
    }

    /*** 3. EDGE CASES & EXCEPTION HANDLING ***/

    // a) Class that implements multiple collection interfaces – ordering matters
    @Test
    public void testNewInstance_LinkedListClass_MatchesDequeFirst() {
        // LinkedList implements Deque, Queue, List, Collection
        Object result = factory.newInstance(LinkedList.class, null, null);
        assertTrue("LinkedList.class should be treated as Deque and return ArrayDeque",
                result instanceof ArrayDeque);
    }

    // b) TreeSet implements NavigableSet, SortedSet, Set, Collection – first match is NavigableSet
    @Test
    public void testNewInstance_TreeSetClass_MatchesNavigableSetFirst() {
        Object result = factory.newInstance(TreeSet.class, null, null);
        assertTrue("TreeSet.class should be treated as NavigableSet and return TreeSet",
                result instanceof TreeSet);
    }

    // c) Custom class that only implements Collection (no sub‑interface)
    @Test
    public void testNewInstance_CustomCollectionImplementation_ReturnsArrayList() {
        class MyCollection implements Collection<Object> {
            public int size() { return 0; }
            public boolean isEmpty() { return true; }
            public boolean contains(Object o) { return false; }
            public Iterator<Object> iterator() { return Collections.emptyIterator(); }
            public Object[] toArray() { return new Object[0]; }
            public <T> T[] toArray(T[] a) { return a; }
            public boolean add(Object o) { return false; }
            public boolean remove(Object o) { return false; }
            public boolean containsAll(Collection<?> c) { return false; }
            public boolean addAll(Collection<? extends Object> c) { return false; }
            public boolean removeAll(Collection<?> c) { return false; }
            public boolean retainAll(Collection<?> c) { return false; }
            public void clear() {}
        }
        Object result = factory.newInstance(MyCollection.class, null, null);
        assertTrue("Custom Collection implementation should return an ArrayList",
                result instanceof ArrayList);
    }

    // d) Unsupported class – should throw JsonIoException
    @Test(expected = JsonIoException.class)
    public void testNewInstance_UnsupportedClass_ThrowsJsonIoException() {
        factory.newInstance(String.class, null, null);
    }

    // e) Null class argument – should throw NullPointerException (isAssignableFrom on null)
    @Test(expected = NullPointerException.class)
    public void testNewInstance_NullClass_ThrowsNullPointerException() {
        factory.newInstance(null, null, null);
    }

    // f) Null JsonObject and Resolver are allowed – method should still work
    @Test
    public void testNewInstance_NullJsonObjectAndResolver_StillCreatesCollection() {
        Object result = factory.newInstance(Set.class, null, null);
        assertTrue(result instanceof LinkedHashSet);
    }
}
