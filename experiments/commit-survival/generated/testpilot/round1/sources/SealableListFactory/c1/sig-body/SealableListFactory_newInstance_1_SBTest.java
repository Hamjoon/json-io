package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.SealableList;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SealableListFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() throws Exception {
        // Arrange – create a mock Resolver that returns a known Supplier
        @SuppressWarnings("unchecked")
        Supplier<Object> expectedSupplier = Mockito.mock(Supplier.class);
        Resolver mockResolver = Mockito.mock(Resolver.class);
        Mockito.when(mockResolver.getSealedSupplier()).thenReturn(expectedSupplier);

        JsonObject dummyJson = new JsonObject(); // contents are irrelevant for this factory

        // Act – invoke the factory
        SealableListFactory factory = new SealableListFactory();
        Object result = factory.newInstance(java.util.List.class, dummyJson, mockResolver);

        // Assert – result must be a SealableList and must contain the supplied Supplier
        assertNotNull("Factory returned null", result);
        assertTrue("Result is not a SealableList", result instanceof SealableList);

        SealableList<?> sealableList = (SealableList<?>) result;

        // The list should be empty initially
        assertTrue("New SealableList should be empty", sealableList.isEmpty());

        // Use reflection to obtain the private sealedSupplier field
        Field supplierField = SealableList.class.getDeclaredField("sealedSupplier");
        supplierField.setAccessible(true);
        Object actualSupplier = supplierField.get(sealableList);

        assertSame("SealableList does not contain the expected sealed supplier",
                expectedSupplier, actualSupplier);
    }
}
