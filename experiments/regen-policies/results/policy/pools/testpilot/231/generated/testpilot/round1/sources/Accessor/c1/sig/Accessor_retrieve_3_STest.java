package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@link Accessor#retrieve(Object)} method.
 */
public class Accessor_retrieve_3_STest {

    /**
     * Simple POJO used for the test.
     */
    public static class Sample {
        public String publicField = "publicValue";

        private String privateField = "privateValue";

        public String getPrivateField() {
            return privateField;
        }
    }

    @Test
    public void testRetrieve() throws Exception {
        // ------------------------------------------------------------
        // 1) Retrieve a public field via a FieldAccessor
        // ------------------------------------------------------------
        Sample sample = new Sample();

        Field pubField = Sample.class.getDeclaredField("publicField");
        // FieldAccessor is a public static inner class of Accessor
        Accessor fieldAccessor = new Accessor.FieldAccessor(pubField);
        assertEquals("publicValue", fieldAccessor.retrieve(sample));

        // ------------------------------------------------------------
        // 2) Retrieve a private field via a MethodAccessor (getter)
        // ------------------------------------------------------------
        // Accessor provides a factory that creates a MethodAccessor when the
        // supplied name matches a no‑arg method.  The method name is the
        // exact name of the getter.
        Accessor methodAccessor = Accessor.getAccessor(Sample.class, "getPrivateField");
        assertEquals("privateValue", methodAccessor.retrieve(sample));

        // ------------------------------------------------------------
        // 3) Passing a null target should return null (no NPE)
        // ------------------------------------------------------------
        assertNull(fieldAccessor.retrieve(null));
        assertNull(methodAccessor.retrieve(null));
    }
}
