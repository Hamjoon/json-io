package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import java.util.Collections;
import java.util.Map;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.HashMap;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class EmptyMapFactory_newInstance_Test {

    @Mock
    JsonObject // not used by the method but required by signature
    jsonObjectMock;

    @Mock
    Resolver // not used by the method but required by signature
    resolverMock;

    private EmptyMapFactory factory;

    @BeforeEach
    void setupBeforeEach() {
        factory = new EmptyMapFactory();
    }

    /**
     * Supplies a matrix of argument combinations as described in the JSON test
     * specification. The content of {@link JsonObject} (including {@code null}) is
     * irrelevant because the factory ignores it.
     */
    private static Stream<Arguments> provideArgumentCombinations() {
        // Use a Mockito mock for Resolver – the factory never calls any methods on it.
        Resolver noopResolver = mock(Resolver.class);
        JsonObject emptyJson = new JsonObject();
        return Stream.of(// All non‑null
        Arguments.of(HashMap.class, emptyJson, noopResolver), // Class null
        Arguments.of(null, emptyJson, noopResolver), // JsonObject null
        Arguments.of(HashMap.class, null, noopResolver), // Resolver null
        Arguments.of(HashMap.class, emptyJson, null), // All null
        Arguments.of(null, null, null), // Different concrete Map class
        Arguments.of(java.util.TreeMap.class, emptyJson, noopResolver), // Non‑Map class
        Arguments.of(String.class, emptyJson, noopResolver), // Array class
        Arguments.of(int[].class, emptyJson, noopResolver), // Void type
        Arguments.of(void.class, emptyJson, noopResolver));
    }

    @Test
    void newInstance_returnsSingletonEmptyMap() {
        // GIVEN – the factory is ready (set up in @BeforeEach)
        // WHEN
        Object result = factory.newInstance(Object.class, jsonObjectMock, resolverMock);
        // THEN
        assertNotNull(result, "Result should not be null");
        assertTrue(result instanceof Map, "Result should be a Map");
        @SuppressWarnings("unchecked")
        Map<Object, Object> map = (Map<Object, Object>) result;
        assertTrue(map.isEmpty(), "Map should be empty");
        // Collections.emptyMap() returns a singleton, so the same instance should be returned
        assertSame(Collections.emptyMap(), map, "Should return the Collections.emptyMap() singleton");
    }

    @Test
    void emptyMap_isUnmodifiable() {
        // GIVEN
        Object result = factory.newInstance(Object.class, jsonObjectMock, resolverMock);
        @SuppressWarnings("unchecked")
        Map<Object, Object> map = (Map<Object, Object>) result;
        // WHEN / THEN
        assertThrows(UnsupportedOperationException.class, () -> map.put("key", "value"), "Empty map should be unmodifiable");
    }

    @ParameterizedTest(name = "newInstance with c={0}, jObj={1}, resolver={2}")
    @MethodSource("provideArgumentCombinations")
    void newInstance_ignoresArgumentsAndReturnsEmptyImmutableMap(Class<?> c, JsonObject jObj, Resolver resolver) {
        // WHEN
        Object result = factory.newInstance(c, jObj, resolver);
        // THEN
        assertNotNull(result, "Result should never be null");
        assertTrue(result instanceof Map, "Result must be a Map");
        @SuppressWarnings("unchecked")
        Map<Object, Object> map = (Map<Object, Object>) result;
        assertTrue(map.isEmpty(), "Returned map must be empty");
        assertSame(Collections.emptyMap(), map, "Factory must return the Collections.emptyMap() singleton");
        // Verify immutability
        assertAll("immutability checks", () -> assertThrows(UnsupportedOperationException.class, () -> map.put("k", "v"), "put should fail"), () -> assertThrows(UnsupportedOperationException.class, () -> map.remove("k"), "remove should fail"), () -> assertThrows(UnsupportedOperationException.class, () -> map.clear(), "clear should fail"));
    }

    @Test
    void newInstance_returnsSameInstanceOnRepeatedCalls() {
        // GIVEN
        Resolver resolver = mock(Resolver.class);
        JsonObject json = new JsonObject();
        // WHEN
        Map<?, ?> first = (Map<?, ?>) factory.newInstance(HashMap.class, json, resolver);
        Map<?, ?> second = (Map<?, ?>) factory.newInstance(HashMap.class, json, resolver);
        // THEN
        assertSame(first, second, "Two calls with identical arguments must return the same singleton instance");
    }

    @Test
    void returnedMap_behavesLikeStandardEmptyMap() {
        // GIVEN
        Map<?, ?> map = (Map<?, ?>) factory.newInstance(Object.class, jsonObjectMock, resolverMock);
        Map<?, ?> stdEmpty = Collections.emptyMap();
        // THEN – basic contract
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
        // GIVEN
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
