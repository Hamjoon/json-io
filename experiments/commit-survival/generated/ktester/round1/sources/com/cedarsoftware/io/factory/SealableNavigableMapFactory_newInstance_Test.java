package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
// ← correct import
// import com.cedarsoftware.util.SealedSupplier;

@ExtendWith(MockitoExtension.class)
class SealableNavigableMapFactory_newInstance_Test {

    private SealableNavigableMapFactory factory;

    @Mock
    private Resolver // mocked dependency
    resolver;

    // the stubbed supplier
    private Supplier<Map<Object, Object>> sealedSupplier;

    /**
     * Separate test class for the scenario where {@code resolver} itself is {@code null}.
     * This class does not use the after‑each verification logic of the main test class.
     */
    @ExtendWith(MockitoExtension.class)
    class SealableNavigableMapFactory_nullResolver_Test {

        private SealableNavigableMapFactory factory;

        @BeforeEach
        void setup() {
            factory = new SealableNavigableMapFactory();
        }

        @Test
        void testResolverIsNullThrowsNPE() {
            // GIVEN
            Resolver nullResolver = null;
            Class<?> targetClass = Map.class;
            JsonObject jsonObject = new JsonObject();
            // WHEN / THEN
            assertThrows(NullPointerException.class, () -> factory.newInstance(targetClass, jsonObject, nullResolver), "Passing a null resolver must result in NPE");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh factory for each test
        factory = new SealableNavigableMapFactory();
        // Prepare a concrete Supplier that the factory should receive from the resolver
        Supplier<Map<Object, Object>> treeMapSupplier = TreeMap::new;
        // Wrap it as a SealedSupplier (the type expected by the Resolver)
        sealedSupplier = toSealed(treeMapSupplier);
        // Stub the resolver to return our sealed supplier when asked
//         when(resolver.getSealedSupplier()).thenReturn(sealedSupplier);
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that the resolver interaction was exactly what we expected
        verify(resolver, times(1)).getSealedSupplier();
        verifyNoMoreInteractions(resolver);
    }

    private static Stream<Arguments> normalBehaviorProvider() {
        // case 1 – supplier returns an empty HashMap
        Supplier<Map<Object, Object>> emptySupplier = () -> new HashMap<>();
        // case 2 – supplier returns a pre‑populated HashMap with a single entry
        Supplier<Map<Object, Object>> populatedSupplier = () -> {
            Map<Object, Object> m = new HashMap<>();
            m.put("key", "value");
            return m;
        };
        return Stream.of(Arguments.of("Empty HashMap supplied", emptySupplier, Collections.emptyMap()), Arguments.of("Pre‑populated HashMap supplied", populatedSupplier, Collections.singletonMap("key", "value")));
    }

    private static Stream<Arguments> supplierVariationsProvider() {
        // TreeMap with two entries – natural order a, b
        Supplier<Map<Object, Object>> treeMapSupplier = () -> {
            TreeMap<String, Integer> tm = new TreeMap<>();
            tm.put("b", 2);
            tm.put("a", 1);
            @SuppressWarnings("unchecked")
            Map<Object, Object> raw = (Map) tm;
            return raw;
        };
        Map<Object, Object> treeMapExpected = new LinkedHashMap<>();
        treeMapExpected.put("a", 1);
        treeMapExpected.put("b", 2);
        List<Object> treeMapKeyOrder = Arrays.asList("a", "b");
        // HashMap allowing null key/value
        Supplier<Map<Object, Object>> nullEntrySupplier = () -> {
            Map<Object, Object> m = new HashMap<>();
            m.put(null, null);
            return m;
        };
        Map<Object, Object> nullEntryExpected = Collections.singletonMap(null, null);
        return Stream.of(Arguments.of("TreeMap supplier with natural ordering", treeMapSupplier, treeMapExpected, treeMapKeyOrder), Arguments.of("HashMap supplier with null key/value", nullEntrySupplier, nullEntryExpected, null));
    }

    /* -----------------------------------------------------------------------
     *  Helper – convert a generic {@link Supplier} into a {@link SealedSupplier}
     * ----------------------------------------------------------------------- */
//     private static SealedSupplier toSealed(Supplier<Map<Object, Object>> supplier) {
//         return new SealedSupplier() {
// 
//             @Override
//             public Map<Object, Object> get() {
//                 return supplier.get();
//             }
//         };
//     }

    @Test
    void testNewInstanceCreatesSealableNavigableMapWithResolverSupplier() {
        // GIVEN
        // not used by the factory
        Class<?> targetClass = SealableNavigableMap.class;
        // not used by the factory
        JsonObject jsonObject = null;
        // WHEN
        Object result = factory.newInstance(targetClass, jsonObject, resolver);
        // THEN
        assertNotNull(result, "Factory should not return null");
        assertTrue(result instanceof SealableNavigableMap, "Factory should create an instance of SealableNavigableMap");
        @SuppressWarnings("unchecked")
        SealableNavigableMap<Object, Object> map = (SealableNavigableMap<Object, Object>) result;
        assertTrue(map.isEmpty(), "Newly created SealableNavigableMap should be empty");
        // Put a value and ensure it is stored – this proves the underlying map was created
        map.put("key", "value");
        assertEquals("value", map.get("key"), "SealableNavigableMap should store and retrieve values");
    }

