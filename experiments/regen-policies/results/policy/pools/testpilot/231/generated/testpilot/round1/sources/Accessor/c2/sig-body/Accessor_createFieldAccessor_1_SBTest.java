package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import java.lang.reflect.Field;
import java.lang.invoke.MethodHandle;
import static org.junit.Assert.*;

public class Accessor_createFieldAccessor_1_SBTest {

    // Simple class with a public and a private field to exercise both code paths.
    private static class Sample {
        public int publicField = 10;
        private int privateField = 20;
    }

    @Test
    public void testCreateFieldAccessor() throws Exception {
        // Obtain the two fields via reflection.
        Field pub = Sample.class.getDeclaredField("publicField");
        Field priv = Sample.class.getDeclaredField("privateField");

        // Create accessors for each field.
        Accessor pubAccessor = Accessor.createFieldAccessor(pub, "uniquePublic");
        Accessor privAccessor = Accessor.createFieldAccessor(priv, "uniquePrivate");

        // Use reflection to read the (package‑private) methodHandle field inside Accessor.
        Field mhField = Accessor.class.getDeclaredField("methodHandle");
        mhField.setAccessible(true);

        MethodHandle pubHandle = (MethodHandle) mhField.get(pubAccessor);
        MethodHandle privHandle = (MethodHandle) mhField.get(privAccessor);

        // Public field should have a non‑null MethodHandle; private field should fall back to null.
        assertNotNull("MethodHandle for public field should be created", pubHandle);
        assertNull("MethodHandle for private field should be null (fallback)", privHandle);

        // Verify that the unique field name supplied to the factory is stored correctly.
        Field uniqueNameField = Accessor.class.getDeclaredField("uniqueFieldName");
        uniqueNameField.setAccessible(true);
        assertEquals("uniquePublic", uniqueNameField.get(pubAccessor));
        assertEquals("uniquePrivate", uniqueNameField.get(privAccessor));
    }
}
