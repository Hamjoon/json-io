package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.util.*;

import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link CollectionFactory}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public method signatures (only {@code newInstance} is public).</li>
 *   <li>Normal behaviour for each collection type the factory knows about.</li>
 *   <li>Precedence rules when a concrete class implements several of the recognised interfaces.</li>
 *   <li>Edge‑cases such as unknown types, {@code null} arguments and the generated exception message.</li>
 * </ul>
 */
public class CollectionFactoryTest {

    /** -----------------------------------------------------------------------
     *  Helper – a minimal concrete Resolver so we can pass a non‑null instance to
     *  {@link CollectionFactory#newInstance(Class, JsonObject, Resolver)}.
     *  The factory never uses the resolver, therefore the stub can leave all
     *  abstract methods empty.
     *  ----------------------------------------------------------------------- */
    private static class StubResolver extends Resolver {
        StubResolver() {
            super(null, null, null);   // all constructor arguments are optional for the stub
        }

        @Override public void traverseFields(JsonObject jsonObj) { }
        @Override protected Object readWithFactoryIfExists(Object o, java.lang.reflect.Type compType) { return null; }
        @Override protected void traverseCollection(JsonObject jsonObj) { }
        @Override protected void traverseArray(JsonObject jsonObj) { }
        @Override protected void traverseMap(JsonObject jsonObj) { }
        @Override protected Object resolveArray(java.lang.reflect.Type suggestedType, List<Object> list) { return null; }
    }

    private final CollectionFactory factory = new CollectionFactory();
    private final Resolver resolver = new StubResolver();

    /** -----------------------------------------------------------------------
     *  PUBLIC METHOD LIST (extracted from the source)
     *
     *  1. {@code Object newInstance(Class<?> c, JsonObject jObj, Resolver resolver)}
     *
     *  No other public methods are declared in this class.
     *  ----------------------------------------------------------------------- */

    /** ----------------------------- BASIC FUNCTIONAL TESTS ----------------------------- */

    @Test
    public void newInstance_returnsArrayDeque_forDequeTypes() {
        Object result = factory.newInstance(ArrayDeque.class, null, resolver);
        assertThat(result, instanceOf(ArrayDeque.class));
    }

    @Test
    public void newInstance_returnsLinkedList_forQueueWhenNotDeque() {
        // PriorityQueue implements Queue but NOT Deque → second branch
        Object result = factory.newInstance(PriorityQueue.class, null, resolver);
        assertThat(result, instanceOf(LinkedList.class));
    }

    @Test
    public void newInstance_returnsArrayList_forListWhenNotDequeOrQueue() {
        // ArrayList implements List only → third branch
        Object result = factory.newInstance(ArrayList.class, null, resolver);
        assertThat(result, instanceOf(ArrayList.class));
    }

    @Test
    public void newInstance_returnsArrayList_forListInterface() {
        // Directly passing the interface type
        Object result = factory.newInstance(List.class, null, resolver);
        assertThat(result, instanceOf(ArrayList.class));
    }

    @Test
    public void newInstance_returnsTreeSet_forNavigableSet() {
        // TreeSet implements NavigableSet → fourth branch
        Object result = factory.newInstance(TreeSet.class, null, resolver);
        assertThat(result, instanceOf(TreeSet.class));
    }

    @Test
    public void newInstance_returnsTreeSet_forSortedSetWhenNotNavigableSet() {
        // Collections.emptySortedSet() returns a SortedSet that does NOT implement NavigableSet
        SortedSet<Integer> emptySorted = Collections.emptySortedSet();
        Object result = factory.newInstance(emptySorted.getClass(), null, resolver);
        assertThat(result, instanceOf(TreeSet.class));
    }

    @Test
    public void newInstance_returnsLinkedHashSet_forSetWhenNotSorted() {
        // HashSet implements Set only → sixth branch
        Object result = factory.newInstance(HashSet.class, null, resolver);
        assertThat(result, instanceOf(LinkedHashSet.class));
    }

    @Test
    public void newInstance_returnsArrayList_forCollectionFallback() {
        // LinkedHashSet also implements Set, so we test a class that only implements Collection:
        Object result = factory.newInstance(Vector.class, null, resolver);
        assertThat(result, instanceOf(ArrayList.class));
    }

    /** --------------------------- PRECEDENCE / EDGE CASES --------------------------- */

    @Test
    public void newInstance_dequePrecedenceOverQueueAndList() {
        // LinkedList implements Deque, Queue and List.
        // Because Deque is checked first, the factory must return an ArrayDeque.
        Object result = factory.newInstance(LinkedList.class, null, resolver);
        assertThat(result, instanceOf(ArrayDeque.class));
    }

    @Test
    public void newInstance_sortedSetPrecedenceOverSet() {
        // TreeSet implements SortedSet, Set and NavigableSet.
        // NavigableSet is checked earlier, but we also verify that a pure SortedSet
        // (not NavigableSet) still ends up as a TreeSet.
        SortedSet<Integer> emptySorted = Collections.emptySortedSet();
        Object result = factory.newInstance(emptySorted.getClass(), null, resolver);
        assertThat(result, instanceOf(TreeSet.class));
    }

    /** -------------------------- EXCEPTION / INVALID INPUT -------------------------- */

    @Test(expected = JsonIoException.class)
    public void newInstance_throwsJsonIoException_forNonCollectionClass() {
        factory.newInstance(String.class, null, resolver);
    }

    @Test
    public void exceptionMessage_containsProblematicClassName() {
        try {
            factory.newInstance(String.class, null, resolver);
            fail("Expected JsonIoException");
        } catch (JsonIoException ex) {
            assertThat(ex.getMessage(), containsString("java.lang.String"));
        }
    }

    @Test(expected = NullPointerException.class)
    public void newInstance_throwsNPE_whenClassArgumentIsNull() {
        // The method immediately calls Class.isAssignableFrom, which throws NPE for a null argument.
        factory.newInstance(null, null, resolver);
    }
}
