package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class CollectionFactoryTest {

    private final CollectionFactory factory = new CollectionFactory();

    /**
     * Helper that calls the factory with dummy JsonObject / Resolver (both can be null because the
     * implementation does not use them) and returns the created instance.
     */
    private Object create(Class<?> clazz) {
        return factory.newInstance(clazz, (JsonObject) null, (Resolver) null);
    }

    @Test
    public void createsArrayDequeForDeque() {
        Object result = create(Deque.class);
        assertTrue("Result should be an ArrayDeque", result instanceof ArrayDeque);
        // verify it is empty initially
        assertTrue(((ArrayDeque<?>) result).isEmpty());
    }

    @Test
    public void createsLinkedListForQueueWhenNotDeque() {
        // Queue is a super‑interface of Deque, but we pass the Queue interface directly.
        // The Deque check will be false, so we expect a LinkedList.
        Object result = create(Queue.class);
        assertTrue("Result should be a LinkedList", result instanceof LinkedList);
        assertTrue(((LinkedList<?>) result).isEmpty());
    }

    @Test
    public void createsArrayListForList() {
        Object result = create(List.class);
        assertTrue("Result should be an ArrayList", result instanceof ArrayList);
        assertTrue(((ArrayList<?>) result).isEmpty());
    }

    @Test
    public void createsTreeSetForNavigableSet() {
        Object result = create(NavigableSet.class);
        assertTrue("Result should be a TreeSet", result instanceof TreeSet);
        assertTrue(((TreeSet<?>) result).isEmpty());
    }

    @Test
    public void createsTreeSetForSortedSetWhenNotNavigableSet() {
        // Pass the SortedSet interface directly; NavigableSet check is false,
        // SortedSet check should succeed and produce a TreeSet.
        Object result = create(SortedSet.class);
        assertTrue("Result should be a TreeSet", result instanceof TreeSet);
        assertTrue(((TreeSet<?>) result).isEmpty());
    }

    @Test
    public void createsLinkedHashSetForSetWhenNotSortedSet() {
        // The Set interface does not extend SortedSet, so we expect a LinkedHashSet.
        Object result = create(Set.class);
        assertTrue("Result should be a LinkedHashSet", result instanceof LinkedHashSet);
        assertTrue(((LinkedHashSet<?>) result).isEmpty());
    }

    @Test
    public void createsArrayListForCollectionWhenNotSet() {
        // Collection is the most generic; we expect an ArrayList.
        Object result = create(Collection.class);
        assertTrue("Result should be an ArrayList", result instanceof ArrayList);
        assertTrue(((ArrayList<?>) result).isEmpty());
    }

    @Test
    public void throwsExceptionForUnsupportedClass() {
        try {
            factory.newInstance(String.class, (JsonObject) null, (Resolver) null);
            fail("Expected JsonIoException for unsupported class");
        } catch (JsonIoException e) {
            assertTrue(e.getMessage().contains("CollectionFactory handed Class for which it was not expecting"));
            assertTrue(e.getMessage().contains(String.class.getName()));
        }
    }

    @Test(expected = NullPointerException.class)
    public void nullClassThrowsNullPointerException() {
        // The implementation does not guard against null, so a NPE is expected.
        factory.newInstance(null, (JsonObject) null, (Resolver) null);
    }

    @Test
    public void concreteImplementationPreference() {
        // ArrayDeque implements Deque, Queue and Collection.
        // Because Deque is checked first, we must receive an ArrayDeque, not a LinkedList.
        Object result = create(ArrayDeque.class);
        assertTrue("Result should be an ArrayDeque (Deque takes precedence)", result instanceof ArrayDeque);
    }

    @Test
    public void queueImplementationWhenConcreteClassImplementsQueueOnly() {
        // LinkedList implements List, Deque, Queue. Since List is checked before Queue,
        // passing the concrete class LinkedList.class should give an ArrayList (List branch).
        Object result = create(LinkedList.class);
        assertTrue("Result should be an ArrayList because List branch is earlier than Queue", result instanceof ArrayList);
    }

    @Test
    public void setImplementationWhenConcreteClassImplementsSet() {
        // HashSet implements Set and Collection. The Set branch precedes Collection.
        Object result = create(HashSet.class);
        assertTrue("Result should be a LinkedHashSet because Set branch is earlier than Collection", result instanceof LinkedHashSet);
    }
}
