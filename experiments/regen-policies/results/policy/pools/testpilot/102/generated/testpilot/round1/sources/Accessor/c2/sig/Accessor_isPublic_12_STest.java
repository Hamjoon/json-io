package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link Accessor#isPublic()}.
 */
public class Accessor_isPublic_12_STest {

    /** Simple class used to expose fields with different visibility modifiers. */
    static class Sample {
        public int publicField;
        private String privateField;
    }

    @Test
    public void testIsPublic() throws Exception {
        // Obtain the reflective Field objects for the two members.
        Field publicFld = Sample.class.getDeclaredField("publicField");
        Field privateFld = Sample.class.getDeclaredField("privateField");

        // Create Accessor instances wrapping the fields.
        Accessor publicAccessor = new Accessor(publicFld);
        Accessor privateAccessor = new Accessor(privateFld);

        // Verify that the accessor correctly reports the visibility.
        assertTrue("Accessor should report a public field as public", publicAccessor.isPublic());
        assertFalse("Accessor should report a private field as not public", privateAccessor.isPublic());
    }
}
