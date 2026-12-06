package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class Accessor_createFieldAccessor_1_SBTest {

    // Simple class with a public and a private field to exercise both code paths.
    private static class Sample {
        public int publicField = 10;
        private int privateField = 20;
    }

    @Test
    public void testCreateFieldAccessor() throws Throwable {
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

        // Both fields should have a non‑null MethodHandle (the implementation now creates a handle
        // for private fields as well).
        assertNotNull("MethodHandle for public field should be created", pubHandle);
        assertNotNull("MethodHandle for private field should be created", privHandle);

        // Verify that the handles actually read the correct values.
        Sample sample = new Sample();
        int pubValue = (int) pubHandle.invoke(sample);
        int privValue = (int) privHandle.invoke(sample);
        assertEquals("Public field value should be read correctly", 10, pubValue);
        assertEquals("Private field value should be read correctly", 20, privValue);

        // Verify that the unique field name supplied to the factory is stored correctly.
        Field uniqueNameField = Accessor.class.getDeclaredField("uniqueFieldName");
        uniqueNameField.setAccessible(true);
        assertEquals("uniquePublic", uniqueNameField.get(pubAccessor));
        assertEquals("uniquePrivate", uniqueNameField.get(privAccessor));
    }
}
