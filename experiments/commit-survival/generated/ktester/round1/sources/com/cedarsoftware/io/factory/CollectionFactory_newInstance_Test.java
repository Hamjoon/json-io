package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonIoException;
import org.junit.jupiter.api.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CollectionFactory_newInstance_Test {

    private CollectionFactory factory;

    @Mock
    private JsonObject // not used by the method but required by signature
    jsonObject;

    @Mock
    private Resolver // not used by the method but required by signature
    resolver;

    private AutoCloseable mocks;

    class SimpleCollection implements Collection<Object> {

        private final List<Object> inner = new ArrayList<>();

        public int size() {
            return inner.size();
        }

        public boolean isEmpty() {
            return inner.isEmpty();
        }

        public boolean contains(Object o) {
            return inner.contains(o);
        }

        public Iterator<Object> iterator() {
            return inner.iterator();
        }

        public Object[] toArray() {
            return inner.toArray();
        }

        public <T> T[] toArray(T[] a) {
            return inner.toArray(a);
        }

        public boolean add(Object o) {
            return inner.add(o);
        }

        public boolean remove(Object o) {
            return inner.remove(o);
        }

        public boolean containsAll(Collection<?> c) {
            return inner.containsAll(c);
        }

        public boolean addAll(Collection<? extends Object> c) {
            return inner.addAll(c);
        }

        public boolean removeAll(Collection<?> c) {
            return inner.removeAll(c);
        }

        public boolean retainAll(Collection<?> c) {
            return inner.retainAll(c);
        }

        public void clear() {
            inner.clear();
        }
    }

    /**
     * Simple concrete class that implements {@link Collection} but does not implement
     * {@link Set}, {@link List}, {@link Queue} or {@link Deque}. The factory should therefore
     * fall back to the final {@code Collection} branch and return an {@link ArrayList}.
     */
    public static class MyCollection implements Collection<Object> {

        private final List<Object> inner = new ArrayList<>();

        @Override
        public int size() {
            return inner.size();
        }

        @Override
        public boolean isEmpty() {
            return inner.isEmpty();
        }

        @Override
        public boolean contains(Object o) {
            return inner.contains(o);
        }

        @Override
        public Iterator<Object> iterator() {
            return inner.iterator();
        }

        @Override
        public Object[] toArray() {
            return inner.toArray();
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return inner.toArray(a);
        }

        @Override
        public boolean add(Object o) {
            return inner.add(o);
        }

        @Override
        public boolean remove(Object o) {
            return inner.remove(o);
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return inner.containsAll(c);
        }

        @Override
        public boolean addAll(Collection<? extends Object> c) {
            return inner.addAll(c);
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            return inner.removeAll(c);
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            return inner.retainAll(c);
        }

        @Override
        public void clear() {
            inner.clear();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations and the factory under test
        mocks = MockitoAnnotations.openMocks(this);
        factory = new CollectionFactory();
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Close Mockito mocks
        mocks.close();
    }

    private static Stream<Arguments> provideSuccessCases() {
        return Stream.of(// Deque branch – ArrayDeque implements Deque
        Arguments.of(ArrayDeque.class, ArrayDeque.class), // Queue branch (non‑Deque) – PriorityQueue implements Queue only
        Arguments.of(PriorityQueue.class, LinkedList.class), // List branch (non‑Queue/Deque) – ArrayList implements List only
        Arguments.of(ArrayList.class, ArrayList.class), // NavigableSet branch – TreeSet implements NavigableSet
        Arguments.of(TreeSet.class, TreeSet.class), // SortedSet branch (non‑NavigableSet) – emptySortedSet() implements SortedSet
        Arguments.of(Collections.emptySortedSet().getClass(), TreeSet.class), // Set branch (non‑SortedSet) – HashSet implements Set
        Arguments.of(HashSet.class, LinkedHashSet.class), // Collection branch (non‑Set/List/Queue/Deque) – custom collection implementation
        Arguments.of(MyCollection.class, ArrayList.class), // Deque branch with a class that implements multiple collection interfaces
        // LinkedList implements Deque, Queue and List – the Deque check wins.
        Arguments.of(LinkedList.class, ArrayDeque.class));
    }

    private static Stream<Arguments> provideExceptionCases() {
        return Stream.of(// Non‑collection type – String
        Arguments.of(String.class, JsonIoException.class), // Null class argument – triggers NullPointerException inside isAssignableFrom
        Arguments.of(null, NullPointerException.class), // Primitive type – int.class does not implement any collection interface
        Arguments.of(int.class, JsonIoException.class));
    }

    // -----------------------------------------------------------------
    @Test
    void newInstance_deque_returnsArrayDeque() {
        Object result = factory.newInstance(ArrayDeque.class, jsonObject, resolver);
        assertTrue(result instanceof ArrayDeque, "Expected an ArrayDeque instance");
    }

    // -----------------------------------------------------------------
    @Test
    void newInstance_queue_returnsLinkedList() {
        Object result = factory.newInstance(Queue.class, jsonObject, resolver);
        assertTrue(result instanceof LinkedList, "Expected a LinkedList instance");
    }

    // -----------------------------------------------------------------
    @Test
    void newInstance_list_returnsArrayList() {
        Object result = factory.newInstance(List.class, jsonObject, resolver);
        assertTrue(result instanceof ArrayList, "Expected an ArrayList instance");
    }

    // -----------------------------------------------------------------
    @Test
    void newInstance_navigableSet_returnsTreeSet() {
        Object result = factory.newInstance(NavigableSet.class, jsonObject, resolver);
        assertTrue(result instanceof TreeSet, "Expected a TreeSet instance");
    }

    // -----------------------------------------------------------------
    @Test
    void newInstance_sortedSet_returnsTreeSet() {
        Object result = factory.newInstance(SortedSet.class, jsonObject, resolver);
        assertTrue(result instanceof TreeSet, "Expected a TreeSet instance");
    }

    // -----------------------------------------------------------------
    @Test
    void newInstance_set_returnsLinkedHashSet() {
        Object result = factory.newInstance(Set.class, jsonObject, resolver);
        assertTrue(result instanceof LinkedHashSet, "Expected a LinkedHashSet instance");
    }

    // -----------------------------------------------------------------
    @Test
    void newInstance_collection_returnsArrayList() {
        // Use a concrete class that implements Collection but not the more specific interfaces
        class SimpleCollection implements Collection<Object> {

            private final List<Object> inner = new ArrayList<>();

            public int size() {
                return inner.size();
            }

            public boolean isEmpty() {
                return inner.isEmpty();
            }

            public boolean contains(Object o) {
                return inner.contains(o);
            }

            public Iterator<Object> iterator() {
                return inner.iterator();
            }

            public Object[] toArray() {
                return inner.toArray();
            }

            public <T> T[] toArray(T[] a) {
                return inner.toArray(a);
            }

            public boolean add(Object o) {
                return inner.add(o);
            }

            public boolean remove(Object o) {
                return inner.remove(o);
            }

            public boolean containsAll(Collection<?> c) {
                return inner.containsAll(c);
            }

            public boolean addAll(Collection<? extends Object> c) {
                return inner.addAll(c);
            }

            public boolean removeAll(Collection<?> c) {
                return inner.removeAll(c);
            }

            public boolean retainAll(Collection<?> c) {
                return inner.retainAll(c);
            }

            public void clear() {
                inner.clear();
            }
        }
        Object result = factory.newInstance(SimpleCollection.class, jsonObject, resolver);
        assertTrue(result instanceof ArrayList, "Expected an ArrayList instance");
    }

    // -----------------------------------------------------------------
    @Test
    void newInstance_nonCollection_throwsException() {
        Class<?> nonCollection = String.class;
        JsonIoException ex = assertThrows(JsonIoException.class, () -> factory.newInstance(nonCollection, jsonObject, resolver));
        assertTrue(ex.getMessage().contains("CollectionFactory handed Class for which it was not expecting"));
    }

    /**
     * Parameterized test that verifies the correct concrete collection type is returned
     * for each supported interface/class.
     */
    @ParameterizedTest(name = "[{index}] {0} → {1}")
    @MethodSource("provideSuccessCases")
    void newInstance_returnsExpectedImplementation(Class<?> inputClass, Class<?> expectedConcrete) {
        Object result = factory.newInstance(inputClass, jsonObject, resolver);
        assertNotNull(result, "Factory should never return null for supported types");
        assertTrue(expectedConcrete.isInstance(result), () -> "Expected instance of " + expectedConcrete.getName() + " but got " + result.getClass().getName());
    }

    /**
     * Parameterized test that verifies the factory throws the correct exception
     * for unsupported or illegal inputs.
     */
    @ParameterizedTest(name = "[{index}] {0} → throws {1}")
    @MethodSource("provideExceptionCases")
    void newInstance_throwsExpectedException(Class<?> inputClass, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> factory.newInstance(inputClass, jsonObject, resolver), () -> "Expected " + expectedException.getSimpleName() + " for class " + inputClass);
    }
}
