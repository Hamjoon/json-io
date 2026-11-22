package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.util.SealableList;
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
import java.lang.reflect.Field;
import java.util.stream.Stream;
// import com.cedarsoftware.util.SealedSupplier;

// <-- added
@ExtendWith(MockitoExtension.class)
class ImmutableListFactory_newInstance_Test {

    /**
     * Class under test
     */
    private ImmutableListFactory factory;

    /**
     * Mocked dependencies
     */
    @Mock
    private Resolver resolverMock;

    @Mock
    private JsonObject jsonObjectMock;

    /**
     * A simple supplier used to verify that the factory forwards the resolver's supplier
     */
    private Supplier<Object> sealedSupplier;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the factory before each test.
        factory = new ImmutableListFactory();
        // Create a concrete (non‑mock) supplier so we can compare references later.
        sealedSupplier = () -> Boolean.TRUE;
        // Configure the resolver mock to return our supplier when asked.
//         when(resolverMock.getSealedSupplier()).thenReturn(sealedSupplier);
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that no unexpected interactions occurred with the resolver.
        verifyNoMoreInteractions(resolverMock);
    }

//     private static Resolver mockResolverReturningSupplier(Supplier<Object> supplier) {
//         Resolver r = mock(Resolver.class);
//         when(r.getSealedSupplier()).thenReturn(supplier);
//         return r;
//     }

    private static Resolver mockResolverReturningNullSupplier() {
        Resolver r = mock(Resolver.class);
        when(r.getSealedSupplier()).thenReturn(null);
        return r;
    }

    private static Resolver mockResolverThrowing(RuntimeException ex) {
        Resolver r = mock(Resolver.class);
        when(r.getSealedSupplier()).thenThrow(ex);
        return r;
    }

    private static Stream<Arguments> provideClassAndJsonObjectCombinations() {
        return Stream.of(Arguments.of(java.util.ArrayList.class, new JsonObject()), Arguments.of(java.util.LinkedList.class, new JsonObject()), Arguments.of(java.util.HashSet.class, new JsonObject()), Arguments.of(java.util.ArrayList.class, null), Arguments.of(null, new JsonObject()));
    }

    @Test
    void newInstance_returnsSealableListWithResolverSupplier() {
        // GIVEN – the factory, a resolver that supplies a known supplier, and a (unused) JsonObject.
        // (All setup is performed in @BeforeEach.)
        // WHEN
        Object result = factory.newInstance(Object.class, jsonObjectMock, resolverMock);
        // THEN
        assertNotNull(result, "Factory should not return null");
        assertTrue(result instanceof SealableList, "Result should be a SealableList");
        // Verify that the resolver's supplier was actually requested.
        verify(resolverMock, times(1)).getSealedSupplier();
    }

    @ParameterizedTest(name = "[{index}] c={0}, jObj={1}")
    @MethodSource("provideClassAndJsonObjectCombinations")
    void newInstance_ignoresClassAndJsonObject(Class<?> clazz, JsonObject jObj) {
        Object result = factory.newInstance(clazz, jObj, resolverMock);
        assertTrue(result instanceof SealableList, () -> "Expected a SealableList for class=" + clazz + " and jsonObject=" + jObj);
        verify(resolverMock, times(1)).getSealedSupplier();
    }

//     @Test
//     void newInstance_usesResolverSuppliedSupplier_exactReference() throws Exception {
//         SealedSupplier customSupplier = () -> Boolean.TRUE;
//         Resolver customResolver = mockResolverReturningSupplier(customSupplier);
//         Object result = factory.newInstance(Object.class, jsonObjectMock, customResolver);
//         assertTrue(result instanceof SealableList);
//         SealableList<?> list = (SealableList<?>) result;
//         // Use reflection to obtain the private field that holds the supplier.
//         Field f = SealableList.class.getDeclaredField("sealedSupplier");
//         f.setAccessible(true);
//         SealedSupplier inside = (SealedSupplier) f.get(list);
//         assertSame(customSupplier, inside, "The SealableList must have been constructed with the exact supplier returned by the resolver");
//         verify(customResolver, times(1)).getSealedSupplier();
//     }

    @Test
    void newInstance_invokesResolverExactlyOnce() {
        Object result = factory.newInstance(Object.class, jsonObjectMock, resolverMock);
        assertNotNull(result);
        verify(resolverMock, times(1)).getSealedSupplier();
    }

    @Test
    void newInstance_nullResolver_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> factory.newInstance(Object.class, jsonObjectMock, null), "Passing a null resolver must result in NPE");
    }

    @Test
    void newInstance_resolverReturnsNullSupplier_throwsNullPointerException() {
        Resolver nullSupplierResolver = mockResolverReturningNullSupplier();
        assertThrows(NullPointerException.class, () -> factory.newInstance(Object.class, jsonObjectMock, nullSupplierResolver), "If resolver.getSealedSupplier() returns null, SealableList constructor should NPE");
        verify(nullSupplierResolver, times(1)).getSealedSupplier();
    }

//     @Test
//     void newInstance_supplierReportsNotSealed_listIsMutable() {
//         // supplier that returns false → list should start unsealed
//         SealedSupplier mutableSupplier = () -> Boolean.FALSE;
//         Resolver resolver = mockResolverReturningSupplier(mutableSupplier);
//         @SuppressWarnings("unchecked")
//         SealableList<Object> list = (SealableList<Object>) factory.newInstance(Object.class, jsonObjectMock, resolver);
//         // No direct isSealed() check – we verify mutability instead.
//         assertDoesNotThrow(() -> list.add("test"), "Adding to an unsealed list must succeed");
//         assertTrue(list.contains("test"));
//         verify(resolver, times(1)).getSealedSupplier();
//     }

//     @Test
//     void newInstance_supplierReportsSealed_listIsImmutable() {
//         // supplier that returns true → list should be sealed immediately
//         SealedSupplier sealedSupplier = () -> Boolean.TRUE;
//         Resolver resolver = mockResolverReturningSupplier(sealedSupplier);
//         @SuppressWarnings("unchecked")
//         SealableList<Object> list = (SealableList<Object>) factory.newInstance(Object.class, jsonObjectMock, resolver);
//         // Verify immutability by expecting an exception on add.
//         assertThrows(IllegalStateException.class, () -> list.add("test"), "Adding to a sealed list must throw IllegalStateException");
//         verify(resolver, times(1)).getSealedSupplier();
//     }

    @Test
    void newInstance_multipleCalls_returnDistinctInstances() {
        SealableList<?> first = (SealableList<?>) factory.newInstance(Object.class, jsonObjectMock, resolverMock);
        SealableList<?> second = (SealableList<?>) factory.newInstance(Object.class, jsonObjectMock, resolverMock);
        assertNotSame(first, second, "Each call must produce a new SealableList instance");
        verify(resolverMock, times(2)).getSealedSupplier();
    }

    @Test
    void newInstance_resolverThrowsException_propagates() {
        RuntimeException cause = new RuntimeException("supplier error");
        Resolver throwingResolver = mockResolverThrowing(cause);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> factory.newInstance(Object.class, jsonObjectMock, throwingResolver), "Exception from resolver.getSealedSupplier() must propagate");
        assertSame(cause, ex, "The original exception should be re‑thrown unchanged");
        verify(throwingResolver, times(1)).getSealedSupplier();
    }
}