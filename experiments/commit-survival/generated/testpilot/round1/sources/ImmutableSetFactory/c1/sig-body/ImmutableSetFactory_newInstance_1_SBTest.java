package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.util.SealableSet;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Set;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class ImmutableSetFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() throws Exception {
        // Arrange
        ImmutableSetFactory factory = new ImmutableSetFactory();

        JsonObject mockJson = Mockito.mock(JsonObject.class);
        Resolver mockResolver = Mockito.mock(Resolver.class);

        // a sentinel supplier that we can later verify
        Supplier<Object> sentinelSupplier = () -> "sealed-value";
        Mockito.when(mockResolver.getSealedSupplier()).thenReturn(sentinelSupplier);

        // Act
        Object result = factory.newInstance(Set.class, mockJson, mockResolver);

        // Assert that the returned object is a SealableSet
        assertTrue("Result should be an instance of SealableSet", result instanceof SealableSet);

        // Use reflection to verify that the internal sealedSupplier is the one we supplied
        Field supplierField = result.getClass().getDeclaredField("sealedSupplier");
        supplierField.setAccessible(true);
        Object fieldValue = supplierField.get(result);

        assertSame("Sealed supplier inside SealableSet should be the sentinel supplier",
                sentinelSupplier, fieldValue);
    }
}
