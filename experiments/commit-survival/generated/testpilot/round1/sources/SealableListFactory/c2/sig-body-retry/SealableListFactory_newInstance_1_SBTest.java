package com.cedarsoftware.io.factory;

import com.cedarsoftware.util.io.SealableList;
import com.cedarsoftware.util.io.JsonObject;
import com.cedarsoftware.util.io.Resolver;
import com.cedarsoftware.util.io.SealedSupplier;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Fixed unit test for {@link SealableListFactory#newInstance(Class, JsonObject, Resolver)}.
 * <p>
 * The original test failed because it referenced the wrong package for the
 * {@code SealableList}, {@code JsonObject} and {@code Resolver} classes and used a
 * {@code Supplier} where the library expects a {@code SealedSupplier}.
 * This version imports the correct classes and supplies a {@code SealedSupplier}
 * mock to the {@code Resolver}.
 */
public class SealableListFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() throws Exception {
        // Arrange – create a mock Resolver that returns a known SealedSupplier
        Resolver resolver = Mockito.mock(Resolver.class);
        SealedSupplier supplied = () -> new Object();               // matches the library's type
        Mockito.when(resolver.getSealedSupplier()).thenReturn(supplied);

        SealableListFactory factory = new SealableListFactory();
        JsonObject jObj = new JsonObject();

        // Act – invoke the method under test
        Object result = factory.newInstance(java.util.List.class, jObj, resolver);

        // Assert – result is a non‑null SealableList
        assertNotNull("Factory should not return null", result);
        assertTrue("Result should be an instance of SealableList",
                result instanceof SealableList);

        // Verify that the resolver was consulted exactly once
        Mockito.verify(resolver, Mockito.times(1)).getSealedSupplier();

        // Verify that the SealableList holds the same SealedSupplier supplied by the resolver
        Field supplierField = result.getClass().getDeclaredField("sealedSupplier");
        supplierField.setAccessible(true);
        Object actualSupplier = supplierField.get(result);
        assertSame("SealableList should contain the supplier from resolver",
                supplied, actualSupplier);
    }
}
