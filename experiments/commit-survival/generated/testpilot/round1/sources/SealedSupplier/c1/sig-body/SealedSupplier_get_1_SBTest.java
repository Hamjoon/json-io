// Use this package and copy the imports your test needs.
package com.cedarsoftware.io;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.io.SealedSupplier;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// com.cedarsoftware.io.SealedSupplier
// public Boolean get()
// public Boolean get() {
//         return sealed;
//     }
public class SealedSupplier_get_1_SBTest {

    @Test
    public void testGet() {
        // Test with a true value
        SealedSupplier<Boolean> trueSupplier = new SealedSupplier<>(Boolean.TRUE);
        assertTrue("SealedSupplier should return true", trueSupplier.get());

        // Test with a false value
        SealedSupplier<Boolean> falseSupplier = new SealedSupplier<>(Boolean.FALSE);
        assertFalse("SealedSupplier should return false", falseSupplier.get());

        // Verify that the returned instance is the same as the sealed value
        Boolean result = trueSupplier.get();
        assertSame("Returned Boolean should be the same instance as the sealed value", Boolean.TRUE, result);
    }
}
