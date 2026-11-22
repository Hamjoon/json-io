package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.*;
import java.time.DayOfWeek;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import com.cedarsoftware.util.convert.Converter;
import java.util.concurrent.ConcurrentMap;

@ExtendWith(MockitoExtension.class)
class MapResolver_readWithFactoryIfExists_Test {

    private MapResolver mapResolver;

    private ReadOptions readOptions;

    private ReferenceTracker references;

    @Mock
    private Converter // mocked dependency
    converter;

    /**
     * Helper class used to obtain a ParameterizedType for {@code Map<String,Integer>}
     */
    private static class GenericHolder {

        Map<String, Integer> map;
    }

    @BeforeEach
    void setupBeforeEach() {
        // MapResolver's constructor is protected but the test resides in the same package,
        // so it is accessible.  All dependencies are mocked by Mockito.
        mapResolver = new MapResolver(readOptions, references, converter);
    }

    @AfterEach
    void teardownAfterEach() {
        mapResolver = null;
    }

    /* -------------------------------------------------------------
     * Helper to obtain a ParameterizedType for Map<String,Integer>
     * ------------------------------------------------------------- */
    private static Type mapStringIntegerType() {
        try {
            Field f = GenericHolder.class.getDeclaredField("map");
            // returns ParameterizedType Map<String,Integer>
            return f.getGenericType();
        } catch (NoSuchFieldException e) {
            throw new RuntimeException(e);
        }
    }

    static Stream<Arguments> basicBehaviorProvider() {
        return Stream.of(// Both arguments null
        Arguments.of(null, null, "Both arguments are null – method should simply return null without throwing."), // Non‑null map instance with a null component type
        Arguments.of(new HashMap<>(), null, "Non‑null map instance with a null component type – still returns null."), // Null object with a concrete Type argument
        Arguments.of(null, String.class, "Null object with a concrete Type argument – method ignores the type and returns null."), // Valid map object and a Type representing Map
        Arguments.of(new HashMap<>(), Map.class, "Valid map object and a Type representing Map – method does not perform any custom reading and returns null."), // Non‑map object (String) with an unrelated Type
        Arguments.of("some string", Integer.class, "Non‑map object (String) with an unrelated Type – method still returns null, confirming no branch based on object type."));
    }

    static Stream<Arguments> diverseMapProvider() {
        // Proxy implementing Map
        Map proxyMap = (Map) Proxy.newProxyInstance(Map.class.getClassLoader(), new Class[] { Map.class }, (proxy, method, args) -> null);
        return Stream.of(// TreeMap with SortedMap type
        Arguments.of(new TreeMap<>(), SortedMap.class, "TreeMap instance with a super‑interface type (SortedMap) – method should still return null."), // EnumMap with its concrete class as component type
        Arguments.of(new EnumMap<>(DayOfWeek.class), EnumMap.class, "EnumMap (key enum type DayOfWeek) with its concrete class as the component type – expect null."), // Immutable empty map
        Arguments.of(Collections.emptyMap(), Map.class, "Immutable empty map from Collections with Map.class – method returns null."), // Unmodifiable wrapper around a HashMap
        Arguments.of(Collections.unmodifiableMap(new HashMap<>()), Map.class, "Unmodifiable wrapper around a HashMap with Map.class – still returns null."), // ConcurrentHashMap with its concurrent super‑interface
        Arguments.of(new ConcurrentHashMap<>(), ConcurrentMap.class, "ConcurrentHashMap instance with its concurrent super‑interface – method should not attempt custom reading."), // LinkedHashMap preserving insertion order
        Arguments.of(new LinkedHashMap<>(), Map.class, "LinkedHashMap preserving insertion order, supplied with Map.class – expected null."), // Legacy Hashtable
        Arguments.of(new Hashtable<>(), Map.class, "Legacy Hashtable with Map.class – method returns null."), // WeakHashMap (uses weak keys)
        Arguments.of(new WeakHashMap<>(), Map.class, "WeakHashMap (uses weak keys) with Map.class – still null."), // IdentityHashMap (reference‑equality keys)
        Arguments.of(new IdentityHashMap<>(), Map.class, "IdentityHashMap (reference‑equality keys) with Map.class – method should ignore and return null."), // Dynamic proxy implementing Map
        Arguments.of(proxyMap, Map.class, "Dynamic proxy implementing Map – verifies that even proxy objects are not specially handled."), // HashMap with a ParameterizedType representing Map<String,Integer>
        Arguments.of(new HashMap<>(), mapStringIntegerType(), "HashMap with a ParameterizedType representing Map<String,Integer> – method still returns null."), // HashMap with an unrelated class (Integer) as component type
        Arguments.of(new HashMap<>(), Integer.class, "Valid map but component type is an unrelated class (Integer) – confirms type is ignored."), // Map with an array type as component type
        Arguments.of(new HashMap<>(), String[].class, "Map with an array type as component type – method does not attempt array handling and returns null."), // Map with a completely unrelated collection type (EnumSet)
        Arguments.of(new HashMap<>(), EnumSet.class, "Map with a completely unrelated collection type (EnumSet) – still null."));
    }

    /* -------------------------------------------------------------
     * Tests for readWithFactoryIfExists
     * ------------------------------------------------------------- */
    @Test
    void readWithFactoryIfExists_returnsNull_forNonNullArguments() {
        Object dummy = new Object();
        // any concrete Type works
        Type type = String.class;
        Object result = mapResolver.readWithFactoryIfExists(dummy, type);
        assertNull(result, "readWithFactoryIfExists should return null when no factory is present");
    }

    @Test
    void readWithFactoryIfExists_returnsNull_whenBothArgumentsAreNull() {
        Object result = mapResolver.readWithFactoryIfExists(null, null);
        assertNull(result, "readWithFactoryIfExists should return null when both arguments are null");
    }

    /* -------------------------------------------------------------
     * Parameterized test – basic behavior (no custom reader)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("basicBehaviorProvider")
    void readWithFactoryIfExists_basicBehavior(Object o, Type compType, String description) {
        // Act
        Object result = mapResolver.readWithFactoryIfExists(o, compType);
        // Assert
        assertNull(result, description);
    }

    /* -------------------------------------------------------------
     * Parameterized test – diverse map implementations and type variations
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("diverseMapProvider")
    void readWithFactoryIfExists_diverseMaps(Object o, Type compType, String description) {
        // Act
        Object result = mapResolver.readWithFactoryIfExists(o, compType);
        // Assert
        assertNull(result, description);
    }
}
