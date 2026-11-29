package com.cedarsoftware.io.reflect;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Verifies that {@link Accessor#isPublic()} correctly reports the visibility of the
 * underlying {@link Field}. The test creates {@link Accessor} instances directly via the
 * public constructor (the static {@code get(Field)} factory method was removed in newer
 * versions of the library).
 */
public class Accessor_isPublic_12_STest {

    @Test
    public void testIsPublic() throws Exception {
        // Sample class with fields of different visibility
        class Sample {
            public int    pubField;
            private String privField;
        }

        // Obtain the reflective Field objects
        Field publicField  = Sample.class.getDeclaredField("pubField");
        Field privateField = Sample.class.getDeclaredField("privField");

        // Create Accessor instances for each field using the constructor
        Accessor publicAccessor  = new Accessor(publicField);
        Accessor privateAccessor = new Accessor(privateField);

        // Verify that isPublic() reflects the actual visibility of the underlying field
        assertTrue("Public field should be reported as public", publicAccessor.isPublic());
        assertFalse("Private field should not be reported as public", privateAccessor.isPublic());
    }
}
