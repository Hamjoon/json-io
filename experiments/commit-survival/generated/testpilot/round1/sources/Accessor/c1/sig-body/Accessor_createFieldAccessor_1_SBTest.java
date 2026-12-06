package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class Accessor_createFieldAccessor_1_SBTest {

    // Helper classes with fields of different visibility
    public static class TestClass {
        public int publicField;
        private int privateField;
    }

    @Test
    public void testCreateFieldAccessor() throws Exception {
        // ----- Public field -------------------------------------------------
        Field pubField = TestClass.class.getDeclaredField("publicField");
        Accessor pubAccessor = Accessor.createFieldAccessor(pubField, "pubUnique");

        assertNotNull("Accessor for public field should not be null", pubAccessor);

        // Verify internal state of the accessor via reflection
        Field uniqueNameField = Accessor.class.getDeclaredField("uniqueFieldName");
        uniqueNameField.setAccessible(true);
        String uniqueName = (String) uniqueNameField.get(pubAccessor);
        assertEquals("Unique field name should be set correctly", "pubUnique", uniqueName);

        Field nameField = Accessor.class.getDeclaredField("name");
        nameField.setAccessible(true);
        String name = (String) nameField.get(pubAccessor);
        assertEquals("Accessor name should match the field name", "publicField", name);

        Field isPublicField = Accessor.class.getDeclaredField("public");
        isPublicField.setAccessible(true);
        boolean isPublic = (boolean) isPublicField.get(pubAccessor);
        assertTrue("Public field should be marked as public in the accessor", isPublic);

        Field handleField = Accessor.class.getDeclaredField("handle");
        handleField.setAccessible(true);
        MethodHandle handle = (MethodHandle) handleField.get(pubAccessor);
        assertNotNull("MethodHandle for public field should not be null", handle);

        // ----- Private field ------------------------------------------------
        Field privField = TestClass.class.getDeclaredField("privateField");
        Accessor privAccessor = Accessor.createFieldAccessor(privField, "privUnique");

        assertNotNull("Accessor for private field should not be null", privAccessor);

        // Verify internal state for the private field accessor
        uniqueName = (String) uniqueNameField.get(privAccessor);
        assertEquals("Unique field name should be set correctly for private field", "privUnique", uniqueName);

        name = (String) nameField.get(privAccessor);
        assertEquals("Accessor name should match the private field name", "privateField", name);

        isPublic = (boolean) isPublicField.get(privAccessor);
        assertFalse("Private field should be marked as non‑public in the accessor", isPublic);

        handle = (MethodHandle) handleField.get(privAccessor);
        assertNotNull("MethodHandle for private field should not be null", handle);
    }
}
