package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class CollectionFactoryTest {

    private final CollectionFactory factory = new CollectionFactory();

    // Helper that calls newInstance with null JsonObject and Resolver (they are not used)
    private Object create(Class<?> clazz) {
        return factory.newInstance(clazz, null, null);
    }

    @Test
    public void createsArrayDequeForDeque() {
        Object result = create(Deque.class);
        assertTrue("Result should be an ArrayDeque", result instanceof ArrayDeque);
        // also ensure it is assignable to Deque
        assertTrue("Result should be assignable to Deque", result instanceof Deque);
        assertEquals(0, ((Collection<?>) result).size());
    }

    @Test
    public void createsArrayDequeForDequeSubclass() {
        // LinkedList implements Deque, Queue, List, etc. The first branch is Deque → ArrayDeque
        Object result = create(LinkedList.class);
        assertTrue(result instanceof ArrayDeque);
        assertTrue(result instanceof Deque);
    }

    @Test
    public void createsLinkedListForQueueWhenNotDeque() {
        // Use a Queue implementation that does NOT implement Deque, e.g., java.util.concurrent.ArrayBlockingQueue
        // Since we must stay within standard JDK, we'll use a custom anonymous class.
        class SimpleQueue<E> implements Queue<E> {
            private final LinkedList<E> list = new LinkedList<>();
            public boolean add(E e) { return list.add(e); }
            public boolean offer(E e) { return list.offer(e); }
            public E remove() { return list.remove(); }
            public E poll() { return list.poll(); }
            public E element() { return list.element(); }
            public E peek() { return list.peek(); }
            public int size() { return list.size(); }
            public boolean isEmpty() { return list.isEmpty(); }
            public boolean contains(Object o) { return list.contains(o); }
            public Iterator<E> iterator() { return list.iterator(); }
            public Object[] toArray() { return list.toArray(); }
            public <T> T[] toArray(T[] a) { return list.toArray(a); }
            public boolean remove(Object o) { return list.remove(o); }
            public boolean containsAll(Collection<?> c) { return list.containsAll(c); }
            public boolean addAll(Collection<? extends E> c) { return list.addAll(c); }
            public boolean removeAll(Collection<?> c) { return list.removeAll(c); }
            public boolean retainAll(Collection<?> c) { return list.retainAll(c); }
            public void clear() { list.clear(); }
        }
        Object result = create(SimpleQueue.class);
        assertTrue(result instanceof LinkedList);
        assertTrue(result instanceof Queue);
        assertFalse(result instanceof Deque);
    }

    @Test
    public void createsArrayListForListWhenNotDequeOrQueue() {
        Object result = create(List.class);
        assertTrue(result instanceof ArrayList);
        assertTrue(result instanceof List);
        assertFalse(result instanceof Deque);
        assertFalse(result instanceof Queue);
    }

    @Test
    public void createsArrayListForListSubclassWhenNotMatchedEarlier() {
        // ArrayList implements List but not Deque or Queue
        Object result = create(ArrayList.class);
        assertTrue(result instanceof ArrayList);
    }

    @Test
    public void createsTreeSetForNavigableSet() {
        Object result = create(NavigableSet.class);
        assertTrue(result instanceof TreeSet);
        assertTrue(result instanceof NavigableSet);
        assertTrue(result instanceof SortedSet);
        assertTrue(result instanceof Set);
        assertTrue(result instanceof Collection);
    }

    @Test
    public void createsTreeSetForSortedSetWhenNotNavigableSet() {
        // Use a SortedSet implementation that does not implement NavigableSet, e.g., java.util.TreeSet does implement NavigableSet,
        // so we need a custom one. We'll create a simple anonymous class.
        class SimpleSortedSet<E> implements SortedSet<E> {
            private final TreeSet<E> delegate = new TreeSet<>();
            public Comparator<? super E> comparator() { return delegate.comparator(); }
            public SortedSet<E> subSet(E fromElement, E toElement) { return delegate.subSet(fromElement, toElement); }
            public SortedSet<E> headSet(E toElement) { return delegate.headSet(toElement); }
            public SortedSet<E> tailSet(E fromElement) { return delegate.tailSet(fromElement); }
            public E first() { return delegate.first(); }
            public E last() { return delegate.last(); }
            public int size() { return delegate.size(); }
            public boolean isEmpty() { return delegate.isEmpty(); }
            public boolean contains(Object o) { return delegate.contains(o); }
            public Iterator<E> iterator() { return delegate.iterator(); }
            public Object[] toArray() { return delegate.toArray(); }
            public <T> T[] toArray(T[] a) { return delegate.toArray(a); }
            public boolean add(E e) { return delegate.add(e); }
            public boolean remove(Object o) { return delegate.remove(o); }
            public boolean containsAll(Collection<?> c) { return delegate.containsAll(c); }
            public boolean addAll(Collection<? extends E> c) { return delegate.addAll(c); }
            public boolean retainAll(Collection<?> c) { return delegate.retainAll(c); }
            public boolean removeAll(Collection<?> c) { return delegate.removeAll(c); }
            public void clear() { delegate.clear(); }
        }
        Object result = create(SimpleSortedSet.class);
        assertTrue(result instanceof TreeSet);
        assertTrue(result instanceof SortedSet);
        assertFalse(result instanceof NavigableSet);
    }

    @Test
    public void createsLinkedHashSetForSetWhenNotEarlierMatches() {
        Object result = create(Set.class);
        assertTrue(result instanceof LinkedHashSet);
        assertTrue(result instanceof Set);
        assertFalse(result instanceof SortedSet);
        assertFalse(result instanceof NavigableSet);
    }

    @Test
    public void createsLinkedHashSetForSetSubclassWhenNotEarlierMatches() {
        // HashSet implements Set but not SortedSet/NavigableSet
        Object result = create(HashSet.class);
        assertTrue(result instanceof LinkedHashSet);
    }

    @Test
    public void createsArrayListForCollectionWhenNoMoreSpecific() {
        Object result = create(Collection.class);
        assertTrue(result instanceof ArrayList);
        assertTrue(result instanceof Collection);
    }

    @Test
    public void createsArrayListForCollectionSubclassWhenNoMoreSpecific() {
        // Use a custom collection that implements Collection only
        class SimpleCollection<E> implements Collection<E> {
            private final ArrayList<E> list = new ArrayList<>();
            public int size() { return list.size(); }
            public boolean isEmpty() { return list.isEmpty(); }
            public boolean contains(Object o) { return list.contains(o); }
            public Iterator<E> iterator() { return list.iterator(); }
            public Object[] toArray() { return list.toArray(); }
            public <T> T[] toArray(T[] a) { return list.toArray(a); }
            public boolean add(E e) { return list.add(e); }
            public boolean remove(Object o) { return list.remove(o); }
            public boolean containsAll(Collection<?> c) { return list.containsAll(c); }
            public boolean addAll(Collection<? extends E> c) { return list.addAll(c); }
            public boolean removeAll(Collection<?> c) { return list.removeAll(c); }
            public boolean retainAll(Collection<?> c) { return list.retainAll(c); }
            public void clear() { list.clear(); }
        }
        Object result = create(SimpleCollection.class);
        assertTrue(result instanceof ArrayList);
    }

    @Test(expected = JsonIoException.class)
    public void throwsExceptionForNonCollectionClass() {
        factory.newInstance(String.class, null, null);
    }

    @Test
    public void exceptionMessageContainsClassName() {
        try {
            factory.newInstance(Integer.class, null, null);
            fail("Expected JsonIoException");
        } catch (JsonIoException ex) {
            assertThat(ex.getMessage(), Matchers.containsString(Integer.class.getName()));
        }
    }
}
