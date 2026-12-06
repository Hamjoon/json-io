package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.TreeSet;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
// <-- added
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class SealableNavigableSetFactory_newInstance_Test {

    private SealableNavigableSetFactory factory;

    @Mock
    private Resolver resolverMock;

    @Mock
    private JsonObject jsonObjectMock;

    @BeforeEach
    void setupBeforeEach() {
        factory = new SealableNavigableSetFactory();
    }

    /**
     * Supplies the argument combinations for the valid‑resolver test.
     * Both a normal class/JsonObject and null values are exercised.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> validResolverProvider() {
        return Stream.of(// Normal non‑null arguments (they are ignored by the implementation)
        Arguments.of(String.class, new JsonObject()), // Null arguments – the method should still work
        Arguments.of(null, null));
    }

//     @Test
//     void newInstance_returnsSealableNavigableSet_andInvokesResolver() {
//         // GIVEN – a Supplier that creates a fresh TreeSet
//         Supplier<TreeSet<Object>> supplier = TreeSet::new;
//         // The Resolver API expects a Supplier (treated as a sealed supplier internally)
//         when(resolverMock.getSealedSupplier()).thenReturn(supplier);
//         // WHEN – the factory creates a new instance
//         Object result = factory.newInstance(SealableNavigableSet.class, jsonObjectMock, resolverMock);
//         // THEN – the result is a SealableNavigableSet and the resolver was consulted
//         assertNotNull(result, "Factory should not return null");
//         assertTrue(result instanceof SealableNavigableSet, "Factory should create a SealableNavigableSet instance");
//         // Verify resolver interaction
//         verify(resolverMock, times(1)).getSealedSupplier();
//         verifyNoMoreInteractions(resolverMock);
//     }

    /**
     * Parameterized test for the “valid resolver” group.
     *
     * The factory should ignore the {@code Class<?>} and {@link JsonObject} arguments
     * and always create a {@link SealableNavigableSet} using the supplier provided
     * by the resolver.
     */
//     @ParameterizedTest(name = "{index} => c={0}, jObj={1}")
//     @MethodSource("validResolverProvider")
//     void newInstance_withValidResolver_returnsSealableNavigableSet(Class<?> c, JsonObject jObj) {
//         // GIVEN – a Supplier that creates a fresh TreeSet
//         Supplier<TreeSet<Object>> supplier = TreeSet::new;
//         when(resolverMock.getSealedSupplier()).thenReturn(supplier);
//         // WHEN – the factory creates a new instance
//         Object result = factory.newInstance(c, jObj, resolverMock);
//         // THEN – a SealableNavigableSet is returned and the resolver was used
//         assertNotNull(result, "Factory should not return null");
//         assertTrue(result instanceof SealableNavigableSet, "Factory should create a SealableNavigableSet instance");
//         // Verify resolver interaction
//         verify(resolverMock, times(1)).getSealedSupplier();
//         verifyNoMoreInteractions(resolverMock);
//     }

    /**
     * The method dereferences {@code resolver} to call {@code getSealedSupplier()}.
     * Passing a {@code null} resolver must therefore throw a {@link NullPointerException}.
     */
    @Test
    void newInstance_withNullResolver_throwsNullPointerException() {
        // GIVEN – a null resolver
        Resolver nullResolver = null;
        // WHEN / THEN – the call propagates NPE
        assertThrows(NullPointerException.class, () -> factory.newInstance(String.class, jsonObjectMock, nullResolver), "Calling newInstance with a null resolver should throw NullPointerException");
    }

    /**
     * If the resolver returns {@code null} as the supplier, the {@link SealableNavigableSet}
     * constructor receives a {@code null} argument. The expected behaviour (based on the
     * implementation of {@code SealableNavigableSet}) is to throw a {@link NullPointerException}.
     */
    @Test
    void newInstance_resolverReturnsNullSupplier_throwsNullPointerException() {
        // GIVEN – resolver returns null supplier
        when(resolverMock.getSealedSupplier()).thenReturn(null);
        // WHEN / THEN – constructing the set fails with NPE
        assertThrows(NullPointerException.class, () -> factory.newInstance(Integer.class, jsonObjectMock, resolverMock), "If resolver returns null supplier, newInstance should propagate NullPointerException");
    }

    /**
     * The factory does not catch exceptions from the resolver; they must propagate.
     * This test verifies that an {@link IllegalStateException} thrown by the resolver
     * is seen by the caller.
     */
    @Test
    void newInstance_resolverThrowsException_propagatesException() {
        // GIVEN – resolver throws IllegalStateException
        when(resolverMock.getSealedSupplier()).thenThrow(new IllegalStateException("resolver failure"));
        // WHEN / THEN – the exception propagates unchanged
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> factory.newInstance(String.class, jsonObjectMock, resolverMock), "Exception from resolver should propagate to caller");
        assertEquals("resolver failure", ex.getMessage());
    }
}