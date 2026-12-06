package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.invoke.MethodHandle;

public class Accessor_createFieldAccessor_1_SBTest {

    /** Simple class with a public and a private field used for the test. */
    static class Sample {
        public int publicInt = 123;
        private String privateStr = "hidden";
    }

    @Test
    public void testCreateFieldAccessor() throws Exception {
        // ----- Public field -------------------------------------------------
        Field pubField = Sample.class.getDeclaredField("publicInt");
        Accessor pubAccessor = Accessor.createFieldAccessor(pubField, "pubUnique");

        Sample sample = new Sample();

        // Accessor should be able to read the public field value.
        assertEquals("Accessor should return the correct public field value",
                     123, pubAccessor.get(sample));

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
        assertEquals("Accessor should return the correct private field value",
                     "hidden", privAccessor.get(sample));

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
