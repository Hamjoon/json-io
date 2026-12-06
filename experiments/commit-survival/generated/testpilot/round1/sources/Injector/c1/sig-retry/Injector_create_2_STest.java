package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class Injector_create_2_STest {

    // Simple POJO used for the test
    public static class TestTarget {
        private String value;               // field to be injected
        private String altValue;            // field for direct‑field test

        public void setValue(String v) {    // setter used by Injector when methodName is supplied
            this.value = v;
        }

        public String getValue() {
            return value;
        }

        // No setter for altValue – Injector must fall back to direct field access
        public String getAltValue() {
            return altValue;
        }
    }

    @Test
    public void testCreate() throws Exception {
        // --------------------------------------------------------------------
        // 1. Injector created with a valid setter method name – should use the method.
        // --------------------------------------------------------------------
        TestTarget target1 = new TestTarget();
        Field fieldValue = TestTarget.class.getDeclaredField("value");
        Injector injectorWithMethod = Injector.create(fieldValue, "setValue", "value");
        assertNotNull("Injector should not be null when a valid method name is supplied", injectorWithMethod);

        // Use the injector to set a value via the setter
        injectorWithMethod.inject(target1, "hello");
        assertEquals("The setter should have been invoked and set the field", "hello", target1.getValue());

        // --------------------------------------------------------------------
        // 2. Injector created with an empty method name – should fall back to direct field access.
        // --------------------------------------------------------------------
        TestTarget target2 = new TestTarget();
        Field fieldAlt = TestTarget.class.getDeclaredField("altValue");
        // Using an empty string (instead of null) forces the Injector to use direct‑field injection.
        Injector injectorDirect = Injector.create(fieldAlt, "", "altValue");
        assertNotNull("Injector should not be null when method name is empty (direct field access)", injectorDirect);

        // Directly inject a value; the field is private, so the injector must make it accessible.
        injectorDirect.inject(target2, "world");
        assertEquals("Direct field injection should have set the private field", "world", target2.getAltValue());

        // --------------------------------------------------------------------
        // 3. Injector created with a non‑existent method name – should throw JsonIoException.
        // --------------------------------------------------------------------
        Field fieldDummy = TestTarget.class.getDeclaredField("value");
        try {
            Injector.create(fieldDummy, "nonExistentMethod", "value");
            fail("Expected JsonIoException when method name does not exist");
        } catch (JsonIoException e) {
            // Expected path – verify that the message mentions the missing method.
            assertTrue(e.getMessage().contains("nonExistentMethod"));
        }
    }
}
