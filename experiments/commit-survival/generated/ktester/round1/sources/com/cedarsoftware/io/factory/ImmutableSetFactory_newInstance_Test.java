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
import java.util.*;
import java.lang.reflect.Method;
// <-- added import
// import com.cedarsoftware.util.SealedSupplier;

// <-- added import
@ExtendWith(MockitoExtension.class)
class ImmutableSetFactory_newInstance_Test {

    private ImmutableSetFactory factory;

    @Mock
    private Resolver // mocked dependency
    resolver;

    // simple value object, no ctor args
    private JsonObject jsonObject;

    @BeforeEach
    void setupBeforeEach() {
        // instantiate the class under test
        factory = new ImmutableSetFactory();
        // JsonObject has a public no‑arg constructor
        jsonObject = new JsonObject();
        // Default stub: a SealedSupplier that creates an empty HashSet
//         SealedSupplier<Set<Object>> supplier = () -> new HashSet<>();
        when(resolver.getSealedSupplier()).thenReturn(supplier);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions for a clean state between tests
        clearInvocations(resolver);
    }

    @Test
    void newInstance_returnsSealableSetWithResolverSupplier() {
        Class<?> targetClass = Object.class;
        Object result = factory.newInstance(targetClass, jsonObject, resolver);
        assertNotNull(result, "Factory should not return null");
        assertTrue(result instanceof SealableSet, "Result should be an instance of SealableSet");
        verify(resolver, times(1)).getSealedSupplier();
    }

    /* --------------------------------------------------------------
     *  Normal behavior – the resolver supplies a Supplier<String>
     * -------------------------------------------------------------- */
//     @Test
//     @DisplayName("Normal behavior – SealableSet uses resolver's String supplier")
//     void newInstance_normalBehavior_stringSupplier() {
//         // Arrange – resolver returns a SealedSupplier that always yields "sealed"
//         SealedSupplier<String> stringSupplier = () -> "sealed";
//         when(resolver.getSealedSupplier()).thenReturn(stringSupplier);
//         // Act
//         Object result = factory.newInstance(Set.class, jsonObject, resolver);
//         // Assert
//         assertNotNull(result);
//         assertTrue(result instanceof SealableSet, "Result must be a SealableSet");
//         // invoke seal() via reflection (method is package‑private)
//         Method sealMethod = result.getClass().getDeclaredMethod("seal");
//         sealMethod.setAccessible(true);
//         sealMethod.invoke(result);
//         // obtain the supplier via reflection
//         Method getSupplierMethod = result.getClass().getMethod("getSealedSupplier");
//         @SuppressWarnings("unchecked")
//         Supplier<String> supplier = (Supplier<String>) getSupplierMethod.invoke(result);
//         assertEquals("sealed", supplier.get(), "Sealed supplier should return the string supplied by the resolver");
//         verify(resolver, times(1)).getSealedSupplier();
//     }

    /* --------------------------------------------------------------
     *  Null resolver – expect NPE when factory tries to call it
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("Null resolver should cause NullPointerException")
    void newInstance_nullResolver_throwsNPE() {
        assertThrows(NullPointerException.class, () -> factory.newInstance(Set.class, jsonObject, null), "Calling newInstance with a null resolver must throw NPE");
    }

    /* --------------------------------------------------------------
     *  Null class parameter – still creates a SealableSet
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("Null class argument still produces a SealableSet")
    void newInstance_nullClass_returnsSealableSet() {
        Object result = factory.newInstance(null, jsonObject, resolver);
        assertNotNull(result);
        assertTrue(result instanceof SealableSet);
        verify(resolver, times(1)).getSealedSupplier();
    }

    /* --------------------------------------------------------------
     *  Null JsonObject – should not affect creation
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("Null JsonObject argument still produces a SealableSet")
    void newInstance_nullJsonObject_returnsSealableSet() {
        Object result = factory.newInstance(Set.class, null, resolver);
        assertNotNull(result);
        assertTrue(result instanceof SealableSet);
        verify(resolver, times(1)).getSealedSupplier();
    }

    /* --------------------------------------------------------------
     *  Resolver returns null supplier – SealableSet constructor NPE
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("Resolver returning null supplier propagates NullPointerException")
    void newInstance_resolverReturnsNullSupplier_throwsNPE() {
        when(resolver.getSealedSupplier()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> factory.newInstance(Set.class, jsonObject, resolver), "SealableSet constructor should NPE when supplied with a null Supplier");
    }

    /* --------------------------------------------------------------
     *  Resolver supplier returns null value – set still works
     * -------------------------------------------------------------- */
//     @Test
//     @DisplayName("Supplier that returns null yields a SealableSet whose supplier returns null")
//     void newInstance_supplierReturnsNullValue() {
//         SealedSupplier<Object> nullReturningSupplier = () -> null;
//         when(resolver.getSealedSupplier()).thenReturn(nullReturningSupplier);
//         Object result = factory.newInstance(Set.class, jsonObject, resolver);
//         assertTrue(result instanceof SealableSet);
//         Method getSupplierMethod = result.getClass().getMethod("getSealedSupplier");
//         @SuppressWarnings("unchecked")
//         Supplier<Object> supplier = (Supplier<Object>) getSupplierMethod.invoke(result);
//         assertNull(supplier.get(), "The sealed supplier should return null as defined by the mock");
//     }

