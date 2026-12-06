package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class Accessor_createFieldAccessor_1_SBTest {

    // Simple class with fields of different visibility to exercise the accessor creation logic.
    private static class Sample {
        public int    publicInt;
        private String privateStr;
    }

    @Test
    public void testCreateFieldAccessor() throws Exception {
        // ----- Test a public field -------------------------------------------------
        Field pubField = Sample.class.getDeclaredField("publicInt");
        assertTrue("publicInt should be public", Modifier.isPublic(pubField.getModifiers()));

        Accessor pubAccessor = Accessor.createFieldAccessor(pubField, "uniquePublic");
        assertNotNull("Accessor for public field must not be null", pubAccessor);

        // Verify internal state via reflection (no public getters are guaranteed)
        Field accessorField = Accessor.class.getDeclaredField("field");
        accessorField.setAccessible(true);
        assertSame("Accessor should hold the original Field object (public)", pubField, accessorField.get(pubAccessor));

        Field accessorUniqueName = Accessor.class.getDeclaredField("uniqueFieldName");
        accessorUniqueName.setAccessible(true);
        assertEquals("uniquePublic", accessorUniqueName.get(pubAccessor));

        // The Accessor class stores the field's name in a field called "fieldName"
        // (the original test used a non‑existent field called "name").
        Field accessorFieldName = Accessor.class.getDeclaredField("fieldName");
        accessorFieldName.setAccessible(true);
        assertEquals("publicInt", accessorFieldName.get(pubAccessor));

        Field accessorIsPublic = Accessor.class.getDeclaredField("isPublic");
        accessorIsPublic.setAccessible(true);
        assertEquals("Public field should be marked as public in Accessor", true, accessorIsPublic.get(pubAccessor));

        Field accessorHandle = Accessor.class.getDeclaredField("handle");
        accessorHandle.setAccessible(true);
        MethodHandle mhPublic = (MethodHandle) accessorHandle.get(pubAccessor);
        assertNotNull("MethodHandle should be created for public field", mhPublic);

        // ----- Test a private field ------------------------------------------------
        Field privField = Sample.class.getDeclaredField("privateStr");
        assertFalse("privateStr should be non‑public", Modifier.isPublic(privField.getModifiers()));

        Accessor privAccessor = Accessor.createFieldAccessor(privField, "uniquePrivate");
        assertNotNull("Accessor for private field must not be null", privAccessor);

        // Verify the same internal fields for the private case
        assertSame("Accessor should hold the original Field object (private)", privField, accessorField.get(privAccessor));
        assertEquals("uniquePrivate", accessorUniqueName.get(privAccessor));
        assertEquals("privateStr", accessorFieldName.get(privAccessor));
        assertEquals("Private field should be marked as non‑public in Accessor", false, accessorIsPublic.get(privAccessor));

        MethodHandle mhPrivate = (MethodHandle) accessorHandle.get(privAccessor);
        // The implementation tries to make the field accessible, so a MethodHandle is still expected.
        assertNotNull("MethodHandle should be created for private field after setAccessible", mhPrivate);
    }
}
