package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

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

        // Create Accessor instances for each field
        Accessor publicAccessor  = Accessor.get(publicField);
        Accessor privateAccessor = Accessor.get(privateField);

        // Verify that isPublic() reflects the actual visibility of the underlying field
        assertTrue("Public field should be reported as public", publicAccessor.isPublic());
        assertFalse("Private field should not be reported as public", privateAccessor.isPublic());
    }
}
