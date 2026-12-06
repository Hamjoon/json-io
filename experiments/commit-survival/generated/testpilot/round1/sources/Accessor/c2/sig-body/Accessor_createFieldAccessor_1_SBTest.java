package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class Accessor_createFieldAccessor_1_SBTest {

    // Simple class used for reflection in the test
    public static class Sample {
        public int publicInt = 42;
    }

    @Test
    public void testCreateFieldAccessor() throws Exception {
        // Obtain the public field
        Field field = Sample.class.getDeclaredField("publicInt");

        // Verify that the field is indeed public and declared in a public class
        assertTrue(Modifier.isPublic(field.getModifiers()));
        assertTrue(Modifier.isPublic(field.getDeclaringClass().getModifiers()));

        // Create the accessor
        String uniqueName = "uniquePublicInt";
        Accessor accessor = Accessor.createFieldAccessor(field, uniqueName);

        // Basic non‑null checks
        assertNotNull("Accessor should not be null for a public field", accessor);
        assertNotNull("MethodHandle inside Accessor should not be null", accessor.getHandle());

        // Verify that the accessor stores the correct metadata
        assertEquals("Field stored in Accessor must be the same as the original field",
                field, accessor.getField());
        assertEquals("Unique field name must be preserved", uniqueName, accessor.getUniqueFieldName());
        assertEquals("Accessor name must match the field's name", "publicInt", accessor.getName());
        assertTrue("Accessor should report the field as public", accessor.isPublic());
        assertFalse("Accessor should report isMethod as false for a field accessor", accessor.isMethod());

        // Verify that the MethodHandle can actually read the field value
        Sample instance = new Sample();
        MethodHandle handle = accessor.getHandle();
        int value = (int) handle.invoke(instance);
        assertEquals("MethodHandle should return the current field value", 42, value);
    }
}
