package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the static factory method Injector.create(Field, String, String).
 */
public class Injector_create_2_SBTest {

    // Simple class used for reflection in the test
    public static class TestClass {
        public int value;

        public void setValue(int v) {
            this.value = v;
        }
    }

    @Test
    public void testCreate() throws Exception {
        // Obtain the field to be injected
        Field field = TestClass.class.getDeclaredField("value");

        // -----------------------------------------------------------------
        // Positive case: method exists and matches the required signature
        // -----------------------------------------------------------------
        Injector injector = Injector.create(field, "setValue", "uniqueField");
        assertNotNull("Injector should be created when a matching method exists", injector);

        // Verify that the internal methodName stored in the Injector matches the supplied name
        // (Injector stores the name in a private field called 'methodName')
        Field methodNameField = Injector.class.getDeclaredField("methodName");
        methodNameField.setAccessible(true);
        String storedMethodName = (String) methodNameField.get(injector);
        assertEquals("Method name should be stored correctly inside Injector", "setValue", storedMethodName);

        // -----------------------------------------------------------------
        // Negative case: method does not exist – should return null
        // -----------------------------------------------------------------
        Injector missing = Injector.create(field, "nonExistentMethod", "anotherUnique");
        assertNull("Injector should be null when the method cannot be found", missing);
    }
}
