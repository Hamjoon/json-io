package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.SealableMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SealableMapFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() throws Exception {
        // Arrange ------------------------------------------------------------
        // Create a supplier that returns a known map instance
        Map<String, String> expectedMap = new HashMap<>();
        expectedMap.put("hello", "world");
        Supplier<Map<String, String>> supplier = () -> expectedMap;

        // Mock the Resolver to return our supplier
        Resolver resolver = Mockito.mock(Resolver.class);
        Mockito.when(resolver.getSealedSupplier()).thenReturn(supplier);

        // JsonObject is not used by the factory, can be null or a mock
        JsonObject jsonObject = Mockito.mock(JsonObject.class);

        // The class argument is irrelevant for the current implementation
        Class<?> targetClass = Map.class;

        SealableMapFactory factory = new SealableMapFactory();

        // Act ----------------------------------------------------------------
        Object result = factory.newInstance(targetClass, jsonObject, resolver);

        // Assert -------------------------------------------------------------
        // The factory must return a SealableMap instance
        assertNotNull("Factory returned null", result);
        assertTrue("Result is not a SealableMap", result instanceof SealableMap);

        // Verify that the sealed supplier stored inside the SealableMap is the one
        // supplied by the resolver.  The field is named "sealedSupplier" in the
        // json‑io source.
        Field supplierField = result.getClass().getDeclaredField("sealedSupplier");
        supplierField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Supplier<Map<String, String>> actualSupplier = (Supplier<Map<String, String>>) supplierField.get(result);

        // The supplier should be the same instance we provided
        assertSame("Sealed supplier is not the one from the resolver", supplier, actualSupplier);

        // Invoking the supplier should yield the expected map
        Map<String, String> suppliedMap = actualSupplier.get();
        assertSame("Supplier did not return the expected map instance", expectedMap, suppliedMap);
        assertEquals("Supplied map does not contain expected entry", "world", suppliedMap.get("hello"));
    }
}
