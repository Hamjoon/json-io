package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests for {@link Accessor#isPublic()}.
 */
public class Accessor_isPublic_12_SBTest {

    // Simple class with members of different visibility to exercise Accessor.
    private static class Sample {
        public int publicField;
        private int privateField;

        public void publicMethod() {}
        private void privateMethod() {}
    }

    @Test
    public void testIsPublic() throws Exception {
        // ----- Field based Accessors -----
        Field pubField = Sample.class.getDeclaredField("publicField");
        Accessor pubFieldAccessor = new Accessor(pubField);
        assertTrue("Accessor for a public field should report isPublic() == true",
                pubFieldAccessor.isPublic());

        Field privField = Sample.class.getDeclaredField("privateField");
        Accessor privFieldAccessor = new Accessor(privField);
        assertFalse("Accessor for a private field should report isPublic() == false",
                privFieldAccessor.isPublic());

        // ----- Method based Accessors -----
        Method pubMethod = Sample.class.getDeclaredMethod("publicMethod");
        Accessor pubMethodAccessor = new Accessor(pubMethod);
        assertTrue("Accessor for a public method should report isPublic() == true",
                pubMethodAccessor.isPublic());

        Method privMethod = Sample.class.getDeclaredMethod("privateMethod");
        Accessor privMethodAccessor = new Accessor(privMethod);
        assertFalse("Accessor for a private method should report isPublic() == false",
                privMethodAccessor.isPublic());
    }
}
