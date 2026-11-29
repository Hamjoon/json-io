package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.SealableMap;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Tests for {@link SealableMapFactory#newInstance(Class, JsonObject, Resolver)}.
 */
public class SealableMapFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() {
        // ----- Arrange -------------------------------------------------------
        // Mock a Resolver that returns a known Supplier
        Resolver resolver = Mockito.mock(Resolver.class);
        @SuppressWarnings("unchecked")
        Supplier<Map<String, Integer>> supplier = Mockito.mock(Supplier.class);

        // The supplier will return a concrete HashMap when invoked
        Map<String, Integer> backingMap = new HashMap<>();
        Mockito.when(supplier.get()).thenReturn(backingMap);
        Mockito.when(resolver.getSealedSupplier()).thenReturn(supplier);

        // Mock a JsonObject – its contents are irrelevant for this factory method
        JsonObject jsonObject = Mockito.mock(JsonObject.class);

        SealableMapFactory factory = new SealableMapFactory();

        // ----- Act -----------------------------------------------------------
        Object result = factory.newInstance(Map.class, jsonObject, resolver);

        // ----- Assert --------------------------------------------------------
        // The factory must return a SealableMap instance
        assertTrue("Result should be a SealableMap", result instanceof SealableMap);

        // The returned object should behave like a normal Map
        @SuppressWarnings("unchecked")
        Map<String, Integer> map = (Map<String, Integer>) result;
        map.put("key", 42);
        assertEquals("Map should contain the inserted entry", Integer.valueOf(42), map.get("key"));

        // The supplier supplied by the resolver must have been invoked exactly once
        Mockito.verify(supplier, Mockito.times(1)).get();
    }
}