    /* -----------------------------------------------------------------------
     *  Normal behaviour – empty map and pre‑populated map
     * ----------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("normalBehaviorProvider")
    void testNormalBehavior(String description, Supplier<Map<Object, Object>> supplier, Map<Object, Object> expectedContent) {
        // GIVEN
        when(resolver.getSealedSupplier()).thenReturn(toSealed(supplier));
        // ignored by factory
        Class<?> targetClass = Map.class;
        // ignored by factory
        JsonObject jsonObject = new JsonObject();
        // WHEN
        Object result = factory.newInstance(targetClass, jsonObject, resolver);
        // THEN
        assertNotNull(result, "Factory must not return null");
        assertTrue(result instanceof SealableNavigableMap, "Result should be a SealableNavigableMap");
        @SuppressWarnings("unchecked")
        SealableNavigableMap<Object, Object> map = (SealableNavigableMap<Object, Object>) result;
        assertEquals(expectedContent, map, description);
    }

    /* -----------------------------------------------------------------------
     *  Edge cases – null class / null JsonObject (resolver still non‑null)
     * ----------------------------------------------------------------------- */
    @Test
    void testEdgeCase_NullClassAndJsonObject() {
        // GIVEN
        when(resolver.getSealedSupplier()).thenReturn(toSealed(() -> new HashMap<>()));
        Class<?> targetClass = null;
        JsonObject jsonObject = null;
        // WHEN
        Object result = factory.newInstance(targetClass, jsonObject, resolver);
        // THEN
        assertNotNull(result);
        assertTrue(result instanceof SealableNavigableMap);
        @SuppressWarnings("unchecked")
        SealableNavigableMap<Object, Object> map = (SealableNavigableMap<Object, Object>) result;
        assertTrue(map.isEmpty(), "Map should be empty when supplier provides an empty map");
    }

    /* -----------------------------------------------------------------------
     *  Supplier variations – different map implementations and null entries
     * ----------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("supplierVariationsProvider")
    void testSupplierVariations(String description, Supplier<Map<Object, Object>> supplier, Map<Object, Object> expectedContent, List<Object> expectedKeyOrder) {
        // GIVEN
        when(resolver.getSealedSupplier()).thenReturn(toSealed(supplier));
        Class<?> targetClass = Map.class;
        JsonObject jsonObject = new JsonObject();
        // WHEN
        @SuppressWarnings("unchecked")
        SealableNavigableMap<Object, Object> map = (SealableNavigableMap<Object, Object>) factory.newInstance(targetClass, jsonObject, resolver);
        // THEN
        assertEquals(expectedContent, map, "Map content must match supplier's map");
        // For navigable maps we also verify natural ordering when applicable
        if (expectedKeyOrder != null) {
            List<Object> actualOrder = new ArrayList<>(map.keySet());
            assertEquals(expectedKeyOrder, actualOrder, "Key ordering should follow the underlying map's natural order");
        }
    }

    /* -----------------------------------------------------------------------
     *  Exception propagation – supplier throws
     * ----------------------------------------------------------------------- */
    @Test
    void testExceptionPropagation_SupplierThrows() {
        // GIVEN
        Supplier<Map<Object, Object>> explodingSupplier = () -> {
            throw new IllegalStateException("supplier failure");
        };
        when(resolver.getSealedSupplier()).thenReturn(toSealed(explodingSupplier));
        Class<?> targetClass = Map.class;
        JsonObject jsonObject = new JsonObject();
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> factory.newInstance(targetClass, jsonObject, resolver), "Factory should let supplier exceptions propagate");
        assertEquals("supplier failure", ex.getMessage());
    }

    /* -----------------------------------------------------------------------
     *  Supplier returns null – expect NullPointerException from SealableNavigableMap ctor
     * ----------------------------------------------------------------------- */
    @Test
    void testSupplierReturnsNullMap() {
        // GIVEN
        Supplier<Map<Object, Object>> nullMapSupplier = () -> null;
        when(resolver.getSealedSupplier()).thenReturn(toSealed(nullMapSupplier));
        Class<?> targetClass = Map.class;
        JsonObject jsonObject = new JsonObject();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> factory.newInstance(targetClass, jsonObject, resolver), "Constructor should throw NPE when supplier returns null");
    }

    /* -----------------------------------------------------------------------
     *  Ignored parameters – class and JsonObject values are irrelevant
     * ----------------------------------------------------------------------- */
    @Test
    void testIgnoredParameters_VariousValues() {
        // GIVEN
        when(resolver.getSealedSupplier()).thenReturn(toSealed(() -> new HashMap<>()));
        // non‑null, but ignored
        Class<?> targetClass = TreeMap.class;
        // could contain data, but ignored
        JsonObject jsonObject = new JsonObject();
        // WHEN
        Object result = factory.newInstance(targetClass, jsonObject, resolver);
        // THEN
        assertNotNull(result);
        assertTrue(result instanceof SealableNavigableMap);
        @SuppressWarnings("unchecked")
        SealableNavigableMap<Object, Object> map = (SealableNavigableMap<Object, Object>) result;
        assertTrue(map.isEmpty(), "Map should be empty regardless of ignored parameters");
    }
}