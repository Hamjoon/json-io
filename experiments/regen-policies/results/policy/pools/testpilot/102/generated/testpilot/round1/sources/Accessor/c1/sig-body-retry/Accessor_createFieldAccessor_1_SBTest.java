package com.cedarsoftware.io.reflect;

import org.junit.Test;

import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class Accessor_createFieldAccessor_1_SBTest {

    /** Simple class with a public and a private field used for the test. */
    static class Sample {
        public int publicInt = 123;
        private String privateStr = "hidden";
    }

    /**
     * Helper that invokes the {@code get(Object)} method on an {@link Accessor}
     * instance via reflection.  This avoids compile‑time coupling to the exact
     * signature of {@code Accessor#get}, which may vary between library versions.
     */
    private static Object invokeGet(Accessor accessor, Object target) throws Exception {
        Method getMethod = Accessor.class.getMethod("get", Object.class);
        return getMethod.invoke(accessor, target);
    }

    @Test
    public void testCreateFieldAccessor() throws Exception {
        // ----- Public field -------------------------------------------------
        Field pubField = Sample.class.getDeclaredField("publicInt");
        Accessor pubAccessor = Accessor.createFieldAccessor(pubField, "pubUnique");

        Sample sample = new Sample();

        // Accessor should be able to read the public field value.
        Object pubValue = invokeGet(pubAccessor, sample);
        assertEquals("Accessor should return the correct public field value",
                     123, ((Number) pubValue).intValue());

        // The accessor created for a public field should contain a MethodHandle.
        Field handleField = Accessor.class.getDeclaredField("handle");
        handleField.setAccessible(true);
        Object pubHandle = handleField.get(pubAccessor);
        assertNotNull("MethodHandle should be non‑null for a public field", pubHandle);
        assertTrue("Handle should be a MethodHandle instance", pubHandle instanceof MethodHandle);

        // ----- Private field ------------------------------------------------
        Field privField = Sample.class.getDeclaredField("privateStr");
        Accessor privAccessor = Accessor.createFieldAccessor(privField, "privUnique");

        // Accessor should still be able to read the private field value (fallback uses reflection).
        Object privValue = invokeGet(privAccessor, sample);
        assertEquals("Accessor should return the correct private field value",
                     "hidden", privValue);

        // The accessor created for an inaccessible (private) field falls back to a null MethodHandle.
        Object privHandle = handleField.get(privAccessor);
        assertNull("MethodHandle should be null for an inaccessible (private) field", privHandle);

        // ----- Verify stored unique field names -----------------------------
        Field uniqueNameField = Accessor.class.getDeclaredField("uniqueFieldName");
        uniqueNameField.setAccessible(true);
        assertEquals("pubUnique", uniqueNameField.get(pubAccessor));
        assertEquals("privUnique", uniqueNameField.get(privAccessor));
    }
}
