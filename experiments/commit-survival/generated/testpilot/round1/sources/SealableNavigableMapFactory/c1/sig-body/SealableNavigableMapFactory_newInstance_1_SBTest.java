package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.SealableNavigableMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.TreeMap;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SealableNavigableMapFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() throws Exception {
        // Arrange – create a mock Resolver that returns a known Supplier
        @SuppressWarnings("unchecked")
        Resolver resolver = Mockito.mock(Resolver.class);
        Supplier<TreeMap<String, String>> supplier = TreeMap::new;
        Mockito.when(resolver.getSealedSupplier()).thenReturn(supplier);

        // JsonObject is not used by the implementation, but we must supply one
        JsonObject jsonObject = new JsonObject();

        // Act – invoke the factory method
        SealableNavigableMapFactory factory = new SealableNavigableMapFactory();
        Object result = factory.newInstance(SealableNavigableMap.class, jsonObject, resolver);

        // Assert – result is a SealableNavigableMap and holds the supplied Supplier
        assertNotNull("Factory returned null", result);
        assertTrue("Result is not a SealableNavigableMap", result instanceof SealableNavigableMap);

        SealableNavigableMap<?, ?> map = (SealableNavigableMap<?, ?>) result;

        // Verify that the resolver's supplier was stored inside the map (via reflection)
        Field supplierField = map.getClass().getDeclaredField("sealedSupplier");
        supplierField.setAccessible(true);
        Object storedSupplier = supplierField.get(map);
        assertSame("The stored supplier is not the one supplied by the resolver", supplier, storedSupplier);

        // Verify basic map behaviour – the map should be empty initially
        assertTrue("Newly created map should be empty", map.isEmpty());

        // Verify that the resolver's method was indeed called
        Mockito.verify(resolver, Mockito.times(1)).getSealedSupplier();
    }
}
