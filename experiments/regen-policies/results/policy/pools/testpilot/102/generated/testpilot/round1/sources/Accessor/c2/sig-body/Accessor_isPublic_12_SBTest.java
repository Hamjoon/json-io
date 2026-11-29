package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@link Accessor#isPublic()} method.
 */
public class Accessor_isPublic_12_SBTest {

    // Simple class with fields of different visibility to exercise Accessor.
    private static class Dummy {
        public int publicField;
        private int privateField;
    }

    @Test
    public void testIsPublic() throws Exception {
        // Public field – should be reported as public.
        Field pub = Dummy.class.getDeclaredField("publicField");
        Accessor pubAccessor = new Accessor(pub);
        assertTrue("Accessor should report public field as public", pubAccessor.isPublic());

        // Private field – should be reported as not public.
        Field pri = Dummy.class.getDeclaredField("privateField");
        Accessor priAccessor = new Accessor(pri);
        assertFalse("Accessor should report private field as not public", priAccessor.isPublic());
    }
}
