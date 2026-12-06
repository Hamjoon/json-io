package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;

import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class Accessor_createFieldAccessor_1_SBTest {

    // Helper class with fields of different visibility
    public static class TestClass {
        public int publicField;
        private int privateField;
    }

    @Test
    public void testCreateFieldAccessor() throws Exception {
        // ------------------------------------------------- Public field
        Field pubField = TestClass.class.getDeclaredField("publicField");
        Accessor pubAccessor = Accessor.createFieldAccessor(pubField, "pubUnique");

        assertNotNull("Accessor for public field should not be null", pubAccessor);

        // Verify the unique field name stored inside the accessor
        Field uniqueNameField = Accessor.class.getDeclaredField("uniqueFieldName");
        uniqueNameField.setAccessible(true);
        String uniqueName = (String) uniqueNameField.get(pubAccessor);
        assertEquals("Unique field name should be set correctly", "pubUnique", uniqueName);

        // Verify that a MethodHandle was created
        Field handleField = Accessor.class.getDeclaredField("handle");
        handleField.setAccessible(true);
        MethodHandle handle = (MethodHandle) handleField.get(pubAccessor);
        assertNotNull("MethodHandle for public field should not be null", handle);

        // ------------------------------------------------- Private field
        Field privField = TestClass.class.getDeclaredField("privateField");
        Accessor privAccessor = Accessor.createFieldAccessor(privField, "privUnique");

        assertNotNull("Accessor for private field should not be null", privAccessor);

        // Verify the unique field name for the private accessor
        uniqueName = (String) uniqueNameField.get(privAccessor);
        assertEquals("Unique field name should be set correctly for private field", "privUnique", uniqueName);

        // Verify that a MethodHandle was created for the private field as well
        handle = (MethodHandle) handleField.get(privAccessor);
        assertNotNull("MethodHandle for private field should not be null", handle);
    }
}
