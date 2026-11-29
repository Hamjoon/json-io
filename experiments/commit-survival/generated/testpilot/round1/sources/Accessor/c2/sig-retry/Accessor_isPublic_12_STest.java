package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests for {@link Accessor#isPublic()}.
 */
public class Accessor_isPublic_12_STest {

    // Sample class with members of different visibility
    private static class Sample {
        public int publicField;
        private int privateField;

        public void publicMethod() {}
        private void privateMethod() {}
    }

    @Test
    public void testIsPublic() throws Exception {
        // ----- Fields -----
        Field pubField = Sample.class.getDeclaredField("publicField");
        Field privField = Sample.class.getDeclaredField("privateField");

        // Use the current factory method to obtain Accessor instances
        Accessor pubFieldAccessor = Accessor.of(pubField);
        Accessor privFieldAccessor = Accessor.of(privField);

        assertTrue("public field should be reported as public", pubFieldAccessor.isPublic());
        assertFalse("private field should be reported as non‑public", privFieldAccessor.isPublic());

        // ----- Methods -----
        Method pubMethod = Sample.class.getDeclaredMethod("publicMethod");
        Method privMethod = Sample.class.getDeclaredMethod("privateMethod");

        Accessor pubMethodAccessor = Accessor.of(pubMethod);
        Accessor privMethodAccessor = Accessor.of(privMethod);

        assertTrue("public method should be reported as public", pubMethodAccessor.isPublic());
        assertFalse("private method should be reported as non‑public", privMethodAccessor.isPublic());
    }
}
