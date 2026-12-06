package com.cedarsoftware.io.reflect;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link Accessor#isPublic()}.
 *
 * The {@link Accessor} class in the current version of the library only provides a
 * public constructor for field‑based accessors.  Therefore this test exercises the
 * {@code isPublic()} method using field accessors only.
 */
public class Accessor_isPublic_12_SBTest {

    /** Simple class with fields of different visibility to exercise Accessor. */
    private static class Sample {
        public int publicField;
        private int privateField;
    }

    @Test
    public void testIsPublic() throws Exception {
        // ----- Field based Accessors -----
        Field pubField = Sample.class.getDeclaredField("publicField");
        // The Accessor constructor requires a MethodHandle and a few additional
        // arguments that are not needed for the isPublic() check.  Supplying nulls
        // and default values is sufficient.
        Accessor pubFieldAccessor = new Accessor(pubField, null, null, null, false, false);
        assertTrue("Accessor for a public field should report isPublic() == true",
                pubFieldAccessor.isPublic());

        Field privField = Sample.class.getDeclaredField("privateField");
        Accessor privFieldAccessor = new Accessor(privField, null, null, null, false, false);
        assertFalse("Accessor for a private field should report isPublic() == false",
                privFieldAccessor.isPublic());
    }
}
