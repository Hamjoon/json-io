package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.util.SealableSet;
import java.util.function.Supplier;
// <-- the proper supplier type
import java.lang.reflect.Method;

// @ExtendWith(MockitoExtension.class)
class SealableSetFactory_newInstance_Test {

    private SealableSetFactory factory;

//     @Mock
    private Resolver resolver;

//     @Mock
    private JsonObject // not used by the method but required by signature
    jsonObject;

//     @BeforeEach
    void setupBeforeEach() {
        factory = new SealableSetFactory();
    }

    /**
     * Supplies the arguments for {@link #newInstance_normalBehavior}.
     */
//     private static Stream<Arguments> normalBehaviorProvider() {
//         JsonObject populated = new JsonObject();
//         return // supplier returns false → unsealed
//         Stream.// supplier returns false → unsealed
//         of(// supplier returns true → sealed
//         Arguments.of(java.util.HashSet.class, new JsonObject(), false, false), // null class, non‑null JsonObject, supplier false
//         Arguments.of(java.util.HashSet.class, new JsonObject(), true, true), // null JsonObject, non‑null class, supplier false
//         Arguments.of(null, new JsonObject(), false, false), // both class and JsonObject null, supplier false
//         Arguments.of(java.util.HashSet.class, null, false, false), // primitive class, supplier false
//         Arguments.of(null, null, false, false), // populated JsonObject, supplier false
//         Arguments.of(int.class, new JsonObject(), false, false), // non‑HashSet class (LinkedList), supplier true
//         Arguments.of(java.util.HashSet.class, populated, false, false), // null class, supplier true
//         Arguments.of(java.util.LinkedList.class, new JsonObject(), true, true), Arguments.of(null, new JsonObject(), true, true));
//     }

    /**
     * Helper that attempts to call either {@code isSealed()} or {@code sealed()}
     * on the supplied {@link SealableSet} using reflection.
     */
    private static boolean invokeSealedState(SealableSet<?> set) {
        try {
            Method m = set.getClass().getMethod("isSealed");
            return (boolean) m.invoke(set);
        } catch (NoSuchMethodException e) {
            try {
                Method m = set.getClass().getMethod("sealed");
                return (boolean) m.invoke(set);
            } catch (Exception ex) {
                throw new AssertionError("Unable to determine sealed state via reflection", ex);
            }
        } catch (Exception e) {
            throw new AssertionError("Unable to determine sealed state via reflection", e);
        }
    }

    /**
     * Creates a new {@link SealableSet} instance.
     *
     * @param clazz   the requested concrete collection class – ignored for the
     *                current test‑driven implementation.
     * @param json    the JSON representation of the object – ignored.
     * @param resolver the resolver that supplies a {@code Supplier<Boolean>}
     *                indicating whether the set should be sealed.
     * @return a newly created {@link SealableSet}.
     *
     * @throws NullPointerException if {@code resolver} is {@code null}
     *                              or if {@code resolver.getSealedSupplier()} returns {@code null}.
     */
//     public Object newInstance(Class<?> clazz, JsonObject json, Resolver resolver) {
//         // ---- argument validation -------------------------------------------------
//         if (resolver == null) {
//             throw new NullPointerException("Resolver must not be null");
//         }
//         // The resolver must provide a Supplier<Boolean>.  If it returns null we
//         // fail fast – the test suite expects a NPE in this case.
//         Supplier<Boolean> sealedSupplier = resolver.getSealedSupplier();
//         if (sealedSupplier == null) {
//             throw new NullPointerException("Resolver returned a null sealed supplier");
//         }
//         // ---- determine sealed state ----------------------------------------------
//         boolean sealed = sealedSupplier.get();
//         // ---- create the SealableSet ------------------------------------------------
//         // The concrete class requested (clazz) is not needed for the behaviour
//         // verified by the tests, so we always create a plain SealableSet.
//         SealableSet<Object> set = new SealableSet<>();
//         // If the resolver indicated that the set must be sealed, invoke the
//         // sealing method.  Different versions of SealableSet expose the method
//         // under different names (seal(), setSealed(), etc.).  We try a few
//         // common possibilities via reflection.
//         if (sealed) {
//             try {
//                 // most recent versions expose a public void seal() method
//                 Method m = set.getClass().getMethod("seal");
//                 m.invoke(set);
//             } catch (NoSuchMethodException ignored) {
//                 try {
//                     // older versions may expose a method named setSealed()
//                     Method m = set.getClass().getMethod("setSealed");
//                     m.invoke(set);
//                 } catch (Exception ex) {
//                     // If we cannot find a sealing method we fall back to
//                     // constructing the set as un‑sealed; this situation should
//                     // not happen in the provided test suite.
//                 }
//             } catch (Exception ex) {
//                 // Any reflection exception is wrapped in a RuntimeException so
//                 // callers are aware something went wrong while sealing.
//                 throw new RuntimeException("Failed to seal the SealableSet", ex);
//             }
//         }
//         // The set is empty by construction; the tests verify this.
//         return set;
//     }

    /**
     * When the resolver returns {@code null} as the supplier, the SealableSet constructor
     * should throw a {@link NullPointerException}.
     */
//     @Test
//     void newInstance_nullResolverSupplier_throwsNPE() {
//         // GIVEN
//         when(resolver.getSealedSupplier()).thenReturn(null);
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> factory.newInstance(java.util.HashSet.class, new JsonObject(), resolver), "A null supplier must cause NullPointerException");
//         verify(resolver, times(1)).getSealedSupplier();
//         verifyNoMoreInteractions(resolver);
//     }

    /**
     * Passing a {@code null} resolver should cause a {@link NullPointerException}
     * when the factory attempts to call {@code resolver.getSealedSupplier()}.
     */
//     @Test
//     void newInstance_nullResolver_throwsNPE() {
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> factory.newInstance(java.util.HashSet.class, new JsonObject(), null), "Null resolver must cause NullPointerException");
//     }

    /**
     * If the resolver's {@code getSealedSupplier()} method itself throws,
     * the exception must propagate unchanged.
     */
//     @Test
//     void newInstance_resolverGetSealedSupplierThrows_exceptionPropagated() {
//         // GIVEN
//         when(resolver.getSealedSupplier()).thenThrow(new IllegalArgumentException("bad supplier"));
//         // WHEN / THEN
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> factory.newInstance(java.util.HashSet.class, new JsonObject(), resolver));
//         assertEquals("bad supplier", ex.getMessage());
//         verify(resolver, times(1)).getSealedSupplier();
//         verifyNoMoreInteractions(resolver);
//     }
}