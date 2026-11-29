package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.Resolver.SealedSupplier;
import org.junit.Test;
import static org.junit.Assert.*;

public class Resolver_getSealedSupplier_8_STest {

    // Simple sealed hierarchy for the test (Java 17+)
    public sealed interface Animal permits Dog, Cat { }

    public final static class Dog implements Animal {
        public String bark = "woof";
    }

    public final static class Cat implements Animal {
        public String meow = "meow";
    }

    @Test
    public void testGetSealedSupplier() {
        // Arrange: create a Resolver instance
        Resolver resolver = new Resolver();

        // Act: obtain the sealed supplier
        SealedSupplier supplier = resolver.getSealedSupplier();

        // Assert: supplier is not null
        assertNotNull("Resolver should provide a non‑null SealedSupplier", supplier);

        // Use the supplier to create instances of the sealed subclasses
        Object dogInstance = supplier.get(Animal.class, "Dog");
        Object catInstance = supplier.get(Animal.class, "Cat");

        // Verify the returned objects are of the expected concrete types
        assertTrue("Supplier should create a Dog instance", dogInstance instanceof Dog);
        assertTrue("Supplier should create a Cat instance", catInstance instanceof Cat);

        // Additional sanity checks on the created objects
        assertEquals("woof", ((Dog) dogInstance).bark);
        assertEquals("meow", ((Cat) catInstance).meow);
    }
}
