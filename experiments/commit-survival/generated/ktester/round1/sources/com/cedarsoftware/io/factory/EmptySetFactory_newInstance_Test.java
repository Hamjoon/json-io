package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import java.util.Collections;
import java.util.Set;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmptySetFactory_newInstance_Test {

    private EmptySetFactory factory;

    @Mock
    private JsonObject // not used by the method, but required for signature
    mockJsonObject;

    @Mock
    private Resolver // not used by the method, but required for signature
    mockResolver;

    @BeforeEach
    void setupBeforeEach() {
        factory = new EmptySetFactory();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required.
        factory = null;
    }

    /* --------------------------------------------------------------
     *  Helper for creating a Resolver that throws on any interaction.
     * -------------------------------------------------------------- */
    private static Resolver resolverThatThrowsIfCalled() {
        Resolver r = mock(Resolver.class, invocation -> {
            throw new IllegalStateException("Resolver should not be called");
        });
        return r;
    }

    private static Stream<Arguments> provideArgumentsForEmptySetReturn() {
        return Stream.of(// All arguments non‑null
        Arguments.of(String.class, new JsonObject(), mock(Resolver.class)), // All arguments null
        Arguments.of(null, null, null), // Different class token (List)
        Arguments.of(java.util.List.class, new JsonObject(), mock(Resolver.class)), // Different class token (Integer)
        Arguments.of(Integer.class, new JsonObject(), mock(Resolver.class)));
    }

    private static Stream<Arguments> provideClassTokensForSingletonReference() {
        return Stream.of(// primitive class token
        Arguments.of(Set.class), Arguments.of(int.class));
    }

    private static Stream<Arguments> provideVariousClassTokens() {
        return Stream.of(Arguments.of(java.util.ArrayList.class), Arguments.of(java.util.AbstractSet.class), Arguments.of(Object[].class));
    }

    @Test
    void newInstance_returnsEmptySet_andIsSingleton() {
        // GIVEN
        // any class, not used by implementation
        Class<?> targetClass = Set.class;
        // WHEN
        Object result = factory.newInstance(targetClass, mockJsonObject, mockResolver);
        // THEN
        assertNotNull(result, "Result should not be null");
        assertTrue(result instanceof Set, "Result should be a Set");
        @SuppressWarnings("unchecked")
        Set<Object> resultSet = (Set<Object>) result;
        assertTrue(resultSet.isEmpty(), "Returned set should be empty");
        assertSame(Collections.emptySet(), resultSet, "Returned set should be the singleton instance from Collections.emptySet()");
    }

    @Test
    void newInstance_returnsImmutableSet() {
        // GIVEN
        // arbitrary, not used
        Class<?> targetClass = Object.class;
        // WHEN
        Object result = factory.newInstance(targetClass, mockJsonObject, mockResolver);
        @SuppressWarnings("unchecked")
        Set<Object> resultSet = (Set<Object>) result;
        // THEN
        assertThrows(UnsupportedOperationException.class, () -> resultSet.add(new Object()), "The empty set returned should be immutable and throw UnsupportedOperationException on add()");
    }

    /* --------------------------------------------------------------
     *  Group: EmptySetFactory_newInstance_ReturnsEmptySet
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] c={0}, jObj={1}, resolver={2}")
    @MethodSource("provideArgumentsForEmptySetReturn")
    void newInstance_returnsEmptySet_andIsImmutable(Class<?> c, JsonObject jObj, Resolver resolver) {
        // WHEN
        Object result = factory.newInstance(c, jObj, resolver);
        // THEN
        assertNotNull(result, "Result must not be null");
        assertTrue(result instanceof Set, "Result must be a Set");
        @SuppressWarnings("unchecked")
        Set<Object> set = (Set<Object>) result;
        assertTrue(set.isEmpty(), "Returned set must be empty");
        assertSame(Collections.emptySet(), set, "Returned set must be the exact singleton from Collections.emptySet()");
        // Immutability check – any mutating operation must throw UnsupportedOperationException
        assertThrows(UnsupportedOperationException.class, () -> set.add(new Object()), "Empty set must be immutable");
    }

    /* --------------------------------------------------------------
     *  Group: EmptySetFactory_newInstance_IgnoresJsonObjectContent
     * -------------------------------------------------------------- */
    @Test
    void newInstance_ignoresJsonObjectContent() {
        // GIVEN – a JsonObject that contains some data
        JsonObject jsonWithData = new JsonObject();
        // The JsonObject class behaves like a Map; we can add entries using put().
        jsonWithData.put("foo", "bar");
        // WHEN
        Object result = factory.newInstance(String.class, jsonWithData, mockResolver);
        // THEN
        assertTrue(result instanceof Set, "Result must be a Set");
        @SuppressWarnings("unchecked")
        Set<Object> set = (Set<Object>) result;
        assertTrue(set.isEmpty(), "Returned set must be empty regardless of JsonObject content");
    }

    /* --------------------------------------------------------------
     *  Group: EmptySetFactory_newInstance_DoesNotInvokeResolver
     * -------------------------------------------------------------- */
    @Test
    void newInstance_doesNotInvokeResolver() {
        // GIVEN – a resolver that throws on any method call
        Resolver throwingResolver = resolverThatThrowsIfCalled();
        // WHEN – no exception should be thrown because the factory never touches the resolver
        Object result = factory.newInstance(java.util.Map.class, new JsonObject(), throwingResolver);
        // THEN
        assertTrue(result instanceof Set, "Result must be a Set");
        @SuppressWarnings("unchecked")
        Set<Object> set = (Set<Object>) result;
        assertTrue(set.isEmpty(), "Returned set must be empty");
    }

    /* --------------------------------------------------------------
     *  Group: EmptySetFactory_newInstance_ReturnsCollectionsEmptySetReference
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] c={0}")
    @MethodSource("provideClassTokensForSingletonReference")
    void newInstance_returnsExactSingletonReference(Class<?> c) {
        // WHEN
        Object result = factory.newInstance(c, null, null);
        // THEN
        assertSame(Collections.emptySet(), result, "Factory must return the exact Collections.emptySet() instance for any class token");
    }

    /* --------------------------------------------------------------
     *  Group: EmptySetFactory_newInstance_WithVariousClassTokens
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] c={0}")
    @MethodSource("provideVariousClassTokens")
    void newInstance_withVariousClassTokens_returnsEmptySet(Class<?> c) {
        // WHEN
        Object result = factory.newInstance(c, new JsonObject(), mockResolver);
        // THEN
        assertTrue(result instanceof Set, "Result must be a Set");
        @SuppressWarnings("unchecked")
        Set<Object> set = (Set<Object>) result;
        assertTrue(set.isEmpty(), "Returned set must be empty for any class token");
        assertSame(Collections.emptySet(), set, "Returned set must be the singleton empty set");
    }

    /* --------------------------------------------------------------
     *  Group: EmptySetFactory_newInstance_EmptySetBehavior
     * -------------------------------------------------------------- */
    @Test
    void emptySet_behaviourChecks() {
        // GIVEN
        Set<?> set = (Set<?>) factory.newInstance(String.class, new JsonObject(), mockResolver);
        // iterator().hasNext() == false
        assertFalse(set.iterator().hasNext(), "Iterator should have no elements");
        // toArray().length == 0
        assertEquals(0, set.toArray().length, "toArray() must return an empty array");
        // equals(Collections.emptySet()) == true
        assertEquals(Collections.emptySet(), set, "Empty set must be equal to Collections.emptySet()");
        // hashCode() == Collections.emptySet().hashCode()
        assertEquals(Collections.emptySet().hashCode(), set.hashCode(), "Hash code must match that of Collections.emptySet()");
    }
}
