package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests the {@link Accessor#isPublic()} method.
 */
public class Accessor_isPublic_12_SBTest {

    /** Simple class with members of different visibility for testing. */
    public static class Sample {
        public int publicField;
        private int privateField;

        public void publicMethod() { }
        private void privateMethod() { }
    }

    @Test
    public void testIsPublic() throws Exception {
        // ----- field accessors -------------------------------------------------
        Field pubField = Sample.class.getDeclaredField("publicField");
        Field privField = Sample.class.getDeclaredField("privateField");

        Accessor pubFieldAccessor = new Accessor(pubField);
        Accessor privFieldAccessor = new Accessor(privField);

        assertTrue("Accessor for a public field must report isPublic() == true",
                pubFieldAccessor.isPublic());
        assertFalse("Accessor for a private field must report isPublic() == false",
                privFieldAccessor.isPublic());

        // ----- method accessors ------------------------------------------------
        Method pubMethod = Sample.class.getDeclaredMethod("publicMethod");
        Method privMethod = Sample.class.getDeclaredMethod("privateMethod");

        Accessor pubMethodAccessor = new Accessor(pubMethod);
        Accessor privMethodAccessor = new Accessor(privMethod);

        assertTrue("Accessor for a public method must report isPublic() == true",
                pubMethodAccessor.isPublic());
        assertFalse("Accessor for a private method must report isPublic() == false",
                privMethodAccessor.isPublic());
    }
}
