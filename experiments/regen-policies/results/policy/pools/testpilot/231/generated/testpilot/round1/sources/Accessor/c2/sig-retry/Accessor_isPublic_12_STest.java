package com.cedarsoftware.io.reflect;

import com.cedarsoftware.util.io.reflect.Accessor;
import com.cedarsoftware.util.io.reflect.FieldAccessor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Accessor_isPublic_12_STest {

    // Simple class with fields of different visibility
    static class TestClass {
        public int publicField;
        private String privateField;
    }

    @Test
    public void testIsPublic() throws Exception {
        // Obtain the reflective Field objects
        java.lang.reflect.Field publicField = TestClass.class.getDeclaredField("publicField");
        java.lang.reflect.Field privateField = TestClass.class.getDeclaredField("privateField");

        // Wrap the Fields with Accessor implementations
        Accessor publicAccessor = new FieldAccessor(publicField);
        Accessor privateAccessor = new FieldAccessor(privateField);

        // Verify that isPublic() reflects the actual Java visibility
        assertTrue("Public field should be reported as public", publicAccessor.isPublic());
        assertFalse("Private field should be reported as not public", privateAccessor.isPublic());
    }
}
