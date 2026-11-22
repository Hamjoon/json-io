package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.Set;
import java.util.Collection;
import java.util.NavigableSet;

import static org.junit.Assert.*;

public class CollectionFactoryTest {

    private final CollectionFactory factory = new CollectionFactory();

    /**
     * Helper that calls the factory with null JsonObject and Resolver
     * (they are not used by the implementation).
     */
    private Object create(Class<?> clazz) {
        return factory.newInstance(clazz, null, null);
    }

    @Test
    public void testDequeCreatesArrayDeque() {
        Object result = create(Deque.class);
        assertTrue("Result should be an ArrayDeque", result instanceof ArrayDeque);
    }

    @Test
    public void testQueueCreatesLinkedListWhenNotDeque() {
        // PriorityQueue implements Queue but NOT Deque
        Object result = create(PriorityQueue.class);
        assertTrue("Result should be a LinkedList", result instanceof LinkedList);
    }

    @Test
    public void testListCreatesArrayList() {
        Object result = create(List.class);
        assertTrue("Result should be an ArrayList", result instanceof ArrayList);
    }

    @Test
    public void testNavigableSetCreatesTreeSet() {
        Object result = create(NavigableSet.class);
        assertTrue("Result should be a TreeSet", result instanceof TreeSet);
    }

    @Test
    public void testSortedSetCreatesTreeSetWhenNotNavigable() {
        // SortedSet interface (not NavigableSet) should hit the SortedSet branch
        Object result = create(SortedSet.class);
        assertTrue("Result should be a TreeSet", result instanceof TreeSet);
    }

    @Test
    public void testSetCreatesLinkedHashSet() {
        Object result = create(Set.class);
        assertTrue("Result should be a LinkedHashSet", result instanceof LinkedHashSet);
    }

    @Test
    public void testCollectionCreatesArrayList() {
        Object result = create(Collection.class);
        assertTrue("Result should be an ArrayList", result instanceof ArrayList);
    }

    @Test
    public void testExceptionWhenClassNotACollection() {
        try {
            create(String.class);
            fail("Expected JsonIoException for non‑collection class");
        } catch (JsonIoException ex) {
            assertTrue(ex.getMessage().contains("CollectionFactory handed Class for which it was not expecting"));
            assertTrue(ex.getMessage().contains(String.class.getName()));
        }
    }

    @Test
    public void testAllBranchesWithConcreteClasses() {
        // Deque branch – concrete class that implements Deque
        assertTrue(create(ArrayDeque.class) instanceof ArrayDeque);

        // Queue branch – concrete class that implements Queue but not Deque
        assertTrue(create(PriorityQueue.class) instanceof LinkedList);

        // List branch – concrete class that implements List
        assertTrue(create(ArrayList.class) instanceof ArrayList);

        // NavigableSet branch – concrete class that implements NavigableSet
        assertTrue(create(TreeSet.class) instanceof TreeSet);

        // SortedSet branch – use the interface directly (NavigableSet already matched)
        assertTrue(create(SortedSet.class) instanceof TreeSet);

        // Set branch – concrete class implementing Set only
        assertTrue(create(LinkedHashSet.class) instanceof LinkedHashSet);

        // Collection branch – concrete class implementing Collection only
        assertTrue(create(LinkedList.class) instanceof ArrayList);
    }
}
