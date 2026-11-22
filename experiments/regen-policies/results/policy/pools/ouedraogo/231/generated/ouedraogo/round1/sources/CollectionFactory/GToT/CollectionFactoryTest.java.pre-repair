package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class CollectionFactoryTest {

    private final CollectionFactory factory = new CollectionFactory();

    /*** Helper stub implementations ***/

    // Minimal stub for JsonObject – only needed to satisfy the method signature.
    private static class StubJsonObject extends JsonObject {
        // All abstract methods are already implemented in JsonObject; we just provide a no‑arg constructor.
        public StubJsonObject() { super(); }
    }

    // Minimal stub for Resolver – we only need to be able to instantiate it.
    private static class StubResolver extends Resolver {
        public StubResolver() {
            super(null, null, null);
        }

        @Override
        public void traverseFields(JsonObject jsonObj) { /* no‑op */ }

        @Override
        protected Object readWithFactoryIfExists(Object o, java.lang.reflect.Type compType) { return null; }

        @Override
        protected void traverseCollection(JsonObject jsonObj) { /* no‑op */ }

        @Override
        protected void traverseArray(JsonObject jsonObj) { /* no‑op */ }

        @Override
        protected void traverseMap(JsonObject jsonObj) { /* no‑op */ }

        @Override
        protected Object resolveArray(java.lang.reflect.Type suggestedType, List<Object> list) { return null; }
    }

    // A custom collection that implements Collection directly (no List/Set/Queue sub‑interfaces).
    private static class MyCollection implements Collection<Object> {
        private final List<Object> delegate = new ArrayList<>();

        @Override public int size() { return delegate.size(); }
        @Override public boolean isEmpty() { return delegate.isEmpty(); }
        @Override public boolean contains(Object o) { return delegate.contains(o); }
        @Override public Iterator<Object> iterator() { return delegate.iterator(); }
        @Override public Object[] toArray() { return delegate.toArray(); }
        @Override public <T> T[] toArray(T[] a) { return delegate.toArray(a); }
        @Override public boolean add(Object o) { return delegate.add(o); }
        @Override public boolean remove(Object o) { return delegate.remove(o); }
        @Override public boolean containsAll(Collection<?> c) { return delegate.containsAll(c); }
        @Override public boolean addAll(Collection<? extends Object> c) { return delegate.addAll(c); }
        @Override public boolean removeAll(Collection<?> c) { return delegate.removeAll(c); }
        @Override public boolean retainAll(Collection<?> c) { return delegate.retainAll(c); }
        @Override public void clear() { delegate.clear(); }
    }

    private final JsonObject dummyJson = new StubJsonObject();
    private final Resolver dummyResolver = new StubResolver();

    /*** Basic functionality tests – one per branch ***/

    @Test
    public void testNewInstance_Deque() {
        Object result = factory.newInstance(Deque.class, dummyJson, dummyResolver);
        assertTrue("Result should be an ArrayDeque", result instanceof ArrayDeque);
    }

    @Test
    public void testNewInstance_Queue() {
        // Queue (but not Deque) – LinkedList is the expected concrete type.
        Object result = factory.newInstance(Queue.class, dummyJson, dummyResolver);
        assertTrue("Result should be a LinkedList", result instanceof LinkedList);
    }

    @Test
    public void testNewInstance_List() {
        Object result = factory.newInstance(List.class, dummyJson, dummyResolver);
        assertTrue("Result should be an ArrayList", result instanceof ArrayList);
    }

    @Test
    public void testNewInstance_NavigableSet() {
        Object result = factory.newInstance(NavigableSet.class, dummyJson, dummyResolver);
        assertTrue("Result should be a TreeSet", result instanceof TreeSet);
    }

    @Test
    public void testNewInstance_SortedSet() {
        // SortedSet that is not NavigableSet – TreeSet is still the concrete class.
        Object result = factory.newInstance(SortedSet.class, dummyJson, dummyResolver);
        assertTrue("Result should be a TreeSet", result instanceof TreeSet);
    }

    @Test
    public void testNewInstance_Set() {
        Object result = factory.newInstance(Set.class, dummyJson, dummyResolver);
        assertTrue("Result should be a LinkedHashSet", result instanceof LinkedHashSet);
    }

    @Test
    public void testNewInstance_CollectionFallback() {
        // Our custom collection implements Collection directly and none of the more specific interfaces.
        Object result = factory.newInstance(MyCollection.class, dummyJson, dummyResolver);
        assertTrue("Result should be an ArrayList (fallback for generic Collection)", result instanceof ArrayList);
    }

    /*** Edge‑case and exception tests ***/

    @Test
    public void testNewInstance_NullJsonAndResolver() {
        // The method does not use jObj or resolver, so null values should be acceptable.
        Object result = factory.newInstance(List.class, null, null);
        assertTrue("Result should still be an ArrayList when JsonObject/Resolver are null", result instanceof ArrayList);
    }

    @Test(expected = NullPointerException.class)
    public void testNewInstance_NullClassThrowsNPE() {
        // Passing a null Class triggers a NPE inside isAssignableFrom checks.
        factory.newInstance(null, dummyJson, dummyResolver);
    }

    @Test
    public void testNewInstance_NonCollectionClassThrowsJsonIoException() {
        try {
            factory.newInstance(String.class, dummyJson, dummyResolver);
            fail("Expected JsonIoException for non‑collection class");
        } catch (JsonIoException ex) {
            assertThat(ex.getMessage(), org.hamcrest.Matchers.containsString("CollectionFactory handed Class for which it was not expecting"));
            assertThat(ex.getMessage(), org.hamcrest.Matchers.containsString("java.lang.String"));
        }
    }

    @Test
    public void testNewInstance_InterfaceImplementationOrder() {
        // LinkedList implements Deque, Queue, List – the factory should return an ArrayDeque because Deque is checked first.
        Object result = factory.newInstance(LinkedList.class, dummyJson, dummyResolver);
        assertTrue("Result should be an ArrayDeque due to Deque being first in the chain", result instanceof ArrayDeque);
    }

    @Test
    public void testNewInstance_ClassImplementsMultipleCollectionInterfaces() {
        // ArrayDeque implements Deque and Queue – Deque branch wins.
        Object result = factory.newInstance(ArrayDeque.class, dummyJson, dummyResolver);
        assertTrue("Result should be an ArrayDeque (Deque wins over Queue)", result instanceof ArrayDeque);
    }
}
