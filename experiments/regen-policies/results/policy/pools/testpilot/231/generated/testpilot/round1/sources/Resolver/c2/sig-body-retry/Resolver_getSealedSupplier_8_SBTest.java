package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class Resolver_getSealedSupplier_8_SBTest {

    // A simple sealed hierarchy for testing (Java 17+)
    public sealed class MySealed permits MySub { }
    public final class MySub extends MySealed { }

    @Test
    public void testGetSealedSupplier() throws Exception {
        // Arrange – create a Resolver instance via an anonymous subclass
        Resolver resolver = new Resolver() { };

        // Act – obtain the sealed‑supplier object via reflection.
        // This works whether getSealedSupplier() is static or instance‑based.
        Method getSupplierMethod = Resolver.class.getDeclaredMethod("getSealedSupplier");
        getSupplierMethod.setAccessible(true);
        Object sealedSupplier;
        if (Modifier.isStatic(getSupplierMethod.getModifiers())) {
            sealedSupplier = getSupplierMethod.invoke(null);
        } else {
            sealedSupplier = getSupplierMethod.invoke(resolver);
        }

        // Assert – the supplier must be non‑null
        assertNotNull("Resolver should provide a non‑null sealed supplier", sealedSupplier);

        // Use reflection to call the expected isSealed(Class<?>) method on the supplier
        Method isSealedMethod = sealedSupplier.getClass().getMethod("isSealed", Class.class);

        boolean sealed = (boolean) isSealedMethod.invoke(sealedSupplier, MySealed.class);
        assertTrue("SealedSupplier must recognise a sealed class", sealed);

        boolean notSealed = (boolean) isSealedMethod.invoke(sealedSupplier, String.class);
        assertFalse("SealedSupplier must recognise a non‑sealed class", notSealed);
    }
}
