package com.cedarsoftware.io;

import com.cedarsoftware.io.SealedSupplier;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

/**
 * Tests the {@link SealedSupplier#get()} method.
 */
public class SealedSupplier_get_1_STest {

    @Test
    public void testGet() {
        // Create a SealedSupplier that returns Boolean.TRUE
        SealedSupplier<Boolean> trueSupplier = new SealedSupplier<Boolean>() {
            @Override
            public Boolean get() {
                return Boolean.TRUE;
            }
        };

        // Verify that the supplier returns true
        assertThat(trueSupplier.get(), is(Boolean.TRUE));

        // Create a SealedSupplier that returns Boolean.FALSE
        SealedSupplier<Boolean> falseSupplier = new SealedSupplier<Boolean>() {
            @Override
            public Boolean get() {
                return Boolean.FALSE;
            }
        };

        // Verify that the supplier returns false
        assertThat(falseSupplier.get(), is(Boolean.FALSE));
    }
}
