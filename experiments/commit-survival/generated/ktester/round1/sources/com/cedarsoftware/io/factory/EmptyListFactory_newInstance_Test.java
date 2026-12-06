package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import java.util.LinkedList;
import java.util.ArrayList;
import java.util.HashSet;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmptyListFactory_newInstance_Test {

    private EmptyListFactory factory;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the factory before each test
        factory = new EmptyListFactory();
    }

    private static Stream<Arguments> provideReturnEmptyImmutableListArguments() {
        return Stream.of(// concrete List implementation with non‑null JsonObject and null resolver
        arguments(ArrayList.class, new JsonObject(), null), // all parameters null
        arguments(null, null, null));
    }

    private static Stream<Arguments> provideImmutableBehaviorArguments() {
        return Stream.of(// add() not allowed
        arguments(ArrayList.class, new JsonObject(), null, "add"), // remove() not allowed (different concrete class)
        arguments(LinkedList.class, new JsonObject(), null, "remove"));
    }

    private static Stream<Arguments> provideSingletonIdentityArguments() {
        return Stream.of(// non‑List class – still should return the empty list singleton
        arguments(ArrayList.class), arguments(HashSet.class));
    }

    private static Stream<Arguments> provideVariousClassTypesArguments() {
        return Stream.of(arguments(LinkedList.class), arguments(String.class), arguments(List.class), arguments(int[].class));
    }

    @Test
    void newInstance_returnsEmptyUnmodifiableList(@Mock JsonObject mockJsonObject, @Mock Resolver mockResolver) {
        // GIVEN
        // the actual class is irrelevant for this factory
        Class<?> targetClass = List.class;
        // WHEN
        Object result = factory.newInstance(targetClass, mockJsonObject, mockResolver);
        // THEN
        assertNotNull(result, "Result should not be null");
        assertTrue(result instanceof List, "Result should be a List");
        List<?> list = (List<?>) result;
        // The list must be empty
        assertTrue(list.isEmpty(), "List should be empty");
        // The list returned by the factory must be the same instance as Collections.emptyList()
        assertSame(Collections.emptyList(), list, "Factory should return Collections.emptyList() instance");
        // The list must be unmodifiable – attempting to add should throw UnsupportedOperationException
        assertThrows(UnsupportedOperationException.class, () -> ((List) list).add("any"));
    }

    /**
     * Group: Return empty immutable list
     * Verifies that irrespective of the supplied class, JsonObject or Resolver,
     * the factory always returns {@link Collections#emptyList()}.
     */
    @ParameterizedTest(name = "[{index}] class={0}, jsonObject={1}, resolver={2}")
    @MethodSource("provideReturnEmptyImmutableListArguments")
    void returnEmptyImmutableList(Class<?> clazz, JsonObject jsonObject, Resolver resolver) {
        Object result = factory.newInstance(clazz, jsonObject, resolver);
        assertSame(Collections.emptyList(), result, "Factory must return the singleton empty list for any combination of arguments");
    }

    /**
     * Group: Immutable behavior
     * The returned list must reject mutation operations.
     */
    @ParameterizedTest(name = "[{index}] class={0}")
    @MethodSource("provideImmutableBehaviorArguments")
    void immutableBehavior(Class<?> clazz, JsonObject jsonObject, Resolver resolver, String operation) {
        List<?> list = (List<?>) factory.newInstance(clazz, jsonObject, resolver);
        assertTrue(list.isEmpty(), "Returned list should be empty");
        // Verify the requested mutating operation throws UnsupportedOperationException
        switch(operation) {
            case "add" ->
                assertThrows(UnsupportedOperationException.class, () -> ((List) list).add("test"), "add() must be unsupported");
            case "remove" ->
                assertThrows(UnsupportedOperationException.class, () -> ((List) list).remove("test"), "remove() must be unsupported");
            default ->
                fail("Unsupported operation descriptor: " + operation);
        }
    }

    /**
     * Group: Singleton identity
     * Two successive calls with the same arguments must return the exact same object.
     */
    @ParameterizedTest(name = "[{index}] class={0}")
    @MethodSource("provideSingletonIdentityArguments")
    void singletonIdentity(Class<?> clazz) {
        Object first = factory.newInstance(clazz, new JsonObject(), null);
        Object second = factory.newInstance(clazz, new JsonObject(), null);
        assertSame(first, second, "Both calls must return the same singleton instance");
    }

    /**
     * Group: Various class types
     * The factory should ignore the supplied class type and always return the empty list.
     */
    @ParameterizedTest(name = "[{index}] class={0}")
    @MethodSource("provideVariousClassTypesArguments")
    void variousClassTypes(Class<?> clazz) {
        Object result = factory.newInstance(clazz, new JsonObject(), null);
        assertSame(Collections.emptyList(), result, "Factory must return the empty list regardless of the class argument");
    }

    /**
     * Group: Non‑null resolver handling
     * Even when a custom {@link Resolver} implementation is supplied, the result must stay unchanged.
     */
    @Test
    void nonNullResolverIsIgnored(@Mock JsonObject mockJsonObject) {
        Resolver customResolver = mock(Resolver.class);
        Object result = factory.newInstance(ArrayList.class, mockJsonObject, customResolver);
        assertSame(Collections.emptyList(), result, "A non‑null resolver must not affect the returned empty list");
    }

    /**
     * Group: JsonObject with populated data
     * The factory does not inspect the {@link JsonObject}; even a populated instance must yield
     * the empty list.
     */
    @Test
    void jsonObjectWithDataIsIgnored() {
        JsonObject populated = new JsonObject();
        populated.put("key", "value");
        Object result = factory.newInstance(ArrayList.class, populated, null);
        assertSame(Collections.emptyList(), result, "A JsonObject containing data must not change the factory outcome");
    }
}
