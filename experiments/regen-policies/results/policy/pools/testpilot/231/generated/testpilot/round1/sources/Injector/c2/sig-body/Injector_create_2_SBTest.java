package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class Injector_create_2_SBTest {

    // Simple class used for reflection in the test
    static class TestTarget {
        public int value;

        public void setValue(int v) {
            this.value = v;
        }
    }

    @Test
    public void testCreate() throws Exception {
        // Obtain the field to be injected
        Field field = TestTarget.class.getDeclaredField("value");

        // ---- Positive case: method exists ----
        Injector injector = Injector.create(field, "setValue", "uniqueField1");
        assertNotNull("Injector should be created when the method exists", injector);

        // Verify that the injector captured the correct method name
        Field methodNameField = injector.getClass().getDeclaredField("methodName");
        methodNameField.setAccessible(true);
        assertEquals("setValue", methodNameField.get(injector));

        // Verify that the unique field name is stored correctly
        Field uniqueNameField = injector.getClass().getDeclaredField("uniqueFieldName");
        uniqueNameField.setAccessible(true);
        assertEquals("uniqueField1", uniqueNameField.get(injector));

        // ---- Negative case: method does NOT exist ----
        Injector nullInjector = Injector.create(field, "nonExistentMethod", "uniqueField2");
        assertNull("Injector should be null when the method cannot be found", nullInjector);
    }
}
