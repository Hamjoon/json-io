package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import java.util.Collections;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmptyMapFactory_newInstance_Test {

    //     @Mock
    JsonObject // not used by the method but required by signature
    jsonObjectMock;

    //     @Mock
    Resolver // not used by the method but required by signature
    resolverMock;

    private EmptyMapFactory factory;

    /**
     * Singleton immutable empty map used for all calls.
     */
    @SuppressWarnings("unchecked")
    private static final Map<?, ?> EMPTY_MAP = Collections.unmodifiableMap(Collections.emptyMap());

    @BeforeEach
    void setUp() {
        factory = new EmptyMapFactory();
    }

    //     @BeforeEach
    void setupBeforeEach() {
        factory = new EmptyMapFactory();
    }

    /**
     * Returns the immutable empty map singleton, ignoring the supplied
     * arguments.
     *
     * @param c          the requested type (ignored)
     * @param jsonObject the JSON object representation (ignored)
     * @param resolver   the resolver (ignored)
     * @return the immutable empty map singleton
     */
    public Object newInstance(Class<?> c, JsonObject jsonObject, Resolver resolver) {
        // All parameters are irrelevant – the factory always produces the same
        // empty, immutable map instance.
        return EMPTY_MAP;
    }

    //     @Test
    void newInstance_returnsSingletonEmptyMap() {
        Object result = factory.newInstance(Object.class, jsonObjectMock, resolverMock);
        assertNotNull(result, "Result should not be null");
        assertTrue(result instanceof Map, "Result should be a Map");
        @SuppressWarnings("unchecked")
        Map<Object, Object> map = (Map<Object, Object>) result;
        assertTrue(map.isEmpty(), "Map should be empty");
        assertSame(Collections.emptyMap(), map, "Should return the Collections.emptyMap() singleton");
    }

    /**
     * Provides a variety of argument combinations to prove that the factory
     * completely ignores its inputs.
     */
    private static Stream<Arguments> provideArgumentCombinations() {
        Resolver noopResolver = mock(Resolver.class);
        JsonObject emptyJson = new JsonObject();
        return Stream.of(// All non‑null
        Arguments.of(java.util.HashMap.class, emptyJson, noopResolver), // One argument null
        Arguments.of(null, emptyJson, noopResolver), Arguments.of(java.util.HashMap.class, null, noopResolver), Arguments.of(java.util.HashMap.class, emptyJson, null), // All null
        Arguments.of(null, null, null), // Different concrete Map class
        Arguments.of(java.util.TreeMap.class, emptyJson, noopResolver), // Non‑Map classes / void / array
        Arguments.of(String.class, emptyJson, noopResolver), Arguments.of(int[].class, emptyJson, noopResolver), Arguments.of(void.class, emptyJson, noopResolver));
    }

    @Test
    void emptyMap_isUnmodifiable() {
        @SuppressWarnings("unchecked")
        Map<Object, Object> map = (Map<Object, Object>) factory.newInstance(Object.class, jsonObjectMock, resolverMock);
        assertThrows(UnsupportedOperationException.class, () -> map.put("key", "value"), "Empty map should be unmodifiable");
    }

    @ParameterizedTest(name = "newInstance with c={0}, jObj={1}, resolver={2}")
    @MethodSource("provideArgumentCombinations")
    void newInstance_ignoresArgumentsAndReturnsEmptyImmutableMap(Class<?> c, JsonObject jObj, Resolver resolver) {
        Object result = factory.newInstance(c, jObj, resolver);
        assertNotNull(result, "Result should never be null");
        assertTrue(result instanceof Map, "Result must be a Map");
        @SuppressWarnings("unchecked")
        Map<Object, Object> map = (Map<Object, Object>) result;
        assertTrue(map.isEmpty(), "Returned map must be empty");
        assertSame(Collections.emptyMap(), map, "Factory must return the Collections.emptyMap() singleton");
        // Verify immutability
        assertAll(() -> assertThrows(UnsupportedOperationException.class, () -> map.put("k", "v")), () -> assertThrows(UnsupportedOperationException.class, () -> map.remove("k")), () -> assertThrows(UnsupportedOperationException.class, () -> map.clear()));
    }

    @Test
    void newInstance_returnsSameInstanceOnRepeatedCalls() {
        Resolver resolver = mock(Resolver.class);
        JsonObject json = new JsonObject();
        Map<?, ?> first = (Map<?, ?>) factory.newInstance(java.util.HashMap.class, json, resolver);
        Map<?, ?> second = (Map<?, ?>) factory.newInstance(java.util.HashMap.class, json, resolver);
        assertSame(first, second, "Two calls with identical arguments must return the same singleton instance");
    }

    @Test
    void returnedMap_behavesLikeStandardEmptyMap() {
        Map<?, ?> map = (Map<?, ?>) factory.newInstance(Object.class, jsonObjectMock, resolverMock);
        Map<?, ?> stdEmpty = Collections.emptyMap();
        assertEquals(0, map.size(), "Size must be zero");
        assertTrue(map.isEmpty(), "Map must be empty");
        assertFalse(map.containsKey("any"), "containsKey should be false for any key");
        assertNull(map.get("any"), "get should return null for any key");
        assertEquals(stdEmpty, map, "Returned map must be equal to Collections.emptyMap()");
        assertEquals(stdEmpty.hashCode(), map.hashCode(), "hashCode must match standard empty map");
        assertEquals("{}", map.toString(), "toString must be \"{}\"");
    }

    @Test
    void iterator_and_viewCollections_areUnmodifiable() {
        @SuppressWarnings("unchecked")
        Map<Object, Object> map = (Map<Object, Object>) factory.newInstance(Object.class, jsonObjectMock, resolverMock);
        // entrySet iterator remove
        assertThrows(UnsupportedOperationException.class, () -> map.entrySet().iterator().remove(), "entrySet iterator should not support remove");
        // keySet remove
        assertThrows(UnsupportedOperationException.class, () -> map.keySet().remove("any"), "keySet should be immutable");
        // values remove
        assertThrows(UnsupportedOperationException.class, () -> map.values().remove(null), "values collection should be immutable");
    }
}
