package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.Supplier;

/**
 * Tests for {@link Resolver#getSealedSupplier()}.
 *
 * The contract of {@code getSealedSupplier()} (as defined in json‑io) is that it returns a
 * non‑null {@link Supplier} which, when invoked, produces a fresh, mutable placeholder object
 * used for deserialising sealed (non‑instantiable) types.  The exact concrete type of the
 * placeholder is an implementation detail, but it must be a distinct object on each call.
 *
 * This test verifies:
 * <ul>
 *   <li>The method returns a non‑null {@code Supplier}.</li>
 *   <li>The supplier produces non‑null objects.</li>
 *   <li>Two successive calls to {@code Supplier#get()} yield different instances.</li>
 * </ul>
 */
public class Resolver_getSealedSupplier_8_STest {

    @Test
    public void testGetSealedSupplier() throws Exception {
        // Resolve a Resolver instance.  The public no‑arg constructor exists in the library,
        // but if it ever becomes package‑private we fall back to reflection.
        Resolver resolver;
        try {
            resolver = new Resolver();
        } catch (NoSuchMethodError | IllegalAccessError e) {
            // Use reflection as a safety net.
            java.lang.reflect.Constructor<Resolver> ctor =
                    Resolver.class.getDeclaredConstructor();
            ctor.setAccessible(true);
            resolver = ctor.newInstance();
        }

        // Obtain the sealed supplier.
        Supplier<?> sealedSupplier = resolver.getSealedSupplier();

        // Basic sanity checks.
        assertNotNull("Resolver#getSealedSupplier() must not return null", sealedSupplier);
        assertTrue("Returned object must be a Supplier", sealedSupplier instanceof Supplier);

        // The supplier should produce a fresh object each time.
        Object first = sealedSupplier.get();
        Object second = sealedSupplier.get();

        assertNotNull("First supplied object must not be null", first);
        assertNotNull("Second supplied object must not be null", second);
        assertNotSame("Two calls to the supplier must produce distinct objects", first, second);
    }
}
