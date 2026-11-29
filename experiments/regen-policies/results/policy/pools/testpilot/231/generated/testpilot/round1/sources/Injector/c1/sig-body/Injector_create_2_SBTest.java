package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class Injector_create_2_SBTest {

    // Simple class used for reflection in the test
    public static class TestClass {
        private String value;

        // method that matches the signature expected by Injector.create
        public void setValue(String v) {
            this.value = v;
        }
    }

    @Test
    public void testCreate() throws Exception {
        // ----- successful creation -------------------------------------------------
        Field field = TestClass.class.getDeclaredField("value");
        Injector injector = Injector.create(field, "setValue", "uniqueField1");

        // Injector should be created (not null)
        assertNotNull("Injector should be created when method exists", injector);

        // Verify that the Injector stored the correct method name and unique field name.
        // The fields are package‑private in the real Injector implementation, so we use reflection.
        Field methodNameField = Injector.class.getDeclaredField("methodName");
        methodNameField.setAccessible(true);
        String storedMethodName = (String) methodNameField.get(injector);
        assertEquals("setValue", storedMethodName);

        Field uniqueNameField = Injector.class.getDeclaredField("uniqueFieldName");
        uniqueNameField.setAccessible(true);
        String storedUniqueName = (String) uniqueNameField.get(injector);
        assertEquals("uniqueField1", storedUniqueName);

        // ----- failure case (method does not exist) -------------------------------
        Injector injectorMissing = Injector.create(field, "nonExistentMethod", "uniqueField2");
        assertNull("Injector should be null when the target method cannot be found", injectorMissing);
    }
}
