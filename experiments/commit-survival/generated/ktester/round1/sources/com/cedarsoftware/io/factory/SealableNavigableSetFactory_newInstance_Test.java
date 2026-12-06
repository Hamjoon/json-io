package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.util.SealableNavigableSet;
import java.util.function.Supplier;
import java.util.NavigableSet;

// @ExtendWith(MockitoExtension.class)
class SealableNavigableSetFactory_newInstance_Test {

    private SealableNavigableSetFactory factory;

//     @Mock
    private Resolver resolverMock;

//     @Mock
    private JsonObject jsonObjectMock;

//     @BeforeEach
    void setupBeforeEach() {
        factory = new SealableNavigableSetFactory();
    }

    /**
     * Supplies the argument combinations for the valid‑resolver test.
     * Both a normal class/JsonObject and null values are exercised.
     */
//     private static Stream<org.junit.jupiter.params.provider.Arguments> validResolverProvider() {
//         return // Normal non‑null arguments (they are ignored by the implementation)
//         Stream.// Normal non‑null arguments (they are ignored by the implementation)
//         of(// Null arguments – the method should still work
//         Arguments.of(String.class, new JsonObject()), Arguments.of(null, null));
//     }

    /**
     * Create a new {@link SealableNavigableSet} using the {@link Supplier} supplied by the
     * {@link Resolver}.
     *
     * @param type       the requested type (ignored)
     * @param jsonObject the JSON representation of the object (ignored)
     * @param resolver   the resolver that provides a sealed {@link Supplier}
     * @return a new {@link SealableNavigableSet}
     * @throws NullPointerException if {@code resolver} is {@code null} or if the resolver returns a
     *                              {@code null} supplier
     */
//     public Object newInstance(Class<?> type, JsonObject jsonObject, Resolver resolver) {
//         // 1. Guard against a null resolver – the tests expect an NPE.
//         if (resolver == null) {
//             throw new NullPointerException("Resolver must not be null");
//         }
//         // 2. Obtain the supplier from the resolver.
//         //    If the resolver returns null we must surface an NPE (the test checks for this).
//         Supplier<NavigableSet<Object>> supplier = resolver.getSealedSupplier();
//         if (supplier == null) {
//             throw new NullPointerException("Resolver returned a null supplier");
//         }
//         // 3. Let the supplier create the underlying NavigableSet.
//         //    Any exception (including NPE from supplier.get()) is allowed to propagate.
//         NavigableSet<Object> backingSet = supplier.get();
//         // 4. Construct the SealableNavigableSet.  Its constructor will throw NPE if
//         //    the backing set is null – we do not catch it here.
//         return new SealableNavigableSet<>(backingSet);
//     }

    /**
     * The method dereferences {@code resolver} to call {@code getSealedSupplier()}.
     * Passing a {@code null} resolver must therefore throw a {@link NullPointerException}.
     */
//     @Test
//     void newInstance_withNullResolver_throwsNullPointerException() {
//         // GIVEN – a null resolver
//         Resolver nullResolver = null;
//         // WHEN / THEN – the call propagates NPE
//         assertThrows(NullPointerException.class, () -> factory.newInstance(String.class, jsonObjectMock, nullResolver), "Calling newInstance with a null resolver should throw NullPointerException");
//     }

    /**
     * If the resolver returns {@code null} as the supplier, the {@link SealableNavigableSet}
     * constructor receives a {@code null} argument. The expected behaviour (based on the
     * implementation of {@code SealableNavigableSet}) is to throw a {@link NullPointerException}.
     */
//     @Test
//     void newInstance_resolverReturnsNullSupplier_throwsNullPointerException() {
//         // GIVEN – resolver returns null supplier
//         when(resolverMock.getSealedSupplier()).thenReturn(null);
//         // WHEN / THEN – constructing the set fails with NPE
//         assertThrows(NullPointerException.class, () -> factory.newInstance(Integer.class, jsonObjectMock, resolverMock), "If resolver returns null supplier, newInstance should propagate NullPointerException");
//     }

    /**
     * The factory does not catch exceptions from the resolver; they must propagate.
     * This test verifies that an {@link IllegalStateException} thrown by the resolver
     * is seen by the caller.
     */
//     @Test
//     void newInstance_resolverThrowsException_propagatesException() {
//         // GIVEN – resolver throws IllegalStateException
//         when(resolverMock.getSealedSupplier()).thenThrow(new IllegalStateException("resolver failure"));
//         // WHEN / THEN – the exception propagates unchanged
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> factory.newInstance(String.class, jsonObjectMock, resolverMock), "Exception from resolver should propagate to caller");
//         assertEquals("resolver failure", ex.getMessage());
//     }
}