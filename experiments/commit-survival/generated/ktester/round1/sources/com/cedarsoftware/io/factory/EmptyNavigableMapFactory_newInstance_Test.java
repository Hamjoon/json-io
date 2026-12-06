package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import java.util.concurrent.ConcurrentSkipListMap;

@ExtendWith(MockitoExtension.class)
class EmptyNavigableMapFactory_newInstance_Test {

    private EmptyNavigableMapFactory factory;

    @Mock
    private JsonObject mockJsonObject;

    @Mock
    private Resolver mockResolver;

    @BeforeEach
    void setupBeforeEach() {
        factory = new EmptyNavigableMapFactory();
    }

    @AfterEach
    void teardownAfterEach() {
        factory = null;
    }

    /**
     * Supplies the argument combinations described in the JSON test cases.
     */
    private static Stream<Arguments> provideParametersForEmptyMap() {
        // Helper objects for cases that need a non‑null JsonObject or a special Resolver.
        JsonObject dummyJsonObject = mock(JsonObject.class);
        Resolver throwingResolver = mock(Resolver.class, invocation -> {
            throw new RuntimeException("Resolver should not be used");
        });
        return Stream.of(// Basic functionality – regular class, null JsonObject & Resolver
        Arguments.of(HashMap.class, null, null), // Null parameters – all arguments null
        Arguments.of(null, null, null), // Different class types – String.class
        Arguments.of(String.class, null, null), // Immutable map behavior – ArrayList.class (covered by same assertions)
        Arguments.of(ArrayList.class, null, null), // Singleton instance – HashMap.class again (same as first, but we will test identity separately)
        Arguments.of(HashMap.class, null, null), // Non‑null JsonObject – dummy object supplied
        Arguments.of(LinkedHashMap.class, dummyJsonObject, null), // Non‑null Resolver – mockResolver supplied
        Arguments.of(TreeMap.class, null, mock(Resolver.class)), // Primitive class type – int.class
        Arguments.of(int.class, null, null), // Resolver that throws on use – throwingResolver supplied
        Arguments.of(HashMap.class, null, throwingResolver), // Different class hierarchy – ConcurrentSkipListMap.class
        Arguments.of(ConcurrentSkipListMap.class, null, null));
    }

    @Test
    void newInstance_returnsEmptyNavigableMap() {
        // GIVEN
        Class<?> targetClass = Object.class;
        // WHEN
        Object result = factory.newInstance(targetClass, mockJsonObject, mockResolver);
        // THEN
        assertNotNull(result, "Factory should not return null");
        assertTrue(result instanceof NavigableMap, "Result should be a NavigableMap");
        @SuppressWarnings("unchecked")
        NavigableMap<Object, Object> map = (NavigableMap<Object, Object>) result;
        assertTrue(map.isEmpty(), "Returned map should be empty");
        // The map returned by Collections.emptyNavigableMap() is immutable.
        assertThrows(UnsupportedOperationException.class, () -> map.put("key", "value"), "Returned map should be unmodifiable");
    }

    /**
     * Parameterized test covering all "basic functionality" scenarios where the method is
     * expected to return an empty, immutable {@link NavigableMap}. The supplied arguments
     * vary across class types, null values and non‑null {@link JsonObject}/{@link Resolver}
     * instances.
     */
    @ParameterizedTest(name = "[{index}] class={0}, jsonObject={1}, resolver={2}")
    @MethodSource("provideParametersForEmptyMap")
    void newInstance_returnsEmptyImmutableNavigableMap(Class<?> clazz, JsonObject jsonObject, Resolver resolver) {
        // WHEN
        Object result = factory.newInstance(clazz, jsonObject, resolver);
        // THEN – result must be a non‑null, empty, immutable NavigableMap
        assertNotNull(result, "Factory should not return null");
        assertTrue(result instanceof NavigableMap, "Result should be a NavigableMap");
        @SuppressWarnings("unchecked")
        NavigableMap<Object, Object> map = (NavigableMap<Object, Object>) result;
        assertTrue(map.isEmpty(), "Returned map should be empty");
        // The map returned by Collections.emptyNavigableMap() is immutable.
        assertThrows(UnsupportedOperationException.class, () -> map.put("key", "value"), "Returned map should be unmodifiable");
        // Verify that the resolver (if a mock) was never interacted with.
        if (resolver != null && resolver == mockResolver) {
            verifyNoInteractions(mockResolver);
        }
    }

    /**
     * Verifies that repeated calls to {@code newInstance} return the very same
     * {@link NavigableMap} instance (the singleton returned by
     * {@link Collections#emptyNavigableMap()}).
     */
    @Test
    void newInstance_returnsSameSingletonInstanceOnRepeatedCalls() {
        // GIVEN
        Class<?> clazz = HashMap.class;
        // WHEN
        Object first = factory.newInstance(clazz, mockJsonObject, mockResolver);
        Object second = factory.newInstance(clazz, null, null);
        // THEN
        assertSame(first, second, "Both calls should return the identical singleton instance");
    }

    /**
     * Additional sanity check that a custom (non‑mock) Resolver implementation is never invoked.
     * The custom resolver throws an exception on any method call; the test will fail if the
     * factory ever tries to use it.
     */
    @Test
    void newInstance_ignoresResolverEvenIfItThrowsOnUse() {
        // GIVEN – a resolver that throws on any interaction (using a mock with a throwing Answer)
        Resolver explodingResolver = mock(Resolver.class, invocation -> {
            throw new RuntimeException("Resolver should not be called");
        });
        // WHEN / THEN – no exception should be thrown by the factory
        assertDoesNotThrow(() -> {
            Object result = factory.newInstance(HashMap.class, null, explodingResolver);
            assertNotNull(result);
        }, "Factory must not invoke any method on the supplied Resolver");
    }
}
