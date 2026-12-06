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
     * Helper that calls the factory with null JsonObject and Resolver because the
     * implementation does not use them.
     */
    private Object createInstance(Class<?> clazz) {
        return factory.newInstance(clazz, null, null);
    }

    // -----------------------------------------------------------------------
    // Basic happy‑path tests – one for each branch in the `newInstance` method
    // -----------------------------------------------------------------------

    @Test
    public void testNewInstanceDequeReturnsArrayDeque() {
        Object result = createInstance(Deque.class);
        assertTrue("Result should be an ArrayDeque", result instanceof ArrayDeque);
        assertTrue("ArrayDeque should be empty", ((ArrayDeque<?>) result).isEmpty());
    }

    @Test
    public void testNewInstanceQueueReturnsLinkedList() {
        // Queue is a super‑interface of Deque, but Deque branch is checked first.
        // Use a concrete Queue implementation that does NOT implement Deque.
        Object result = createInstance(Queue.class);
        assertTrue("Result should be a LinkedList", result instanceof LinkedList);
        assertTrue("LinkedList should be empty", ((LinkedList<?>) result).isEmpty());
    }

    @Test
    public void testNewInstanceListReturnsArrayList() {
        Object result = createInstance(List.class);
        assertTrue("Result should be an ArrayList", result instanceof ArrayList);
        assertTrue("ArrayList should be empty", ((ArrayList<?>) result).isEmpty());
    }

    @Test
    public void testNewInstanceNavigableSetReturnsTreeSet() {
        Object result = createInstance(NavigableSet.class);
        assertTrue("Result should be a TreeSet", result instanceof TreeSet);
        assertTrue("TreeSet should be empty", ((TreeSet<?>) result).isEmpty());
    }

    @Test
    public void testNewInstanceSortedSetReturnsTreeSet() {
        // Use a SortedSet that is NOT a NavigableSet (e.g., an anonymous class)
        SortedSet<Integer> customSortedSet = new SortedSet<Integer>() {
            private final TreeSet<Integer> delegate = new TreeSet<>();

            public Comparator<? super Integer> comparator() { return delegate.comparator(); }
            public SortedSet<Integer> subSet(Integer fromElement, Integer toElement) { return delegate.subSet(fromElement, toElement); }
            public SortedSet<Integer> headSet(Integer toElement) { return delegate.headSet(toElement); }
            public SortedSet<Integer> tailSet(Integer fromElement) { return delegate.tailSet(fromElement); }
            public Integer first() { return delegate.first(); }
            public Integer last() { return delegate.last(); }
            public int size() { return delegate.size(); }
            public boolean isEmpty() { return delegate.isEmpty(); }
            public boolean contains(Object o) { return delegate.contains(o); }
            public Iterator<Integer> iterator() { return delegate.iterator(); }
            public Object[] toArray() { return delegate.toArray(); }
            public <T> T[] toArray(T[] a) { return delegate.toArray(a); }
            public boolean add(Integer integer) { return delegate.add(integer); }
            public boolean remove(Object o) { return delegate.remove(o); }
            public boolean containsAll(Collection<?> c) { return delegate.containsAll(c); }
            public boolean addAll(Collection<? extends Integer> c) { return delegate.addAll(c); }
            public boolean retainAll(Collection<?> c) { return delegate.retainAll(c); }
            public boolean removeAll(Collection<?> c) { return delegate.removeAll(c); }
            public void clear() { delegate.clear(); }
        };
        Object result = factory.newInstance(customSortedSet.getClass(), null, null);
        assertTrue("Result should be a TreeSet", result instanceof TreeSet);
        assertTrue("TreeSet should be empty", ((TreeSet<?>) result).isEmpty());
    }

    @Test
    public void testNewInstanceSetReturnsLinkedHashSet() {
        Object result = createInstance(Set.class);
        assertTrue("Result should be a LinkedHashSet", result instanceof LinkedHashSet);
        assertTrue("LinkedHashSet should be empty", ((LinkedHashSet<?>) result).isEmpty());
    }

    @Test
    public void testNewInstanceCollectionReturnsArrayList() {
        // Use a concrete class that implements Collection but none of the more specific interfaces
        class SimpleCollection<E> implements Collection<E> {
            private final List<E> list = new ArrayList<>();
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
        Object result = factory.newInstance(SimpleCollection.class, null, null);
        assertTrue("Result should be an ArrayList", result instanceof ArrayList);
        assertTrue("ArrayList should be empty", ((ArrayList<?>) result).isEmpty());
    }

    // -----------------------------------------------------------------------
    // Edge‑case and exception tests
    // -----------------------------------------------------------------------

    @Test
    public void testNewInstanceWithNonCollectionClassThrowsJsonIoException() {
        try {
            factory.newInstance(String.class, null, null);
            fail("Expected JsonIoException for non‑collection class");
        } catch (JsonIoException e) {
            assertTrue("Exception message should contain the class name",
                    e.getMessage().contains("java.lang.String"));
        }
    }

    @Test
    public void testNewInstanceWithNullClassThrowsNullPointerException() {
        try {
            factory.newInstance(null, null, null);
            fail("Expected NullPointerException when class argument is null");
        } catch (NullPointerException expected) {
            // Expected outcome
        }
    }

    @Test
    public void testNewInstanceWithPrimitiveClassThrowsJsonIoException() {
        try {
            factory.newInstance(int.class, null, null);
            fail("Expected JsonIoException for primitive class");
        } catch (JsonIoException e) {
            assertTrue(e.getMessage().contains("int"));
        }
    }

    @Test
    public void testPrecedenceDequeOverQueue() {
        // A class that implements both Deque and Queue (ArrayDeque does)
        Object result = createInstance(ArrayDeque.class);
        assertTrue("ArrayDeque should be returned for a Deque type", result instanceof ArrayDeque);
    }

    @Test
    public void testPrecedenceNavigableSetOverSortedSet() {
        // TreeSet implements NavigableSet which extends SortedSet
        Object result = createInstance(TreeSet.class);
        assertTrue("TreeSet should be returned for a NavigableSet type", result instanceof TreeSet);
    }

    @Test
    public void testResolverAndJsonObjectParametersAreIgnored() {
        // Use dummy implementations that would throw if accessed
        JsonObject dummyJson = new JsonObject() {
            @Override public String toString() { throw new UnsupportedOperationException(); }
            @Override public boolean isMap() { throw new UnsupportedOperationException(); }
            @Override public boolean isCollection() { throw new UnsupportedOperationException(); }
            @Override public boolean isArray() { throw new UnsupportedOperationException(); }
            @Override public Object[] getItems() { throw new UnsupportedOperationException(); }
            @Override public void setItems(Object[] array) { throw new UnsupportedOperationException(); }
            @Override public Object[] getKeys() { throw new UnsupportedOperationException(); }
            @Override public int size() { throw new UnsupportedOperationException(); }
            @Override public int getLength() { throw new UnsupportedOperationException(); }
            @Override public void setValue(Object o) { throw new UnsupportedOperationException(); }
            @Override public Object getValue() { throw new UnsupportedOperationException(); }
            @Override public boolean hasValue() { throw new UnsupportedOperationException(); }
            @Override public boolean isEmpty() { throw new UnsupportedOperationException(); }
            @Override public Object remove(Object key) { throw new UnsupportedOperationException(); }
            @Override public Object put(Object key, Object value) { throw new UnsupportedOperationException(); }
            @Override public void putAll(Map<?, ?> map) { throw new UnsupportedOperationException(); }
            @Override public void clear() { throw new UnsupportedOperationException(); }
            @Override public boolean containsKey(Object key) { throw new UnsupportedOperationException(); }
            @Override public boolean containsValue(Object value) { throw new UnsupportedOperationException(); }
            @Override public Object get(Object key) { throw new UnsupportedOperationException(); }
            @Override public Set<Object> keySet() { throw new UnsupportedOperationException(); }
            @Override public Collection<Object> values() { throw new UnsupportedOperationException(); }
            @Override public Set<Entry<Object, Object>> entrySet() { throw new UnsupportedOperationException(); }
        };

        Resolver dummyResolver = new Resolver(null, null, null) {
            @Override public void traverseFields(JsonObject jsonObj) { throw new UnsupportedOperationException(); }
            @Override protected Object readWithFactoryIfExists(Object o, java.lang.reflect.Type compType) { throw new UnsupportedOperationException(); }
            @Override protected void traverseCollection(JsonObject jsonObj) { throw new UnsupportedOperationException(); }
            @Override protected void traverseArray(JsonObject jsonObj) { throw new UnsupportedOperationException(); }
            @Override protected void traverseMap(JsonObject jsonObj) { throw new UnsupportedOperationException(); }
            @Override protected Object resolveArray(java.lang.reflect.Type suggestedType, List<Object> list) { throw new UnsupportedOperationException(); }
        };

        // The method should succeed despite the dummy objects throwing if used.
        Object result = factory.newInstance(List.class, dummyJson, dummyResolver);
        assertTrue(result instanceof ArrayList);
    }
}
