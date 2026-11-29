package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Tests for {@link Accessor#createFieldAccessor(Field, String)}.
 */
public class Accessor_createFieldAccessor_1_SBTest {

    // Simple public class with both public and private fields for testing.
    public static class TestClass {
        public int publicField;
        private int privateField;
    }

    @Test
    public void testCreateFieldAccessor() throws Exception {
        // Obtain the two fields via reflection.
        Field pubField = TestClass.class.getDeclaredField("publicField");
        Field privField = TestClass.class.getDeclaredField("privateField");

        // Create accessors for each field.
        Accessor pubAccessor = Accessor.createFieldAccessor(pubField, "uniquePublic");
        Accessor privAccessor = Accessor.createFieldAccessor(privField, "uniquePrivate");

        // -----------------------------------------------------------------
        // Verify the public field accessor
        // -----------------------------------------------------------------
        // The stored Field instance should be the same as the one we passed.
        Field storedPubField = (Field) getPrivateField(Accessor.class, "field", pubAccessor);
        assertSame("Public accessor should store the original Field", pubField, storedPubField);

        // The unique field name should be preserved.
        String storedPubUnique = (String) getPrivateField(Accessor.class, "uniqueFieldName", pubAccessor);
        assertEquals("uniquePublic", storedPubUnique);

        // The name stored inside the accessor should be the field's name.
        String storedPubName = (String) getPrivateField(Accessor.class, "name", pubAccessor);
        assertEquals(pubField.getName(), storedPubName);

        // The accessor should report the field as public.
        boolean storedPubIsPublic = (boolean) getPrivateField(Accessor.class, "isPublic", pubAccessor);
        assertTrue("Public field should be marked as public in the accessor", storedPubIsPublic);

        // The MethodHandle should be non‑null (the lookup should succeed for a public field).
        Object pubHandle = getPrivateField(Accessor.class, "methodHandle", pubAccessor);
        assertNotNull("MethodHandle for public field should not be null", pubHandle);

        // -----------------------------------------------------------------
        // Verify the private field accessor
        // -----------------------------------------------------------------
        Field storedPrivField = (Field) getPrivateField(Accessor.class, "field", privAccessor);
        assertSame("Private accessor should store the original Field", privField, storedPrivField);

        String storedPrivUnique = (String) getPrivateField(Accessor.class, "uniqueFieldName", privAccessor);
        assertEquals("uniquePrivate", storedPrivUnique);

        String storedPrivName = (String) getPrivateField(Accessor.class, "name", privAccessor);
        assertEquals(privField.getName(), storedPrivName);

        boolean storedPrivIsPublic = (boolean) getPrivateField(Accessor.class, "isPublic", privAccessor);
        assertFalse("Private field should be marked as non‑public in the accessor", storedPrivIsPublic);

        // For a private field the MethodHandle may be null if the lookup failed;
        // however, on most JVMs it will succeed after setAccessible(true). We accept either.
        Object privHandle = getPrivateField(Accessor.class, "methodHandle", privAccessor);
        // No strict assertion on nullability – just ensure the field exists.
        assertTrue("MethodHandle for private field should be either null or a MethodHandle instance",
                privHandle == null || privHandle.getClass().getName().endsWith("MethodHandle"));
    }

    /**
     * Utility to read a private field from an object via reflection.
     */
    private static Object getPrivateField(Class<?> clazz, String fieldName, Object target) throws Exception {
        Field f = clazz.getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
