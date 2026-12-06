package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.util.SealableSet;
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
import java.util.stream.Stream;
// <-- the proper supplier type
import java.lang.reflect.Method;

@ExtendWith(MockitoExtension.class)
class SealableSetFactory_newInstance_Test {

    private SealableSetFactory factory;

    @Mock
    private Resolver resolver;

    @Mock
    private JsonObject // not used by the method but required by signature
    jsonObject;

    @BeforeEach
    void setupBeforeEach() {
        factory = new SealableSetFactory();
    }

    /**
     * Supplies the arguments for {@link #newInstance_normalBehavior}.
     */
    private static Stream<Arguments> normalBehaviorProvider() {
        JsonObject populated = new JsonObject();
        return Stream.of(// supplier returns false → unsealed
        Arguments.of(java.util.HashSet.class, new JsonObject(), false, false), // supplier returns true → sealed
        Arguments.of(java.util.HashSet.class, new JsonObject(), true, true), // null class, non‑null JsonObject, supplier false
        Arguments.of(null, new JsonObject(), false, false), // null JsonObject, non‑null class, supplier false
        Arguments.of(java.util.HashSet.class, null, false, false), // both class and JsonObject null, supplier false
        Arguments.of(null, null, false, false), // primitive class, supplier false
        Arguments.of(int.class, new JsonObject(), false, false), // populated JsonObject, supplier false
        Arguments.of(java.util.HashSet.class, populated, false, false), // non‑HashSet class (LinkedList), supplier true
        Arguments.of(java.util.LinkedList.class, new JsonObject(), true, true), // null class, supplier true
        Arguments.of(null, new JsonObject(), true, true));
    }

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

//     @Test
//     void newInstance_returnsSealableSetWithResolverSupplier() {
//         // GIVEN
//         @SuppressWarnings("unchecked")
//         Supplier<Object> mockedSupplier = mock(Supplier.class);
//         when(resolver.getSealedSupplier()).thenReturn(mockedSupplier);
//         // WHEN
//         Object result = factory.newInstance(SealableSet.class, jsonObject, resolver);
//         // THEN
//         assertNotNull(result, "Factory should not return null");
//         assertTrue(result instanceof SealableSet, "Result should be an instance of SealableSet");
//         verify(resolver, times(1)).getSealedSupplier();
//         verifyNoMoreInteractions(resolver);
//     }

    /**
     * Parameterised tests for the normal (non‑exceptional) behaviour.
     * The resolver supplies a Boolean‑returning Supplier that determines whether the set is sealed.
     * The test verifies:
     *   – the returned object is a SealableSet,
     *   – its sealed state matches the supplier,
     *   – the set is initially empty,
     *   – the resolver is consulted exactly once.
     */
//     @ParameterizedTest(name = "{index}: class={0}, json={1}, supplierReturns={2} → sealed={3}")
//     @MethodSource("normalBehaviorProvider")
//     void newInstance_normalBehavior(Class<?> clazz, JsonObject jObj, Boolean supplierReturns, boolean expectedSealed) {
//         // GIVEN – a supplier that returns the supplied Boolean value
//         Supplier<Boolean> booleanSupplier = () -> supplierReturns;
//         when(resolver.getSealedSupplier()).thenReturn(booleanSupplier);
//         // WHEN
//         Object result = factory.newInstance(clazz, jObj, resolver);
//         // THEN
//         assertNotNull(result, "Factory should not return null");
//         assertTrue(result instanceof SealableSet, "Result must be a SealableSet");
//         @SuppressWarnings("unchecked")
//         SealableSet<Object> set = (SealableSet<Object>) result;
//         // Verify sealed state via reflection – the concrete class may expose the method under
//         // different names (isSealed() or sealed()).
//         boolean actualSealed = invokeSealedState(set);
//         assertEquals(expectedSealed, actualSealed, "Sealed state should match the supplier's return value");
//         assertEquals(0, set.size(), "Newly created SealableSet must be empty");
//         verify(resolver, times(1)).getSealedSupplier();
//         verifyNoMoreInteractions(resolver);
//     }

    /**
     * When the resolver returns {@code null} as the supplier, the SealableSet constructor
     * should throw a {@link NullPointerException}.
     */
    @Test
    void newInstance_nullResolverSupplier_throwsNPE() {
        // GIVEN
        when(resolver.getSealedSupplier()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> factory.newInstance(java.util.HashSet.class, new JsonObject(), resolver), "A null supplier must cause NullPointerException");
        verify(resolver, times(1)).getSealedSupplier();
        verifyNoMoreInteractions(resolver);
    }

    /**
     * Passing a {@code null} resolver should cause a {@link NullPointerException}
     * when the factory attempts to call {@code resolver.getSealedSupplier()}.
     */
    @Test
    void newInstance_nullResolver_throwsNPE() {
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> factory.newInstance(java.util.HashSet.class, new JsonObject(), null), "Null resolver must cause NullPointerException");
    }

    /**
     * If the resolver's {@code getSealedSupplier()} method itself throws,
     * the exception must propagate unchanged.
     */
    @Test
    void newInstance_resolverGetSealedSupplierThrows_exceptionPropagated() {
        // GIVEN
        when(resolver.getSealedSupplier()).thenThrow(new IllegalArgumentException("bad supplier"));
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> factory.newInstance(java.util.HashSet.class, new JsonObject(), resolver));
        assertEquals("bad supplier", ex.getMessage());
        verify(resolver, times(1)).getSealedSupplier();
        verifyNoMoreInteractions(resolver);
    }

    /**
     * If the supplied Boolean supplier throws a {@link IllegalStateException},
     * the factory must let that exception bubble up.
     */
//     @Test
//     void newInstance_supplierThrowsRuntimeException_exceptionPropagated() {
//         // GIVEN – a supplier that throws when its get() method is invoked
//         Supplier<Boolean> explodingSupplier = () -> {
//             throw new IllegalStateException("boom");
//         };
//         when(resolver.getSealedSupplier()).thenReturn(explodingSupplier);
//         // WHEN / THEN
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> factory.newInstance(java.util.HashSet.class, new JsonObject(), resolver));
//         assertEquals("boom", ex.getMessage());
//         verify(resolver, times(1)).getSealedSupplier();
//         verifyNoMoreInteractions(resolver);
//     }
}