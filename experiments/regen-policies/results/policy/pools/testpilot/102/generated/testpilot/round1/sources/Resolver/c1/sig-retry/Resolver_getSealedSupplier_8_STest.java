package com.cedarsoftware.io;

import java.util.function.Supplier;
import org.junit.Test;
import static org.junit.Assert.*;

public class Resolver_getSealedSupplier_8_STest {

    @Test
    public void testGetSealedSupplier() {
        // Act: obtain the sealed supplier twice using the static method
        Supplier<Object> supplier1 = (Supplier<Object>) Resolver.getSealedSupplier();
        Supplier<Object> supplier2 = (Supplier<Object>) Resolver.getSealedSupplier();

        // Assert: the same instance is returned each time
        assertSame("Resolver should return the same SealedSupplier instance", supplier1, supplier2);

        // Assert: invoking the supplier throws the expected exception
        try {
            supplier1.get();
            fail("Calling get() on the sealed supplier should throw IllegalStateException");
        } catch (IllegalStateException e) {
            // Verify the exception message mentions 'sealed'
            assertTrue("Exception message should contain the word 'sealed'",
                    e.getMessage() != null && e.getMessage().toLowerCase().contains("sealed"));
        } catch (Throwable t) {
            fail("Unexpected exception type thrown: " + t);
        }
    }
}
