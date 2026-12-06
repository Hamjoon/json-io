package com.cedarsoftware.io.reflect;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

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
        // Accessor provides a static factory method that returns the appropriate Accessor implementation
        Accessor fieldAccessor = Accessor.get(pubField);
        assertEquals("publicValue", fieldAccessor.retrieve(sample));

        // ------------------------------------------------------------
        // 2) Retrieve a private field via a MethodAccessor (getter)
        // ------------------------------------------------------------
        Method getter = Sample.class.getDeclaredMethod("getPrivateField");
        Accessor methodAccessor = Accessor.get(getter);
        assertEquals("privateValue", methodAccessor.retrieve(sample));

        // ------------------------------------------------------------
        // 3) Passing a null target should return null (no NPE)
        // ------------------------------------------------------------
        assertNull(fieldAccessor.retrieve(null));
        assertNull(methodAccessor.retrieve(null));
    }
}
