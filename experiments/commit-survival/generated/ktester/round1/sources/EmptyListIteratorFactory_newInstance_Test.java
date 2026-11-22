package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmptyListIteratorFactory_newInstance_Test {

    private EmptyListIteratorFactory factory;

    private JsonObject jsonObject;

    @Mock
    private Resolver // Resolver is not used by the method, but we provide a mock
    resolver;

    /**
     * Simple counter used by the forEachRemaining test
     */
    private static class Counter {

        private int count = 0;

        void increment() {
            count++;
        }

        int getCount() {
            return count;
        }
    }

    /**
     * Subclass of JsonObject used to verify that the factory ignores subclass instances
     */
    private static class MyJsonObject extends JsonObject {
        // No additional behaviour – just a distinct type
    }

    @BeforeEach
    void setupBeforeEach() {
        factory = new EmptyListIteratorFactory();
        // JsonObject has a no‑arg constructor
        jsonObject = new JsonObject();
    }

    private static Stream<Arguments> basicFunctionalityProvider() {
        Resolver dummyResolver = mock(Resolver.class);
        return Stream.of(// Standard non‑null arguments
        Arguments.of(ArrayList.class, new JsonObject(), dummyResolver), // JsonObject and Resolver null
        Arguments.of(LinkedList.class, null, null), // Class null
        Arguments.of(null, new JsonObject(), dummyResolver), // All null
        Arguments.of(null, null, null));
    }

    private static Stream<Arguments> iteratorContractProvider() {
        return Stream.of(Arguments.of("next", String.class), Arguments.of("previous", Integer.class), Arguments.of("remove", HashSet.class), Arguments.of("set", TreeMap.class), Arguments.of("add", ArrayDeque.class));
    }

    @Test
    void newInstance_returnsEmptyListIterator() {
        // GIVEN
        // the class argument is irrelevant for this factory
        Class<?> targetClass = Object.class;
        // WHEN
        Object result = factory.newInstance(targetClass, jsonObject, resolver);
        // THEN
        assertNotNull(result, "Factory should not return null");
        assertTrue(result instanceof ListIterator, "Result should be a ListIterator");
        @SuppressWarnings("unchecked")
        ListIterator<Object> iterator = (ListIterator<Object>) result;
        // The iterator should be empty
        assertFalse(iterator.hasNext(), "Empty iterator must report no next element");
        assertFalse(iterator.hasPrevious(), "Empty iterator must report no previous element");
    }

    @Test
    void emptyIterator_behavesAccordingToContract() {
        // GIVEN
        ListIterator<Object> iterator = (ListIterator<Object>) factory.newInstance(Object.class, jsonObject, resolver);
        // WHEN / THEN
        assertThrows(NoSuchElementException.class, iterator::next, "Calling next() on an empty iterator should throw NoSuchElementException");
        assertThrows(NoSuchElementException.class, iterator::previous, "Calling previous() on an empty iterator should throw NoSuchElementException");
        // The iterator's add, remove and set operations are unsupported
        assertThrows(UnsupportedOperationException.class, () -> iterator.add(new Object()), "add() should be unsupported on the empty iterator");
        assertThrows(UnsupportedOperationException.class, iterator::remove, "remove() should be unsupported on the empty iterator");
        assertThrows(UnsupportedOperationException.class, () -> iterator.set(new Object()), "set() should be unsupported on the empty iterator");
    }

    @Test
    void multipleCalls_returnSameSingletonInstance() {
        // GIVEN
        ListIterator<Object> first = (ListIterator<Object>) factory.newInstance(Object.class, jsonObject, resolver);
        ListIterator<Object> second = (ListIterator<Object>) factory.newInstance(Object.class, jsonObject, resolver);
        // THEN
        assertSame(first, second, "EmptyListIteratorFactory should return the singleton empty iterator");
    }

    /**
     *  Basic functionality – verifies non‑null iterator and its index state **
     */
    @ParameterizedTest(name = "[{index}] c={0}, jObj={1}, resolver={2}")
    @MethodSource("basicFunctionalityProvider")
    void basicFunctionality(Class<?> c, JsonObject jObj, Resolver r) {
        Object result = factory.newInstance(c, jObj, r);
        assertNotNull(result, "Result must not be null");
        assertTrue(result instanceof ListIterator, "Result must be a ListIterator");
        @SuppressWarnings("unchecked")
        ListIterator<Object> it = (ListIterator<Object>) result;
        assertFalse(it.hasNext(), "Iterator must report hasNext() == false");
        assertFalse(it.hasPrevious(), "Iterator must report hasPrevious() == false");
        assertEquals(0, it.nextIndex(), "nextIndex() must be 0 for an empty iterator");
        assertEquals(-1, it.previousIndex(), "previousIndex() must be -1 for an empty iterator");
    }

    /**
     *  Iterator contract verification – exception throwing for unsupported ops **
     */
    @ParameterizedTest(name = "[{index}] operation={0}")
    @MethodSource("iteratorContractProvider")
    void iteratorContractVerification(String operation, Class<?> c) {
        @SuppressWarnings("unchecked")
        ListIterator<Object> it = (ListIterator<Object>) factory.newInstance(c, new JsonObject(), resolver);
        switch(operation) {
            case "next" ->
                assertThrows(NoSuchElementException.class, it::next, "Calling next() on empty iterator must throw NoSuchElementException");
            case "previous" ->
                assertThrows(NoSuchElementException.class, it::previous, "Calling previous() on empty iterator must throw NoSuchElementException");
            case "remove" ->
                assertThrows(UnsupportedOperationException.class, it::remove, "remove() must be unsupported");
            case "set" ->
                assertThrows(UnsupportedOperationException.class, () -> it.set(new Object()), "set(Object) must be unsupported");
            case "add" ->
                assertThrows(UnsupportedOperationException.class, () -> it.add(new Object()), "add(Object) must be unsupported");
            default ->
                fail("Unknown operation: " + operation);
        }
    }

    /**
     *  Singleton verification – two calls return the identical instance **
     */
    @Test
    void singletonInstanceVerification() {
        ListIterator<Object> first = (ListIterator<Object>) factory.newInstance(ArrayList.class, new JsonObject(), resolver);
        ListIterator<Object> second = (ListIterator<Object>) factory.newInstance(ArrayList.class, new JsonObject(), resolver);
        assertSame(first, second, "Both calls must return the same singleton ListIterator instance");
    }

    /**
     *  Iterator navigation consistency – state does not change after calls **
     */
    @Test
    void iteratorNavigationConsistency() {
        ListIterator<Object> it = (ListIterator<Object>) factory.newInstance(HashMap.class, new JsonObject(), resolver);
        // invoke hasNext/hasPrevious a few times – should stay unchanged
        assertFalse(it.hasNext());
        assertFalse(it.hasPrevious());
        assertFalse(it.hasNext());
        assertFalse(it.hasPrevious());
        assertEquals(0, it.nextIndex(), "nextIndex must remain 0");
        assertEquals(-1, it.previousIndex(), "previousIndex must remain -1");
    }

    /**
     *  forEachRemaining must never invoke the consumer **
     */
    @Test
    void forEachRemainingDoesNotInvokeConsumer() {
        ListIterator<Object> it = (ListIterator<Object>) factory.newInstance(ArrayList.class, new JsonObject(), resolver);
        Counter counter = new Counter();
        Consumer<Object> consumer = e -> counter.increment();
        // No elements – consumer should never be called
        it.forEachRemaining(consumer);
        assertEquals(0, counter.getCount(), "Consumer must not be invoked for an empty iterator");
    }

    /**
     *  Resolver independence – even a resolver that throws must be ignored **
     */
    @Test
    void resolverIndependence() {
        // Resolver that would throw if any method were called – we do not set up any stubbing
        Resolver explodingResolver = mock(Resolver.class);
        // The factory must not touch the resolver, so no exception should be thrown
        ListIterator<Object> it = (ListIterator<Object>) factory.newInstance(ArrayList.class, new JsonObject(), explodingResolver);
        assertNotNull(it, "Factory must return a non‑null iterator even with a throwing resolver");
        assertFalse(it.hasNext(), "Returned iterator must be empty");
    }

    /**
     *  Primitive class handling – int.class is accepted **
     */
    @Test
    void primitiveClassHandling() {
        ListIterator<Object> it = (ListIterator<Object>) factory.newInstance(int.class, new JsonObject(), resolver);
        assertNotNull(it, "Iterator must not be null for primitive class argument");
        assertFalse(it.hasNext(), "Iterator must be empty");
    }

    /**
     *  Subclass of JsonObject handling – custom JsonObject subclass is ignored **
     */
    @Test
    void jsonObjectSubclassHandling() {
        JsonObject sub = new MyJsonObject();
        ListIterator<Object> it = (ListIterator<Object>) factory.newInstance(LinkedList.class, sub, resolver);
        assertNotNull(it, "Iterator must not be null when a JsonObject subclass is supplied");
        assertFalse(it.hasNext(), "Iterator must be empty");
    }
}
