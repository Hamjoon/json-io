package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.Resolver;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CollectionFactory_newInstance_Test {

    private CollectionFactory factory;

    @Mock
    private JsonObject // not used by the method, but required by signature
    jsonObject;

    @Mock
    private Resolver // not used by the method, but required by signature
    resolver;

    /**
     * Minimal collection that implements only {@link Collection}.
     * All methods delegate to an internal {@link ArrayList}.
     */
    static class MyCollection<E> implements Collection<E> {

        private final List<E> delegate = new ArrayList<>();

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
        public Iterator<E> iterator() {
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
        public boolean add(E e) {
            return delegate.add(e);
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
        public boolean addAll(Collection<? extends E> c) {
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
     * Implements both {@link Deque} and {@link List}.  The Deque branch must win.
     */
    static class DequeListImpl<E> extends ArrayDeque<E> implements List<E> {

        // List methods are delegated to the underlying deque for simplicity.
        @Override
        public int size() {
            return super.size();
        }

        @Override
        public boolean isEmpty() {
            return super.isEmpty();
        }

        @Override
        public boolean contains(Object o) {
            return super.contains(o);
        }

        @Override
        public Iterator<E> iterator() {
            return super.iterator();
        }

        @Override
        public Object[] toArray() {
            return super.toArray();
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return super.toArray(a);
        }

        @Override
        public boolean add(E e) {
            return super.add(e);
        }

        @Override
        public boolean remove(Object o) {
            return super.remove(o);
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return super.containsAll(c);
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            return super.addAll(c);
        }

        @Override
        public boolean addAll(int index, Collection<? extends E> c) {
            // List semantics are not supported for a Deque‑based implementation.
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            return super.removeAll(c);
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            return super.retainAll(c);
        }

        @Override
        public void clear() {
            super.clear();
        }

        @Override
        public E get(int index) {
            throw new UnsupportedOperationException();
        }

        @Override
        public E set(int index, E element) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void add(int index, E element) {
            throw new UnsupportedOperationException();
        }

        @Override
        public E remove(int index) {
            throw new UnsupportedOperationException();
        }

        @Override
        public int indexOf(Object o) {
            throw new UnsupportedOperationException();
        }

        @Override
        public int lastIndexOf(Object o) {
            throw new UnsupportedOperationException();
        }

        @Override
        public ListIterator<E> listIterator() {
            throw new UnsupportedOperationException();
        }

        @Override
        public ListIterator<E> listIterator(int index) {
            throw new UnsupportedOperationException();
        }

        @Override
        public List<E> subList(int fromIndex, int toIndex) {
            throw new UnsupportedOperationException();
        }
    }

    /**
     * Implements both {@link Queue} and {@link List} (but not {@link Deque}).
     * The Queue branch must win.
     */
    static class QueueListImpl<E> extends LinkedList<E> implements Queue<E>, List<E> {
        // No additional implementation needed – LinkedList already satisfies both interfaces.
    }

    @BeforeEach
    void setupBeforeEach() {
        factory = new CollectionFactory();
        // Mockito @Mock fields are automatically initialized by the extension
    }

    private static Stream<Arguments> interfaceBranchProvider() {
        return Stream.of(// Deque → ArrayDeque
        Arguments.of(ArrayDeque.class, null, ArrayDeque.class, "When the target class implements Deque, the factory should return a new ArrayDeque instance."), // PriorityQueue (implements Queue, not Deque) → LinkedList
        Arguments.of(PriorityQueue.class, null, LinkedList.class, "When the target class implements Queue but not Deque, the factory should return a new LinkedList instance."), // ArrayList (implements List) → ArrayList
        Arguments.of(ArrayList.class, null, ArrayList.class, "When the target class implements List (and not Queue/Deque), the factory should return a new ArrayList instance."), // TreeSet (implements NavigableSet) → TreeSet
        Arguments.of(TreeSet.class, null, TreeSet.class, "When the target class implements NavigableSet, the factory should return a new TreeSet instance."), // UnmodifiableSortedSet (implements SortedSet, not NavigableSet) → TreeSet
        Arguments.of(Collections.unmodifiableSortedSet(new TreeSet<>()).getClass(), null, TreeSet.class, "When the target class implements SortedSet but not NavigableSet, the factory should return a new TreeSet instance."), // HashSet (implements Set) → LinkedHashSet
        Arguments.of(HashSet.class, null, LinkedHashSet.class, "When the target class implements Set (but not SortedSet/NavigableSet), the factory should return a new LinkedHashSet instance."), // MyCollection (implements only Collection) → ArrayList
        Arguments.of(MyCollection.class, null, ArrayList.class, "When the target class implements Collection only, the factory should return a new ArrayList instance."));
    }

    private static Stream<Arguments> multipleInterfaceProvider() {
        return Stream.of(// Implements Deque and List → Deque branch wins (ArrayDeque)
        Arguments.of(DequeListImpl.class, null, ArrayDeque.class, "A class that implements both Deque and List should be handled by the Deque branch."), // Implements Queue and List (no Deque) → Queue branch wins (LinkedList)
        Arguments.of(QueueListImpl.class, null, LinkedList.class, "A class that implements Queue and List (but not Deque) should be handled by the Queue branch."));
    }

    private static Stream<Arguments> concreteSubclassProvider() {
        return Stream.of(// LinkedHashSet (concrete Set) → LinkedHashSet
        Arguments.of(LinkedHashSet.class, null, LinkedHashSet.class, "A concrete Set implementation should be created via the Set branch."), // Vector (concrete List) → ArrayList
        Arguments.of(Vector.class, null, ArrayList.class, "A concrete List implementation should be created via the List branch."));
    }

    private static Stream<Arguments> unsupportedClassProvider() {
        return Stream.of(// String does not implement Collection
        Arguments.of(String.class, null, JsonIoException.class, "A class that does not implement any Collection interface should cause a JsonIoException."), // null Class argument → NullPointerException
        Arguments.of(null, null, NullPointerException.class, "Passing a null Class argument results in a NullPointerException before any branch checks."));
    }

    private static Stream<Arguments> unsupportedPrimitiveOrArrayProvider() {
        return Stream.of(Arguments.of(int.class, "Primitive int does not implement Collection and should trigger JsonIoException."), Arguments.of(int[].class, "Array type int[] does not implement Collection and should trigger JsonIoException."), Arguments.of(Map.class, "Map does not implement Collection and should trigger JsonIoException."));
    }

    @Test
    void newInstance_returnsArrayDeque_forDeque() {
        Object result = factory.newInstance(Deque.class, jsonObject, resolver);
        assertTrue(result instanceof ArrayDeque, "Expected an ArrayDeque for Deque");
    }

    @Test
    void newInstance_returnsLinkedList_forQueue() {
        Object result = factory.newInstance(Queue.class, jsonObject, resolver);
        assertTrue(result instanceof LinkedList, "Expected a LinkedList for Queue");
    }

    @Test
    void newInstance_returnsArrayList_forList() {
        Object result = factory.newInstance(List.class, jsonObject, resolver);
        assertTrue(result instanceof ArrayList, "Expected an ArrayList for List");
    }

    @Test
    void newInstance_returnsTreeSet_forNavigableSet() {
        Object result = factory.newInstance(NavigableSet.class, jsonObject, resolver);
        assertTrue(result instanceof TreeSet, "Expected a TreeSet for NavigableSet");
    }

    @Test
    void newInstance_returnsTreeSet_forSortedSet() {
        Object result = factory.newInstance(SortedSet.class, jsonObject, resolver);
        assertTrue(result instanceof TreeSet, "Expected a TreeSet for SortedSet");
    }

    @Test
    void newInstance_returnsLinkedHashSet_forSet() {
        Object result = factory.newInstance(Set.class, jsonObject, resolver);
        assertTrue(result instanceof LinkedHashSet, "Expected a LinkedHashSet for Set");
    }

    @Test
    void newInstance_returnsArrayList_forCollectionInterface() {
        Object result = factory.newInstance(Collection.class, jsonObject, resolver);
        assertTrue(result instanceof ArrayList, "Expected an ArrayList for Collection");
    }

    @Test
    void newInstance_throwsException_forUnsupportedClass() {
        // not a Collection type
        Class<?> unsupported = String.class;
        JsonIoException ex = assertThrows(JsonIoException.class, () -> factory.newInstance(unsupported, jsonObject, resolver));
        assertTrue(ex.getMessage().contains("CollectionFactory handed Class for which it was not expecting"));
    }

    /* --------------------------------------------------------------
     *  Group 1 – interface branches
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0} → {2}")
    @MethodSource("interfaceBranchProvider")
    void newInstance_interfaceBranches(Class<?> inputClass, JsonObject jObj, Class<?> expectedClass, String description) {
        // Act
        Object result = factory.newInstance(inputClass, jObj, resolver);
        // Assert
        assertNotNull(result, description);
        assertTrue(expectedClass.isInstance(result), () -> description + " – expected instance of " + expectedClass.getName() + " but got " + result.getClass().getName());
    }

    /* --------------------------------------------------------------
     *  Group 2 – precedence when multiple interfaces are present
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0} → {2}")
    @MethodSource("multipleInterfaceProvider")
    void newInstance_multipleInterfaces(Class<?> inputClass, JsonObject jObj, Class<?> expectedClass, String description) {
        Object result = factory.newInstance(inputClass, jObj, resolver);
        assertTrue(expectedClass.isInstance(result), () -> description + " – expected " + expectedClass.getSimpleName());
    }

    /* --------------------------------------------------------------
     *  Group 3 – concrete subclass handling
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0} → {2}")
    @MethodSource("concreteSubclassProvider")
    void newInstance_concreteSubclasses(Class<?> inputClass, JsonObject jObj, Class<?> expectedClass, String description) {
        Object result = factory.newInstance(inputClass, jObj, resolver);
        assertTrue(expectedClass.isInstance(result), () -> description + " – expected instance of " + expectedClass.getSimpleName());
    }

    /* --------------------------------------------------------------
     *  Group 4 – unsupported class throws exception
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("unsupportedClassProvider")
    void newInstance_unsupportedClassThrows(Class<?> inputClass, JsonObject jObj, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> factory.newInstance(inputClass, jObj, resolver), description);
    }

    /* --------------------------------------------------------------
     *  Group 5 – non‑null JsonObject and Resolver are ignored
     * -------------------------------------------------------------- */
    @Test
    void newInstance_ignoresNonNullJsonObjectAndResolver() {
        // Arrange: use real (non‑mock) objects to prove they are ignored
        JsonObject realJson = mock(JsonObject.class);
        Resolver realResolver = mock(Resolver.class);
        // Act
        Object result = factory.newInstance(HashSet.class, realJson, realResolver);
        // Assert
        assertTrue(result instanceof LinkedHashSet, "Even when JsonObject and Resolver are non‑null, the factory should ignore them and return a LinkedHashSet for a Set type.");
    }

    /* --------------------------------------------------------------
     *  Group 6 – unsupported primitive and array types
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("unsupportedPrimitiveOrArrayProvider")
    void newInstance_unsupportedPrimitiveOrArray(Class<?> inputClass, String description) {
        assertThrows(JsonIoException.class, () -> factory.newInstance(inputClass, jsonObject, resolver), description);
    }
}
