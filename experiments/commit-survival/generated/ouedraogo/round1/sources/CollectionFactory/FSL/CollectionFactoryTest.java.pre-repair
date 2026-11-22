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
     * Helper that invokes the factory with {@code null} for the JsonObject
     * and Resolver arguments because the implementation does not use them.
     */
    private Object create(Class<?> clazz) {
        return factory.newInstance(clazz, null, null);
    }

    @Test
    public void createsArrayDequeForDeque() {
        Object result = create(Deque.class);
        assertTrue("Result should be an ArrayDeque", result instanceof ArrayDeque);
        assertEquals(ArrayDeque.class, result.getClass());
    }

    @Test
    public void createsArrayDequeWhenConcreteDequeIsRequested() {
        // ArrayDeque implements Deque, Queue and Collection.
        // Deque check is first, so we must get a new ArrayDeque, not a LinkedList.
        Object result = create(ArrayDeque.class);
        assertTrue(result instanceof ArrayDeque);
        assertEquals(ArrayDeque.class, result.getClass());
    }

    @Test
    public void createsLinkedListForQueueWhenNotDeque() {
        // LinkedList implements Queue but also Deque.
        // Because Deque is checked first, we must test a Queue implementation
        // that does NOT implement Deque. PriorityQueue fits this.
        Object result = create(PriorityQueue.class);
        assertTrue(result instanceof LinkedList);
        assertEquals(LinkedList.class, result.getClass());
    }

    @Test
    public void createsArrayListForList() {
        Object result = create(List.class);
        assertTrue(result instanceof ArrayList);
        assertEquals(ArrayList.class, result.getClass());

        // Concrete List implementation (e.g., LinkedList) also matches List branch
        Object result2 = create(LinkedList.class);
        assertTrue(result2 instanceof ArrayList);
        assertEquals(ArrayList.class, result2.getClass());
    }

    @Test
    public void createsTreeSetForNavigableSet() {
        Object result = create(NavigableSet.class);
        assertTrue(result instanceof TreeSet);
        assertEquals(TreeSet.class, result.getClass());

        // TreeSet implements both NavigableSet and SortedSet;
        // NavigableSet is checked first.
        Object result2 = create(TreeSet.class);
        assertTrue(result2 instanceof TreeSet);
        assertEquals(TreeSet.class, result2.getClass());
    }

    @Test
    public void createsTreeSetForSortedSetWhenNotNavigableSet() {
        // SortedSet implementation that does NOT implement NavigableSet:
        // java.util.concurrent.ConcurrentSkipListSet implements NavigableSet, so we need another.
        // java.util.TreeSet already implements NavigableSet, so we use a custom minimal class.
        class SimpleSortedSet<E> extends AbstractSet<E> implements SortedSet<E> {
            private final TreeSet<E> delegate = new TreeSet<>();

            @Override public Comparator<? super E> comparator() { return delegate.comparator(); }
            @Override public SortedSet<E> subSet(E fromElement, E toElement) { return delegate.subSet(fromElement, toElement); }
            @Override public SortedSet<E> headSet(E toElement) { return delegate.headSet(toElement); }
            @Override public SortedSet<E> tailSet(E fromElement) { return delegate.tailSet(fromElement); }
            @Override public E first() { return delegate.first(); }
            @Override public E last() { return delegate.last(); }
            @Override public int size() { return delegate.size(); }
            @Override public Iterator<E> iterator() { return delegate.iterator(); }
            @Override public boolean add(E e) { return delegate.add(e); }
        }

        Object result = create(SimpleSortedSet.class);
        assertTrue(result instanceof TreeSet);
        assertEquals(TreeSet.class, result.getClass());
    }

    @Test
    public void createsLinkedHashSetForSetWhenNotSortedSet() {
        // HashSet implements Set but not SortedSet.
        Object result = create(HashSet.class);
        assertTrue(result instanceof LinkedHashSet);
        assertEquals(LinkedHashSet.class, result.getClass());

        // Direct Set.class request also falls through to this branch.
        Object result2 = create(Set.class);
        assertTrue(result2 instanceof LinkedHashSet);
        assertEquals(LinkedHashSet.class, result2.getClass());
    }

    @Test
    public void createsArrayListForCollectionWhenNotSetOrListOrQueueOrDeque() {
        // Collection.class itself triggers the final collection branch.
        Object result = create(Collection.class);
        assertTrue(result instanceof ArrayList);
        assertEquals(ArrayList.class, result.getClass());

        // Custom collection that implements only Collection (no other sub‑interfaces).
        class SimpleCollection<E> implements Collection<E> {
            private final List<E> delegate = new ArrayList<>();
            @Override public int size() { return delegate.size(); }
            @Override public boolean isEmpty() { return delegate.isEmpty(); }
            @Override public boolean contains(Object o) { return delegate.contains(o); }
            @Override public Iterator<E> iterator() { return delegate.iterator(); }
            @Override public Object[] toArray() { return delegate.toArray(); }
            @Override public <T> T[] toArray(T[] a) { return delegate.toArray(a); }
            @Override public boolean add(E e) { return delegate.add(e); }
            @Override public boolean remove(Object o) { return delegate.remove(o); }
            @Override public boolean containsAll(Collection<?> c) { return delegate.containsAll(c); }
            @Override public boolean addAll(Collection<? extends E> c) { return delegate.addAll(c); }
            @Override public boolean removeAll(Collection<?> c) { return delegate.removeAll(c); }
            @Override public boolean retainAll(Collection<?> c) { return delegate.retainAll(c); }
            @Override public void clear() { delegate.clear(); }
        }

        Object result2 = create(SimpleCollection.class);
        assertTrue(result2 instanceof ArrayList);
        assertEquals(ArrayList.class, result2.getClass());
    }

    @Test
    public void throwsExceptionForNonCollectionTypes() {
        try {
            create(String.class);
            fail("Expected JsonIoException for non‑collection class");
        } catch (JsonIoException ex) {
            assertTrue(ex.getMessage().contains("CollectionFactory handed Class for which it was not expecting"));
            assertTrue(ex.getMessage().contains("java.lang.String"));
        }

        try {
            create(Integer.class);
            fail("Expected JsonIoException for non‑collection class");
        } catch (JsonIoException ex) {
            // message already verified above; just ensure exception type
        }
    }

    @Test
    public void nullClassThrowsNullPointerException() {
        try {
            create(null);
            fail("Expected NullPointerException when passing null class");
        } catch (NullPointerException ignored) {
            // The implementation will NPE when trying to evaluate isAssignableFrom on a null reference.
        }
    }
}