    /* --------------------------------------------------------------
     *  Resolver supplier throws exception – exception surfaces on get()
     * -------------------------------------------------------------- */
//     @Test
//     @DisplayName("Supplier that throws RuntimeException propagates when invoked")
//     void newInstance_supplierThrowsException() {
//         SealedSupplier<Object> throwingSupplier = () -> {
//             throw new RuntimeException("boom");
//         };
//         when(resolver.getSealedSupplier()).thenReturn(throwingSupplier);
//         Object result = factory.newInstance(Set.class, jsonObject, resolver);
//         assertTrue(result instanceof SealableSet);
//         Method getSupplierMethod = result.getClass().getMethod("getSealedSupplier");
//         @SuppressWarnings("unchecked")
//         Supplier<Object> supplier = (Supplier<Object>) getSupplierMethod.invoke(result);
//         RuntimeException ex = assertThrows(RuntimeException.class, supplier::get, "Calling the sealed supplier should propagate the RuntimeException");
//         assertEquals("boom", ex.getMessage());
//     }

    /* --------------------------------------------------------------
     *  Different class parameter (HashSet) – behaviour unchanged
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("Different class argument (HashSet) still creates a SealableSet")
    void newInstance_differentClassHashSet() {
        Object result = factory.newInstance(HashSet.class, jsonObject, resolver);
        assertTrue(result instanceof SealableSet);
        verify(resolver, times(1)).getSealedSupplier();
    }

    /* --------------------------------------------------------------
     *  Non‑Set class parameter (String) – behaviour unchanged
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("Non‑Set class argument (String) still creates a SealableSet")
    void newInstance_nonSetClassString() {
        Object result = factory.newInstance(String.class, jsonObject, resolver);
        assertTrue(result instanceof SealableSet);
        verify(resolver, times(1)).getSealedSupplier();
    }

    /* --------------------------------------------------------------
     *  JsonObject with content – should be ignored
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("JsonObject containing data does not affect SealableSet creation")
    void newInstance_jsonObjectWithData() {
        JsonObject populated = new JsonObject();
        populated.put("key1", "value1");
        populated.put("key2", 123);
        Object result = factory.newInstance(Set.class, populated, resolver);
        assertTrue(result instanceof SealableSet);
        verify(resolver, times(1)).getSealedSupplier();
    }

    /* --------------------------------------------------------------
     *  Multiple independent instances – distinct objects, same supplier
     * -------------------------------------------------------------- */
//     @Test
//     @DisplayName("Two calls produce distinct SealableSet instances sharing the same supplier")
//     void newInstance_multipleIndependentInstances() {
//         // Spy supplier to verify it is the same instance for both sets
//         SealedSupplier<Set<Object>> spySupplier = spy(new SealedSupplier<Set<Object>>() {
// 
//             @Override
//             public Set<Object> get() {
//                 return new HashSet<>();
//             }
//         });
//         when(resolver.getSealedSupplier()).thenReturn(spySupplier);
//         Object first = factory.newInstance(Set.class, jsonObject, resolver);
//         Object second = factory.newInstance(Set.class, jsonObject, resolver);
//         assertTrue(first instanceof SealableSet);
//         assertTrue(second instanceof SealableSet);
//         assertNotSame(first, second, "Each call must return a new SealableSet instance");
//         Method getSupplierMethod = first.getClass().getMethod("getSealedSupplier");
//         Object sup1 = getSupplierMethod.invoke(first);
//         Object sup2 = getSupplierMethod.invoke(second);
//         assertSame(sup1, sup2, "Both SealableSet objects should reference the same Supplier instance");
//         // Verify the resolver was asked twice (once per call)
//         verify(resolver, times(2)).getSealedSupplier();
//     }

    /* --------------------------------------------------------------
     *  Resolver supplier of different return type (Integer)
     * -------------------------------------------------------------- */
//     @Test
//     @DisplayName("Supplier returning Integer 42 is correctly exposed by SealableSet")
//     void newInstance_supplierReturnsInteger() {
//         SealedSupplier<Integer> intSupplier = () -> 42;
//         when(resolver.getSealedSupplier()).thenReturn(intSupplier);
//         Object result = factory.newInstance(Set.class, jsonObject, resolver);
//         assertTrue(result instanceof SealableSet);
//         Method getSupplierMethod = result.getClass().getMethod("getSealedSupplier");
//         @SuppressWarnings("unchecked")
//         Supplier<Integer> supplier = (Supplier<Integer>) getSupplierMethod.invoke(result);
//         assertEquals(42, supplier.get(), "The sealed supplier should return the Integer supplied by the resolver");
//     }

    /* --------------------------------------------------------------
     *  Resolver.getSealedSupplier throws exception – propagate it
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("Exception thrown by resolver.getSealedSupplier propagates from newInstance")
    void newInstance_resolverGetSupplierThrows() {
        when(resolver.getSealedSupplier()).thenThrow(new IllegalStateException("resolver failure"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> factory.newInstance(Set.class, jsonObject, resolver), "newInstance must propagate exception from resolver.getSealedSupplier");
        assertEquals("resolver failure", ex.getMessage());
    }
}