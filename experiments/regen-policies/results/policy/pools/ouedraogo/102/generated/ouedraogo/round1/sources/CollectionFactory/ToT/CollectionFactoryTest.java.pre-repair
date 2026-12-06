package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class CollectionFactoryTest {

    private final CollectionFactory factory = new CollectionFactory();

    // Helper method to invoke the factory without needing a real JsonObject or Resolver
    private Object createInstance(Class<?> clazz) {
        JsonObject dummy = new JsonObject(); // empty placeholder, not used by the factory
        Resolver dummyResolver = null;       // factory does not use the resolver
        return factory.newInstance(clazz, dummy, dummyResolver);
    }

    @Test
    public void testDequeReturnsArrayDeque() {
        Object result = createInstance(Deque.class);
        assertTrue("Result should be an ArrayDeque", result instanceof ArrayDeque);
    }

    @Test
    public void testQueueReturnsLinkedList() {
        Object result = createInstance(Queue.class);
        assertTrue("Result should be a LinkedList", result instanceof LinkedList);
    }

    @Test
    public void testListReturnsArrayList() {
        Object result = createInstance(List.class);
        assertTrue("Result should be an ArrayList", result instanceof ArrayList);
    }

    @Test
    public void testNavigableSetReturnsTreeSet() {
        Object result = createInstance(NavigableSet.class);
        assertTrue("Result should be a TreeSet", result instanceof TreeSet);
    }

    @Test
    public void testSortedSetReturnsTreeSet() {
        Object result = createInstance(SortedSet.class);
        assertTrue("Result should be a TreeSet", result instanceof TreeSet);
    }

    @Test
    public void testSetReturnsLinkedHashSet() {
        Object result = createInstance(Set.class);
        assertTrue("Result should be a LinkedHashSet", result instanceof LinkedHashSet);
    }

    @Test
    public void testCollectionReturnsArrayList() {
        // java.util.Collection is an interface; using AbstractCollection (abstract) to test the fallback
        Object result = createInstance(AbstractCollection.class);
        assertTrue("Result should be an ArrayList", result instanceof ArrayList);
    }

    @Test(expected = JsonIoException.class)
    public void testUnsupportedClassThrowsException() {
        // String does not implement Collection hierarchy
        createInstance(String.class);
    }

    @Test
    public void testMultipleInterfaceResolutionPrefersDeque() {
        // LinkedList implements Deque, Queue, and List.
        // The factory should match Deque first and therefore return an ArrayDeque.
        Object result = createInstance(LinkedList.class);
        assertTrue("Result should be an ArrayDeque because Deque is matched first",
                result instanceof ArrayDeque);
    }

    @Test(expected = NullPointerException.class)
    public void testNullClassThrowsNullPointerException() {
        // Passing null should result in a NPE when isAssignableFrom is invoked.
        createInstance(null);
    }
}
