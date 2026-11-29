package com.cedarsoftware.io.reflect;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests the {@link Accessor#retrieve(Object)} method for both field‑based and method‑based accessors.
 */
public class Accessor_retrieve_3_STest {

    // Simple POJO used for the test
    private static class Sample {
        private String secret = "hidden";

        public String getSecret() {
            return secret;
        }
    }

    @Test
    public void testRetrieve() throws Exception {
        // -------------------------------------------------
        // 1. Field based accessor
        // -------------------------------------------------
        Sample sample = new Sample();

        // Obtain the private field and create an Accessor for it
        Field field = Sample.class.getDeclaredField("secret");
        Accessor fieldAccessor = new Accessor(field);   // use the constructor instead of a non‑existent static method

        // Retrieve the value via the accessor and verify it
        Object fieldValue = fieldAccessor.retrieve(sample);
        assertEquals("hidden", fieldValue);

        // -------------------------------------------------
        // 2. Method based accessor
        // -------------------------------------------------
        Method getter = Sample.class.getDeclaredMethod("getSecret");
        Accessor methodAccessor = new Accessor(getter); // use the constructor instead of a non‑existent static method

        // Retrieve the value via the accessor and verify it
        Object methodValue = methodAccessor.retrieve(sample);
        assertEquals("hidden", methodValue);
    }
}
