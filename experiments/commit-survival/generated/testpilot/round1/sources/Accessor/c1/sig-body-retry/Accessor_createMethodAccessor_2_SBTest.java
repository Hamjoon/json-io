package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class Accessor_createMethodAccessor_2_SBTest {

    // Simple POJO used for the test
    public static class Sample {
        private final int value;

        public Sample(int value) {
            this.value = value;
        }

        // Method that matches the field type and name expected by Accessor#createMethodAccessor
        public int getValue() {
            return value;
        }
    }

    @Test
    public void testCreateMethodAccessor() throws Throwable {
        // Obtain the field that the accessor will be based on
        Field field = Sample.class.getDeclaredField("value");

        // Positive case – method exists and matches the field type
        Accessor accessor = Accessor.createMethodAccessor(field, "getValue", "valueUnique");
        assertNotNull("Accessor should be created when method exists", accessor);

        // Verify that the Accessor stores the supplied method name and unique field name
        Class<?> accessorClass = accessor.getClass();

        Field methodNameField = accessorClass.getDeclaredField("methodName");
        methodNameField.setAccessible(true);
        assertEquals("getValue", methodNameField.get(accessor));

        Field uniqueNameField = accessorClass.getDeclaredField("uniqueFieldName");
        uniqueNameField.setAccessible(true);
        assertEquals("valueUnique", uniqueNameField.get(accessor));

        // Verify that the MethodHandle inside the Accessor actually invokes the method correctly
        Field handleField = accessorClass.getDeclaredField("handle");
        handleField.setAccessible(true);
        MethodHandle handle = (MethodHandle) handleField.get(accessor);
        Sample instance = new Sample(42);
        Object result = handle.invoke(instance);
        assertEquals("MethodHandle should return the field value", 42, result);

        // Negative case – method name does not exist, should return null
        Accessor nullAccessor = Accessor.createMethodAccessor(field, "doesNotExist", "valueUnique");
        assertNull("Accessor should be null when method cannot be found", nullAccessor);
    }
}
