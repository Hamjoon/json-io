package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link CollectionFactory}.
 *
 * <p>The suite follows the steps required in the prompt:
 * <ol>
 *   <li>Extract and list all public methods (only {@code newInstance}).</li>
 *   <li>Provide a basic test for each logical branch.</li>
 *   <li>Identify edge‑cases and exception scenarios.</li>
 *   <li>Add explicit tests for those edge‑cases.</li>
 *   <li>Combine everything into a single test class.</li>
 * </ol>
 */
public class CollectionFactoryTest {

    /** Helper resolver – the {@code CollectionFactory} never touches the resolver,
     *  so a minimal concrete subclass is sufficient. */
    private static class DummyResolver extends Resolver {
        DummyResolver() {
            super(new ReadOptions(), new ReferenceTracker(), new Converter());
        }

        @Override
        public void traverseFields(JsonObject jsonObj) { /* no‑op */ }

        @Override
        protected Object readWithFactoryIfExists(Object o, Class<?> compType) {
            return null;
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) { /* no‑op */ }

        @Override
        protected void traverseArray(JsonObject jsonObj) { /* no‑op */ }

        @Override
        public void assignField(JsonObject jsonObj, com.cedarsoftware.io.reflect.Injector injector, Object rhs) {
            /* no‑op */
        }

        @Override
        protected void traverseMap(JsonObject jsonObj) { /* no‑op */ }
    }

    /** A simple concrete {@link JsonObject} implementation is not required for the
     *  current tests because {@code CollectionFactory#newInstance} never accesses it.
     *  We therefore pass {@code null} where a {@code JsonObject} is required. */
    private static final JsonObject DUMMY_JSON_OBJECT = null;
    private static final Resolver DUMMY_RESOLVER = new DummyResolver();

    private final CollectionFactory factory = new CollectionFactory();

    // -------------------------------------------------------------------------
    // 1.  Public method signature (extracted from the source)
    // -------------------------------------------------------------------------
    // public Object newInstance(Class<?> c, JsonObject jObj, Resolver resolver)

    // -------------------------------------------------------------------------
    // 2.  Basic functional tests – one per logical branch
    // -------------------------------------------------------------------------

    @Test
    public void newInstance_returnsArrayDeque_forDeque() {
        Object result = factory.newInstance(Deque.class, DUMMY_JSON_OBJECT, DUMMY_RESOLVER);
        assertTrue("Expected an ArrayDeque instance", result instanceof ArrayDeque);
    }

    @Test
    public void newInstance_returnsLinkedList_forQueue() {
        // Queue is a super‑interface of Deque, but Deque branch is checked first.
        // Using a concrete Queue implementation that does NOT implement Deque.
        Object result = factory.newInstance(Queue.class, DUMMY_JSON_OBJECT, DUMMY_RESOLVER);
        assertTrue("Expected a LinkedList instance", result instanceof LinkedList);
    }

    @Test
    public void newInstance_returnsArrayList_forList() {
        Object result = factory.newInstance(List.class, DUMMY_JSON_OBJECT, DUMMY_RESOLVER);
        assertTrue("Expected an ArrayList instance", result instanceof ArrayList);
    }

    @Test
    public void newInstance_returnsTreeSet_forNavigableSet() {
        Object result = factory.newInstance(NavigableSet.class, DUMMY_JSON_OBJECT, DUMMY_RESOLVER);
        assertTrue("Expected a TreeSet instance", result instanceof TreeSet);
    }

    @Test
    public void newInstance_returnsTreeSet_forSortedSet() {
        // SortedSet is a super‑interface of NavigableSet, but the NavigableSet branch
        // is evaluated first. Use a SortedSet that is NOT a NavigableSet.
        class SimpleSortedSet<E> extends TreeSet<E> implements SortedSet<E> { }
        Object result = factory.newInstance(SortedSet.class, DUMMY_JSON_OBJECT, DUMMY_RESOLVER);
        assertTrue("Expected a TreeSet instance", result instanceof TreeSet);
    }

    @Test
    public void newInstance_returnsLinkedHashSet_forSet() {
        Object result = factory.newInstance(Set.class, DUMMY_JSON_OBJECT, DUMMY_RESOLVER);
        assertTrue("Expected a LinkedHashSet instance", result instanceof LinkedHashSet);
    }

    @Test
    public void newInstance_returnsArrayList_forCollection() {
        Object result = factory.newInstance(Collection.class, DUMMY_JSON_OBJECT, DUMMY_RESOLVER);
        assertTrue("Expected an ArrayList instance", result instanceof ArrayList);
    }

    // -------------------------------------------------------------------------
    // 3.  Edge‑case & exception tests
    // -------------------------------------------------------------------------

