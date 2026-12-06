package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.SealableList;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.function.Supplier;
import java.lang.reflect.Field;

public class SealableListFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() throws Exception {
        // Arrange – create a mock Resolver that returns a known Supplier
        Resolver resolver = Mockito.mock(Resolver.class);
        Supplier<Object> supplied = () -> new Object();
        Mockito.when(resolver.getSealedSupplier()).thenReturn(supplied);

        SealableListFactory factory = new SealableListFactory();
        JsonObject jObj = new JsonObject();

        // Act – invoke the method under test
        Object result = factory.newInstance(java.util.List.class, jObj, resolver);

        // Assert – result is a non‑null SealableList
        assertNotNull("Factory should not return null", result);
        assertTrue("Result should be an instance of SealableList", result instanceof SealableList);

        // Verify that the resolver was consulted exactly once
        Mockito.verify(resolver, Mockito.times(1)).getSealedSupplier();

        // Verify that the SealableList holds the same Supplier supplied by the resolver
        Field supplierField = result.getClass().getDeclaredField("sealedSupplier");
        supplierField.setAccessible(true);
        Object actualSupplier = supplierField.get(result);
        assertSame("SealableList should contain the supplier from resolver", supplied, actualSupplier);
    }
}
