package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.function.Supplier;

/**
 * Tests for {@link Resolver#getSealedSupplier()}.
 */
public class Resolver_getSealedSupplier_8_STest {

    @Test
    public void testGetSealedSupplier() {
        // Arrange: create a fresh Resolver instance.
        Resolver resolver = new Resolver();

        // Act: obtain the sealed supplier.
        Supplier<Object> sealedSupplier = resolver.getSealedSupplier();

        // Assert: the supplier must be non‑null.
        assertNotNull("Resolver#getSealedSupplier() should never return null", sealedSupplier);

        // The default sealed supplier supplied by Resolver is expected to refuse
        // instantiation of sealed classes.  According to json‑io's contract it
        // throws an IllegalStateException with a message containing the word
        // "sealed".  Verify that behaviour.
        try {
            sealedSupplier.get();
            fail("Expected IllegalStateException when invoking the default sealed supplier");
        } catch (IllegalStateException ex) {
            // Verify that the exception message mentions "sealed".
            assertThat("Exception message should mention sealed", ex.getMessage(),
                    Matchers.containsString("sealed"));
        }
    }
}
