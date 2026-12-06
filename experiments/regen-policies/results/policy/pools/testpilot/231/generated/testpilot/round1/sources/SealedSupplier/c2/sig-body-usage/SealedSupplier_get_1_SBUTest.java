package com.cedarsoftware.io;

import com.cedarsoftware.io.SealedSupplier;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;

public class SealedSupplier_get_1_SBUTest {

    @Test
    public void testGet() throws Exception {
        // Create a SealedSupplier instance using the no‑arg constructor.
        SealedSupplier supplier = new SealedSupplier();

        // Access the private 'sealed' field via reflection and set it to true.
        Field sealedField = SealedSupplier.class.getDeclaredField("sealed");
        sealedField.setAccessible(true);
        sealedField.set(supplier, Boolean.TRUE);

        // Verify that get() returns the value we set.
        assertThat("SealedSupplier should return true when sealed field is true",
                supplier.get(), Matchers.is(Boolean.TRUE));

        // Change the field to false and verify again.
        sealedField.set(supplier, Boolean.FALSE);
        assertThat("SealedSupplier should return false when sealed field is false",
                supplier.get(), Matchers.is(Boolean.FALSE));
    }
}
