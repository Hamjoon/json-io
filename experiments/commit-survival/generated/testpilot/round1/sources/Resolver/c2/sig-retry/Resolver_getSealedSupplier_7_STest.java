package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import java.util.function.Supplier;
import static org.junit.Assert.*;

public class Resolver_getSealedSupplier_7_STest {

    @Test
    public void testGetSealedSupplier() {
        // Arrange: create a concrete Resolver instance via an anonymous subclass
        Resolver resolver = new Resolver() {};

        // Act: obtain the sealed supplier
        Supplier<?> supplier = resolver.getSealedSupplier();

        // Assert: the supplier itself must not be null
        assertNotNull("Resolver#getSealedSupplier() returned null", supplier);

        // The supplier should be the same instance on repeated calls (cached)
        Supplier<?> secondCall = resolver.getSealedSupplier();
        assertSame("Resolver#getSealedSupplier() should return a cached instance", supplier, secondCall);

        // The supplier must produce a non‑null JsonObject when invoked
        Object supplied = supplier.get();
        assertNotNull("Supplier#get() returned null", supplied);
        assertTrue("Supplier#get() should return a JsonObject", supplied instanceof JsonObject);

        // The produced JsonObject should be empty (no fields) by default
        JsonObject jsonObject = (JsonObject) supplied;
        assertTrue("The JsonObject produced by the sealed supplier should be empty", jsonObject.isEmpty());
    }
}
