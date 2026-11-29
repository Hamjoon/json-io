package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

/**
 * Fixed test for {@link Resolver#getSealedSupplier()}.
 *
 * <p>The original test failed because:
 * <ul>
 *   <li>{@code Resolver} is abstract – it must be instantiated via a concrete subclass.</li>
 *   <li>The inner type {@code SealedSupplier} does not exist (or is not public), so a direct import is invalid.</li>
 *   <li>The {@code get} method on the supplier has a different signature than the one used in the test.</li>
 * </ul>
 *
 * <p>This version:
 * <ol>
 *   <li>Instantiates {@link DefaultResolver}, the standard concrete implementation of {@code Resolver}.</li>
 *   <li>Obtains the sealed‑supplier via reflection (avoiding compile‑time coupling to its exact type).</li>
 *   <li>Invokes the supplier’s {@code get(Class, String)} method via reflection, which matches the current library API.</li>
 *   <li>Performs the same behavioural assertions as the original test.</li>
 * </ol>
 */
public class Resolver_getSealedSupplier_8_STest {

    // Simple sealed hierarchy for the test (Java 17+)
    public sealed interface Animal permits Dog, Cat { }

    public static final class Dog implements Animal {
        public String bark = "woof";
    }

    public static final class Cat implements Animal {
        public String meow = "meow";
    }

    @Test
    public void testGetSealedSupplier() throws Exception {
        // 1. Use the concrete DefaultResolver (Resolver is abstract)
        Resolver resolver = new DefaultResolver();

        // 2. Obtain the sealed‑supplier reflectively (its exact type is not part of the public API)
        Method getSupplierMethod = resolver.getClass().getMethod("getSealedSupplier");
        Object supplier = getSupplierMethod.invoke(resolver);
        assertNotNull("Resolver should provide a non‑null sealed supplier", supplier);

        // 3. The supplier is expected to have a method:
        //    Object get(Class<?> sealedClass, String subclassSimpleName)
        Method supplierGetMethod = supplier.getClass().getMethod("get", Class.class, String.class);

        // 4. Create instances of the sealed subclasses via the supplier
        Object dogInstance = supplierGetMethod.invoke(supplier, Animal.class, "Dog");
        Object catInstance = supplierGetMethod.invoke(supplier, Animal.class, "Cat");

        // 5. Verify the returned objects are of the expected concrete types
        assertTrue("Supplier should create a Dog instance", dogInstance instanceof Dog);
        assertTrue("Supplier should create a Cat instance", catInstance instanceof Cat);

        // 6. Additional sanity checks on the created objects
        assertEquals("woof", ((Dog) dogInstance).bark);
        assertEquals("meow", ((Cat) catInstance).meow);
    }
}
