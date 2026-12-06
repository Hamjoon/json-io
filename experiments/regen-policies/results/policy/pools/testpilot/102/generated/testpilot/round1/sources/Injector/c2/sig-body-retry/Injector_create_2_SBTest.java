package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class Injector_create_2_SBTest {

    // Simple class used for reflection in the test
    public static class TestClass {
        // Use the wrapper type to match the Injector implementation that expects reference types
        public Integer value;

        // method that matches the signature expected by Injector.create
        public void setValue(Integer v) {
            this.value = v;
        }
    }

    @Test
    public void testCreate() throws Exception {
        // Obtain the field to be injected
        Field field = TestClass.class.getDeclaredField("value");

        // ---- Positive case: method exists ----
        Injector injector = Injector.create(field, "setValue", "uniqueField");
        assertNotNull("Injector should be created when the method exists", injector);

        // Verify that the Injector holds the correct method name (using reflection on the private field)
        Field methodNameField = Injector.class.getDeclaredField("methodName");
        methodNameField.setAccessible(true);
        assertEquals("setValue", methodNameField.get(injector));

        // ---- Negative case: method does NOT exist ----
        Injector missing = Injector.create(field, "nonExistentMethod", "anotherUnique");
        assertNull("Injector should be null when the method cannot be found", missing);
    }
}
