package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.SealedSupplier;
import com.cedarsoftware.util.SealableMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class SealableMapFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() throws Exception {
        // ------------------------------------------------------------
        // Arrange
        // ------------------------------------------------------------
        // Create a map that we know will be returned by the sealed supplier
        Map<String, String> expectedMap = new HashMap<>();
        expectedMap.put("hello", "world");

        // json‑io expects a SealedSupplier, not a plain java.util.function.Supplier
        SealedSupplier<Map<String, String>> sealedSupplier = () -> expectedMap;

        // Mock the Resolver so that it hands the factory the supplier we created
        Resolver resolver = Mockito.mock(Resolver.class);
        Mockito.when(resolver.getSealedSupplier()).thenReturn(sealedSupplier);

        // JsonObject is not used by the factory – a mock is sufficient
        JsonObject jsonObject = Mockito.mock(JsonObject.class);

        // The concrete class argument is irrelevant for the current implementation
        Class<?> targetClass = Map.class;

        SealableMapFactory factory = new SealableMapFactory();

        // ------------------------------------------------------------
        // Act
        // ------------------------------------------------------------
        Object result = factory.newInstance(targetClass, jsonObject, resolver);

        // ------------------------------------------------------------
        // Assert
        // ------------------------------------------------------------
        // The factory must return a SealableMap instance
        assertNotNull("Factory returned null", result);
        assertTrue("Result is not a SealableMap", result instanceof SealableMap);

        // Verify that the sealed supplier stored inside the SealableMap is the one
        // supplied by the resolver. The field name in json‑io is "sealedSupplier".
        Field supplierField = result.getClass().getDeclaredField("sealedSupplier");
        supplierField.setAccessible(true);
        @SuppressWarnings("unchecked")
        SealedSupplier<Map<String, String>> actualSupplier =
                (SealedSupplier<Map<String, String>>) supplierField.get(result);

        // The supplier should be the exact instance we provided
        assertSame("Sealed supplier is not the one from the resolver", sealedSupplier, actualSupplier);

        // Invoking the supplier should yield the expected map
        Map<String, String> suppliedMap = actualSupplier.get();
        assertSame("Supplier did not return the expected map instance", expectedMap, suppliedMap);
        assertEquals("Supplied map does not contain expected entry", "world", suppliedMap.get("hello"));
    }
}
