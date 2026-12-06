package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.SealedSupplier;
import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class SealableNavigableMapFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() throws Exception {
        // Arrange – create a mock Resolver that returns a known SealedSupplier
        Resolver resolver = Mockito.mock(Resolver.class);
        SealedSupplier expectedSupplier = () -> "sealed-value";
        Mockito.when(resolver.getSealedSupplier()).thenReturn(expectedSupplier);

        // Act – invoke the factory method
        SealableNavigableMapFactory factory = new SealableNavigableMapFactory();
        Object result = factory.newInstance(Map.class, new JsonObject(), resolver);

        // Assert – the result must be a SealableNavigableMap
        assertTrue("Result should be a SealableNavigableMap", result instanceof SealableNavigableMap);
        @SuppressWarnings("unchecked")
        SealableNavigableMap<?, ?> map = (SealableNavigableMap<?, ?>) result;

        // The map should be initially empty
        assertTrue("Newly created map should be empty", map.isEmpty());

        // Verify that the sealed supplier inside the map is the one supplied by the resolver
        Field supplierField = SealableNavigableMap.class.getDeclaredField("sealedSupplier");
        supplierField.setAccessible(true);
        Object actualSupplier = supplierField.get(map);
        assertSame("Sealed supplier should be the one provided by the resolver",
                expectedSupplier, actualSupplier);
    }
}
