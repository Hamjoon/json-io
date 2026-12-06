package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.util.SealableMap;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.cedarsoftware.io.SealedSupplier;

@ExtendWith(MockitoExtension.class)
class SealableMapFactory_newInstance_Test {

    private SealableMapFactory factory;

    @Mock
    private Resolver resolver;

    @Mock
    private JsonObject jsonObject;

    @BeforeEach
    void setupBeforeEach() {
        factory = new SealableMapFactory();
        // By default the resolver returns a harmless sealed‑supplier (always returns false → map is mutable).
        SealedSupplier dummySupplier = mock(SealedSupplier.class);
        when(dummySupplier.get()).thenReturn(false);
        when(resolver.getSealedSupplier()).thenReturn(dummySupplier);
    }

    @Test
    void testNewInstanceCreatesSealableMap() {
        // GIVEN – resolver is already stubbed in @BeforeEach
        // WHEN
        Object result = factory.newInstance(SealableMap.class, jsonObject, resolver);
        // THEN
        assertNotNull(result, "Factory should not return null");
        assertTrue(result instanceof SealableMap, "Result should be an instance of SealableMap");
        // Verify that the factory asked the resolver for the sealed supplier.
        verify(resolver, times(1)).getSealedSupplier();
    }

    @Test
    void testNewInstanceIgnoresJsonObject() {
        // GIVEN – a different (mock) JsonObject; resolver already stubbed.
        // WHEN
        Object result = factory.newInstance(SealableMap.class, null, resolver);
        // THEN
        assertNotNull(result);
        assertTrue(result instanceof SealableMap);
        verify(resolver, times(1)).getSealedSupplier();
    }

    /* --------------------------------------------------------------
     *  Group: newInstance returns a non‑null SealableMap instance
     * -------------------------------------------------------------- */
    @Test
    void newInstance_returnsNonNullSealableMap() {
        // GIVEN – resolver already stubbed in @BeforeEach
        // WHEN
        Object result = factory.newInstance(java.util.HashMap.class, new JsonObject(), resolver);
        // THEN
        assertNotNull(result, "Factory should not return null");
        assertTrue(result instanceof SealableMap, "Result should be an instance of SealableMap");
        verify(resolver, times(1)).getSealedSupplier();
    }

    /* --------------------------------------------------------------
     *  Group: newInstance creates an initially empty map
     * -------------------------------------------------------------- */
    @Test
    void newInstance_createsInitiallyEmptyMap() {
        // GIVEN – default supplier (returns false → mutable map)
        // WHEN
        Object result = factory.newInstance(java.util.HashMap.class, new JsonObject(), resolver);
        // THEN
        assertNotNull(result);
        assertTrue(result instanceof SealableMap);
        SealableMap<?, ?> map = (SealableMap<?, ?>) result;
        assertTrue(map.isEmpty(), "Newly created SealableMap must be empty");
    }

    /* --------------------------------------------------------------
     *  Group: newInstance respects an unsealed supplier (modifications allowed)
     * -------------------------------------------------------------- */
    @Test
    void newInstance_allowsModificationsWhenSupplierReturnsFalse() {
        // GIVEN – supplier that always returns false (map is not sealed)
        SealedSupplier mutableSupplier = mock(SealedSupplier.class);
        when(mutableSupplier.get()).thenReturn(false);
        when(resolver.getSealedSupplier()).thenReturn(mutableSupplier);
        // WHEN
        @SuppressWarnings("unchecked")
        SealableMap<String, String> map = (SealableMap<String, String>) factory.newInstance(java.util.HashMap.class, new JsonObject(), resolver);
        // THEN – put/get should work without exception
        assertDoesNotThrow(() -> map.put("key", "value"));
        assertEquals("value", map.get("key"));
    }

    /* --------------------------------------------------------------
     *  Group: newInstance respects a sealed supplier (modifications prohibited)
     * -------------------------------------------------------------- */
    @Test
    void newInstance_prohibitsModificationsWhenSupplierReturnsTrue() {
        // GIVEN – supplier that always returns true (map is sealed)
        SealedSupplier sealedSupplier = mock(SealedSupplier.class);
        when(sealedSupplier.get()).thenReturn(true);
        when(resolver.getSealedSupplier()).thenReturn(sealedSupplier);
        // WHEN
        @SuppressWarnings("unchecked")
        SealableMap<String, String> map = (SealableMap<String, String>) factory.newInstance(java.util.HashMap.class, new JsonObject(), resolver);
        // THEN – any mutating operation must throw IllegalStateException
        assertThrows(IllegalStateException.class, () -> map.put("key", "value"));
    }

    /* --------------------------------------------------------------
     *  Group: newInstance with null resolver throws NullPointerException
     * -------------------------------------------------------------- */
    @Test
    void newInstance_nullResolver_throwsNPE() {
        // GIVEN a null resolver
        Resolver nullResolver = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> factory.newInstance(java.util.HashMap.class, new JsonObject(), nullResolver));
    }

    /* --------------------------------------------------------------
     *  Group: newInstance with resolver returning null supplier throws NullPointerException
     * -------------------------------------------------------------- */
    @Test
    void newInstance_resolverReturnsNullSupplier_throwsNPE() {
        // GIVEN – resolver returns null
        when(resolver.getSealedSupplier()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> factory.newInstance(java.util.HashMap.class, new JsonObject(), resolver));
    }

    /* --------------------------------------------------------------
     *  Group: newInstance ignores the class parameter (different class still works)
     * -------------------------------------------------------------- */
    @Test
    void newInstance_ignoresClassParameter() {
        // GIVEN – any class (String.class) is supplied
        // WHEN
        Object result = factory.newInstance(String.class, new JsonObject(), resolver);
        // THEN
        assertNotNull(result);
        assertTrue(result instanceof SealableMap, "Result must still be a SealableMap regardless of the class argument");
    }

    /* --------------------------------------------------------------
     *  Group: newInstance propagates resolver exception
     * -------------------------------------------------------------- */
    @Test
    void newInstance_resolverThrowsException_propagatesIt() {
        // GIVEN – resolver throws when getSealedSupplier() is called
        when(resolver.getSealedSupplier()).thenThrow(new IllegalStateException("resolver failure"));
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> factory.newInstance(java.util.HashMap.class, new JsonObject(), resolver));
        assertEquals("resolver failure", ex.getMessage());
    }
}
