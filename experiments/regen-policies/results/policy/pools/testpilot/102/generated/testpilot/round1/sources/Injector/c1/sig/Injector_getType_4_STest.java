package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests for {@link Injector#getType()}.
 */
public class Injector_getType_4_STest {

    // Simple class used for reflection in the test
    public static class Sample {
        private String value;
        public void setNumber(int number) { /* no‑op */ }
    }

    @Test
    public void testGetType() throws Exception {
        // ----- Test field injection -----
        Field field = Sample.class.getDeclaredField("value");
        Injector fieldInjector = new Injector(field);
        // The type of the field should be String.class
        assertEquals("Injector should return the field's type", String.class, fieldInjector.getType());

        // ----- Test method injection (setter) -----
        Method method = Sample.class.getDeclaredMethod("setNumber", int.class);
        Injector methodInjector = new Injector(method);
        // For a setter method the injectable type is the type of its first parameter (int)
        assertEquals("Injector should return the method's first parameter type", int.class, methodInjector.getType());

        // ----- Verify that an unexpected member throws JsonIoException -----
        // Create an Injector with a constructor that is not a setter (no parameters)
        Method noArgMethod = Sample.class.getDeclaredMethod("toString");
        try {
            Injector badInjector = new Injector(noArgMethod);
            // getType() is expected to fail because the method has no parameters
            badInjector.getType();
            fail("Expected JsonIoException for method with no parameters");
        } catch (JsonIoException e) {
            // Expected path – the exception message should mention the inability to determine a type
            assertTrue(e.getMessage().contains("parameter"));
        }
    }
}
