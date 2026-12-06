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
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class EmptyIteratorFactory_newInstance_Test {

    private EmptyIteratorFactory factory;

    @Mock
    private JsonObject // not used by the method, but required for signature
    jsonObject;

    @Mock
    private Resolver // protected constructor – use a mock instead of real instance
    resolver;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh factory before each test
        factory = new EmptyIteratorFactory();
    }

    /**
     * Provides the combinations described in the "newInstance_normalParameters" group.
     */
    private static Stream<Arguments> normalParameterProvider() {
        // Using Mockito mocks for JsonObject – the actual content does not matter.
        JsonObject emptyMock = org.mockito.Mockito.mock(JsonObject.class);
        JsonObject nonEmptyMock = org.mockito.Mockito.mock(JsonObject.class);
        return Stream.of(// {} case
        arguments(ArrayList.class, emptyMock), // {"someKey":"someValue"} case
        arguments(String.class, nonEmptyMock));
    }

    @Test
    void newInstance_returnsEmptyIterator() {
        // GIVEN
        // any class is acceptable; the factory ignores it
        Class<?> targetClass = Iterator.class;
        // WHEN
        Object result = factory.newInstance(targetClass, jsonObject, resolver);
        // THEN
        assertNotNull(result, "Factory should never return null");
        assertTrue(result instanceof Iterator, "Result should be an Iterator");
        Iterator<?> iterator = (Iterator<?>) result;
        assertFalse(iterator.hasNext(), "Empty iterator must have no elements");
    }

    @Test
    void newInstance_multipleCalls_returnIndependentEmptyIterators() {
        // GIVEN
        Class<?> targetClass = Iterator.class;
        // WHEN
        Iterator<?> first = (Iterator<?>) factory.newInstance(targetClass, jsonObject, resolver);
        Iterator<?> second = (Iterator<?>) factory.newInstance(targetClass, jsonObject, resolver);
        // THEN
        assertNotSame(first, second, "Each call should return a distinct iterator instance");
        assertFalse(first.hasNext(), "First iterator must be empty");
        assertFalse(second.hasNext(), "Second iterator must be empty");
    }

    /**
     * Parameterized test covering the "normal parameters" group from the JSON spec.
     */
    @ParameterizedTest(name = "{index}: class={0}, json={1}")
    @MethodSource("normalParameterProvider")
    void newInstance_normalParameters(Class<?> clazz, JsonObject jObj) {
        // WHEN
        // resolver is irrelevant
        Object result = factory.newInstance(clazz, jObj, null);
        // THEN
        assertNotNull(result, "Result must not be null");
        assertTrue(result instanceof Iterator, "Result must be an Iterator");
        Iterator<?> it = (Iterator<?>) result;
        assertFalse(it.hasNext(), "Iterator must be empty regardless of input parameters");
    }

    /**
     * Verify that null arguments are also tolerated and still produce an empty iterator.
     */
    @Test
    void newInstance_nullParameters() {
        // WHEN
        Object result = factory.newInstance(null, null, null);
        // THEN
        assertNotNull(result, "Result must not be null even when all arguments are null");
        assertTrue(result instanceof Iterator, "Result must be an Iterator");
        Iterator<?> it = (Iterator<?>) result;
        assertFalse(it.hasNext(), "Iterator must be empty when called with null arguments");
    }

    /**
     * The iterator returned by {@code Collections.emptyIterator()} must throw NoSuchElementException on {@code next()}.
     */
    @Test
    void newInstance_nextThrowsNoSuchElementException() {
        // GIVEN
        Iterator<?> iterator = (Iterator<?>) factory.newInstance(HashMap.class, jsonObject, resolver);
        // WHEN / THEN
        assertThrows(NoSuchElementException.class, iterator::next, "Calling next() on an empty iterator must throw NoSuchElementException");
    }

    /**
     * The iterator returned by {@code Collections.emptyIterator()} must throw UnsupportedOperationException on {@code remove()}.
     */
    @Test
    void newInstance_removeThrowsUnsupportedOperationException() {
        // GIVEN
        Iterator<?> iterator = (Iterator<?>) factory.newInstance(HashMap.class, jsonObject, resolver);
        // WHEN / THEN
        assertThrows(UnsupportedOperationException.class, iterator::remove, "Calling remove() on an empty iterator must throw UnsupportedOperationException");
    }

    /**
     * Verify the singleton property of {@code Collections.emptyIterator()}.
     */
    @Test
    void newInstance_singletonProperty() {
        // GIVEN
        Class<?> targetClass = ArrayList.class;
        // WHEN
        Iterator<?> first = (Iterator<?>) factory.newInstance(targetClass, jsonObject, resolver);
        Iterator<?> second = (Iterator<?>) factory.newInstance(targetClass, jsonObject, resolver);
        // THEN
        assertSame(first, second, "Two consecutive calls should return the same iterator instance (singleton)");
        assertFalse(first.hasNext(), "Singleton iterator must be empty");
    }
}
