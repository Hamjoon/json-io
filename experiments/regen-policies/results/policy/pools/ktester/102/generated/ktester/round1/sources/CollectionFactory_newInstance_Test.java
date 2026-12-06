package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonIoException;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CollectionFactory_newInstance_Test {

    private CollectionFactory factory;

    @Mock
    private JsonObject // not used by the method but required for signature
    mockJsonObject;

    @Mock
    private Resolver // not used by the method but required for signature
    mockResolver;

    /**
     * Simple {@link SortedSet} implementation that does **not** implement {@link NavigableSet}.
     */
    static class MySortedSet implements SortedSet<Object> {

        private final TreeSet<Object> delegate = new TreeSet<>();

        @Override
        public Comparator<? super Object> comparator() {
            return null;
        }

        @Override
        public SortedSet<Object> subSet(Object fromElement, Object toElement) {
            return delegate.subSet(fromElement, toElement);
        }

        @Override
        public SortedSet<Object> headSet(Object toElement) {
            return delegate.headSet(toElement);
        }

        @Override
        public SortedSet<Object> tailSet(Object fromElement) {
            return delegate.tailSet(fromElement);
        }

        @Override
        public Object first() {
            return delegate.first();
        }

        @Override
        public Object last() {
            return delegate.last();
        }

        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public boolean isEmpty() {
            return delegate.isEmpty();
        }

        @Override
        public boolean contains(Object o) {
            return delegate.contains(o);
        }

        @Override
        public Iterator<Object> iterator() {
            return delegate.iterator();
        }

        @Override
        public Object[] toArray() {
            return delegate.toArray();
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return delegate.toArray(a);
        }

        @Override
        public boolean add(Object o) {
            return delegate.add(o);
        }

        @Override
        public boolean remove(Object o) {
            return delegate.remove(o);
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return delegate.containsAll(c);
        }

        @Override
        public boolean addAll(Collection<? extends Object> c) {
            return delegate.addAll(c);
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            return delegate.retainAll(c);
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            return delegate.removeAll(c);
        }

        @Override
        public void clear() {
            delegate.clear();
        }
    }

    /**
     * Minimal {@link Collection} implementation that does **not** extend any other collection interfaces.
     */
    static class MyCollection implements Collection<Object> {

        private final List<Object> delegate = new ArrayList<>();

        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public boolean isEmpty() {
            return delegate.isEmpty();
        }

        @Override
        public boolean contains(Object o) {
            return delegate.contains(o);
        }

        @Override
        public Iterator<Object> iterator() {
            return delegate.iterator();
        }

        @Override
        public Object[] toArray() {
            return delegate.toArray();
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return delegate.toArray(a);
        }

        @Override
        public boolean add(Object o) {
            return delegate.add(o);
        }

        @Override
        public boolean remove(Object o) {
            return delegate.remove(o);
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return delegate.containsAll(c);
        }

        @Override
        public boolean addAll(Collection<? extends Object> c) {
            return delegate.addAll(c);
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            return delegate.removeAll(c);
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            return delegate.retainAll(c);
        }

        @Override
        public void clear() {
            delegate.clear();
        }
    }

    /**
     * Subclass of {@link ArrayList} used to verify that the factory does not return the subclass itself.
     */
    static class MyArrayList extends ArrayList<Object> {
    }

    /**
     * Class that implements both {@link List} and {@link Set}.
     * The List methods delegate to an internal {@link ArrayList},
     * while the Set methods delegate to an internal {@link HashSet}.
     * <p>
     * Because {@link List} and {@link Set} both provide default implementations
     * for {@code spliterator()}, this class overrides it to resolve the conflict.
     */
    static class MultiCollection implements List<Object>, Set<Object> {

        private final List<Object> list = new ArrayList<>();

        private final Set<Object> set = new HashSet<>();

        /* ----- List delegation ----- */
        @Override
        public int size() {
            return list.size();
        }

        @Override
        public boolean isEmpty() {
            return list.isEmpty();
        }

        @Override
        public boolean contains(Object o) {
            return list.contains(o);
        }

        @Override
        public Iterator<Object> iterator() {
            return list.iterator();
        }

        @Override
        public Object[] toArray() {
            return list.toArray();
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return list.toArray(a);
        }

        @Override
        public boolean add(Object e) {
            return list.add(e);
        }

        @Override
        public boolean remove(Object o) {
            return list.remove(o);
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return list.containsAll(c);
        }

        @Override
        public boolean addAll(Collection<? extends Object> c) {
            return list.addAll(c);
        }

        @Override
        public boolean addAll(int index, Collection<? extends Object> c) {
            return list.addAll(index, c);
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            return list.removeAll(c);
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            return list.retainAll(c);
        }

        @Override
        public void clear() {
            list.clear();
        }

        @Override
        public Object get(int index) {
            return list.get(index);
        }

        @Override
        public Object set(int index, Object element) {
            return list.set(index, element);
        }

        @Override
        public void add(int index, Object element) {
            list.add(index, element);
        }

        @Override
        public Object remove(int index) {
            return list.remove(index);
        }

        @Override
        public int indexOf(Object o) {
            return list.indexOf(o);
        }

        @Override
        public int lastIndexOf(Object o) {
            return list.lastIndexOf(o);
        }

        @Override
        public ListIterator<Object> listIterator() {
            return list.listIterator();
        }

        @Override
        public ListIterator<Object> listIterator(int index) {
            return list.listIterator(index);
        }

        @Override
        public List<Object> subList(int fromIndex, int toIndex) {
            return list.subList(fromIndex, toIndex);
        }

        /* ----- Set delegation (only the methods required by Set) ----- */
        @Override
        public boolean equals(Object o) {
            return set.equals(o);
        }

        @Override
        public int hashCode() {
            return set.hashCode();
        }

        /* ----- Resolve default method conflict ----- */
        @Override
        public Spliterator<Object> spliterator() {
            // Delegating to the List's spliterator is sufficient for the tests.
            return list.spliterator();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        factory = new CollectionFactory();
    }

    private static Stream<Arguments> standardCases() {
        return Stream.of(// Deque branch – ArrayDeque implements Deque directly
        Arguments.of(ArrayDeque.class, ArrayDeque.class, null, "Deque branch – class implements Deque, should return a new ArrayDeque"), // Queue branch – PriorityQueue implements Queue but not Deque
        Arguments.of(PriorityQueue.class, LinkedList.class, null, "Queue branch – class implements Queue but not Deque, should return a new LinkedList"), // List branch – ArrayList implements List (and Collection) but not Queue/Deque
        Arguments.of(ArrayList.class, ArrayList.class, null, "List branch – class implements List (and Collection) but not Queue/Deque, should return a new ArrayList"), // NavigableSet branch – TreeSet implements NavigableSet
        Arguments.of(TreeSet.class, TreeSet.class, null, "NavigableSet branch – class implements NavigableSet, should return a new TreeSet"), // SortedSet branch – custom SortedSet implementation (no NavigableSet)
        Arguments.of(MySortedSet.class, TreeSet.class, null, "SortedSet branch – class implements SortedSet but not NavigableSet, should return a new TreeSet"), // Set branch – HashSet implements Set (but not SortedSet)
        Arguments.of(HashSet.class, LinkedHashSet.class, null, "Set branch – class implements Set (but not SortedSet), should return a new LinkedHashSet"), // Collection branch – custom Collection implementation only
        Arguments.of(MyCollection.class, ArrayList.class, null, "Collection branch – class implements Collection only, should return a new ArrayList"), // Default branch – non‑collection type (String) → exception
        Arguments.of(String.class, null, JsonIoException.class, "Default branch – class does not implement Collection, should throw JsonIoException"));
    }

    private static Stream<Arguments> additionalCases() {
        return Stream.of(// Deque precedence – LinkedList implements Deque, Queue and List
        Arguments.of(LinkedList.class, ArrayDeque.class, null, "Deque precedence – LinkedList implements Deque, Queue and List; the Deque branch should be taken and an ArrayDeque returned."), // Queue branch with a BlockingQueue implementation
        Arguments.of(LinkedBlockingQueue.class, LinkedList.class, null, "Queue branch with a BlockingQueue implementation – class implements Queue (via BlockingQueue) but not Deque, so a LinkedList should be created."), // List branch with an abstract List implementation
        Arguments.of(AbstractList.class, ArrayList.class, null, "List branch with an abstract List implementation – AbstractList implements List, therefore an ArrayList should be returned."), // Collection interface itself
        Arguments.of(Collection.class, ArrayList.class, null, "Collection interface itself – Collection.isAssignableFrom(Collection.class) is true, so the final Collection branch returns an ArrayList."), // Custom subclass of ArrayList – should still return a plain ArrayList
        Arguments.of(MyArrayList.class, ArrayList.class, null, "Custom subclass of ArrayList – although the class extends ArrayList, the List branch creates a fresh ArrayList (not the subclass)."), // Null class argument – should throw NullPointerException
        Arguments.of(null, null, NullPointerException.class, "Null class argument – calling isAssignableFrom on a null reference should result in a NullPointerException."), // Non‑collection interface – Map does not extend Collection
        Arguments.of(Map.class, null, JsonIoException.class, "Non‑collection interface – Map does not extend Collection, so the method should fall through and throw JsonIoException."), // Class implements both List and Set – List branch precedes Set
        Arguments.of(MultiCollection.class, ArrayList.class, null, "Class implements both List and Set – List branch precedes Set, therefore an ArrayList is returned."));
    }

    @Test
    void newInstance_deque_returnsArrayDeque() {
        Object result = factory.newInstance(ArrayDeque.class, mockJsonObject, mockResolver);
        assertTrue(result instanceof ArrayDeque, "Expected an ArrayDeque instance");
    }

    @Test
    void newInstance_queue_returnsLinkedList() {
        Object result = factory.newInstance(Queue.class, mockJsonObject, mockResolver);
        assertTrue(result instanceof LinkedList, "Expected a LinkedList instance");
    }

    @Test
    void newInstance_list_returnsArrayList() {
        Object result = factory.newInstance(List.class, mockJsonObject, mockResolver);
        assertTrue(result instanceof ArrayList, "Expected an ArrayList instance");
    }

    @Test
    void newInstance_navigableSet_returnsTreeSet() {
        Object result = factory.newInstance(NavigableSet.class, mockJsonObject, mockResolver);
        assertTrue(result instanceof TreeSet, "Expected a TreeSet instance");
    }

    @Test
    void newInstance_sortedSet_returnsTreeSet() {
        Object result = factory.newInstance(SortedSet.class, mockJsonObject, mockResolver);
        assertTrue(result instanceof TreeSet, "Expected a TreeSet instance");
    }

    @Test
    void newInstance_set_returnsLinkedHashSet() {
        Object result = factory.newInstance(Set.class, mockJsonObject, mockResolver);
        assertTrue(result instanceof LinkedHashSet, "Expected a LinkedHashSet instance");
    }

    @Test
    void newInstance_collection_returnsArrayList() {
        Object result = factory.newInstance(Collection.class, mockJsonObject, mockResolver);
        assertTrue(result instanceof ArrayList, "Expected an ArrayList instance");
    }

    @Test
    void newInstance_nonCollection_throwsException() {
        // not a Collection type
        Class<?> unsupported = String.class;
        JsonIoException ex = assertThrows(JsonIoException.class, () -> factory.newInstance(unsupported, mockJsonObject, mockResolver));
        assertTrue(ex.getMessage().contains("CollectionFactory handed Class for which it was not expecting"));
    }

    /* -------------------------------------------------------------
     *  First group – the “CollectionFactory newInstance” cases
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("standardCases")
    void newInstance_standardCases(Class<?> c, Class<?> expectedInstance, Class<? extends Throwable> expectedException, String description) {
        if (expectedException != null) {
            // Expect an exception (JsonIoException or NullPointerException)
            Throwable thrown = assertThrows(expectedException, () -> factory.newInstance(c, mockJsonObject, mockResolver), description);
            // For JsonIoException we also verify the message contains the class name
            if (thrown instanceof JsonIoException && c != null) {
                assertTrue(thrown.getMessage().contains(c.getName()), "Exception message should contain the unsupported class name");
            }
        } else {
            // Normal flow – a concrete collection instance is returned
            Object result = factory.newInstance(c, mockJsonObject, mockResolver);
            assertNotNull(result, "Result should never be null");
            assertTrue(expectedInstance.isInstance(result), description + " – expected instance of " + expectedInstance.getSimpleName());
        }
    }

    /* -------------------------------------------------------------
     *  Second group – “CollectionFactory newInstance - additional cases”
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("additionalCases")
    void newInstance_additionalCases(Class<?> c, Class<?> expectedInstance, Class<? extends Throwable> expectedException, String description) {
        // Reuse the same logic as the first group
        if (expectedException != null) {
            Throwable thrown = assertThrows(expectedException, () -> factory.newInstance(c, mockJsonObject, mockResolver), description);
            if (thrown instanceof JsonIoException && c != null) {
                assertTrue(thrown.getMessage().contains(c.getName()), "Exception message should contain the unsupported class name");
            }
        } else {
            Object result = factory.newInstance(c, mockJsonObject, mockResolver);
            assertNotNull(result, "Result should never be null");
            assertTrue(expectedInstance.isInstance(result), description + " – expected instance of " + expectedInstance.getSimpleName());
        }
    }
}