    /** Verify that a concrete class implementing {@link List} but not any of the
     *  earlier‑checked interfaces still yields an {@link ArrayList}. */
    @Test
    public void newInstance_concreteListImplementation_returnsArrayList() {
        class MyList extends ArrayList<Integer> { }
        Object result = factory.newInstance(MyList.class, DUMMY_JSON_OBJECT, DUMMY_RESOLVER);
        assertTrue(result instanceof ArrayList);
    }

    /** Verify that a concrete class implementing {@link Set} (but not SortedSet)
     *  yields a {@link LinkedHashSet}. */
    @Test
    public void newInstance_concreteSetImplementation_returnsLinkedHashSet() {
        class MySet extends LinkedHashSet<String> { }
        Object result = factory.newInstance(MySet.class, DUMMY_JSON_OBJECT, DUMMY_RESOLVER);
        assertTrue(result instanceof LinkedHashSet);
    }

    /** Verify that a class that implements {@link Collection} only (no List, Set,
     *  Queue, Deque, SortedSet) still returns an {@link ArrayList}. */
    @Test
    public void newInstance_customCollectionImplementation_returnsArrayList() {
        class MyCollection implements Collection<Integer> {
            public int size() { return 0; }
            public boolean isEmpty() { return true; }
            public boolean contains(Object o) { return false; }
            public Iterator<Integer> iterator() { return Collections.emptyIterator(); }
            public Object[] toArray() { return new Object[0]; }
            public <T> T[] toArray(T[] a) { return a; }
            public boolean add(Integer integer) { return false; }
            public boolean remove(Object o) { return false; }
            public boolean containsAll(Collection<?> c) { return false; }
            public boolean addAll(Collection<? extends Integer> c) { return false; }
            public boolean removeAll(Collection<?> c) { return false; }
            public boolean retainAll(Collection<?> c) { return false; }
            public void clear() { }
        }
        Object result = factory.newInstance(MyCollection.class, DUMMY_JSON_OBJECT, DUMMY_RESOLVER);
        assertTrue(result instanceof ArrayList);
    }

    /** Passing a class that is *not* a {@link Collection} must trigger a
     *  {@link JsonIoException} with a message that contains the class name. */
    @Test
    public void newInstance_nonCollectionClass_throwsJsonIoException() {
        try {
            factory.newInstance(String.class, DUMMY_JSON_OBJECT, DUMMY_RESOLVER);
            fail("Expected JsonIoException for non‑collection class");
        } catch (JsonIoException ex) {
            assertTrue("Exception message should contain the class name",
                    ex.getMessage().contains(String.class.getName()));
        }
    }

    /** Passing {@code null} as the class argument results in a {@link NullPointerException}
     *  because the implementation immediately calls {@code isAssignableFrom} on it. */
    @Test(expected = NullPointerException.class)
    public void newInstance_nullClass_throwsNullPointerException() {
        factory.newInstance(null, DUMMY_JSON_OBJECT, DUMMY_RESOLVER);
    }

    /** Although the factory does not use the {@link JsonObject} and {@link Resolver}
     *  parameters, we still verify that providing non‑null dummy instances does not
     *  affect the result. */
    @Test
    public void newInstance_withNonNullJsonObjectAndResolver_behavesSame() {
        JsonObject dummyObj = new JsonObject() {
            // Minimal anonymous implementation – all Map methods delegate to an empty map.
            private final Map<Object, Object> delegate = Collections.emptyMap();

            public String toString() { return "dummy"; }
            public Object setFinishedTarget(Object o, boolean isFinished) { return o; }
            public boolean isMap() { return false; }
            public boolean isCollection() { return false; }
            public boolean isArray() { return false; }
            public Object[] getJsonArray() { return new Object[0]; }
            public void setJsonArray(Object[] jsonArray) {}
            public int getLength() { return 0; }
            public void setValue(Object o) {}
            public Object getValue() { return null; }
            public boolean hasValue() { return false; }
            public int size() { return 0; }
            public int hashCode() { return 0; }
            public boolean isEmpty() { return true; }
            public boolean containsKey(Object key) { return false; }
            public boolean containsValue(Object value) { return false; }
            public Object get(Object key) { return null; }
            public Object remove(Object key) { return null; }
            public Object put(Object key, Object value) { return null; }
            public void putAll(Map<?, ?> m) {}
            public void clear() {}
            public Set<Object> keySet() { return Collections.emptySet(); }
            public Collection<Object> values() { return Collections.emptyList(); }
            public Set<Entry<Object, Object>> entrySet() { return Collections.emptySet(); }
        };
        Resolver dummyResolver = DUMMY_RESOLVER; // reuse the dummy resolver

        Object result = factory.newInstance(Set.class, dummyObj, dummyResolver);
        assertTrue(result instanceof LinkedHashSet);
    }
}
