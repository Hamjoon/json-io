package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNonStandardGetter_8_STest {

    // Simple POJO used for the test
    public static class Sample {
        private String value = "hello";

        public String getValue() {
            return value;
        }

        // non‑standard getter that we will register
        public String retrieveValue() {
            return value;
        }
    }

    @Test
    public void testAddPermanentNonStandardGetter() throws Exception {
        // Register the non‑standard getter for Sample.value
        WriteOptionsBuilder.addPermanentNonStandardGetter(Sample.class, "value", "retrieveValue");

        // -----------------------------------------------------------------
        // Obtain the accessor that json‑io will use for the field "value"
        // The AccessorFactory API may vary between versions, so we use
        // reflection to call the appropriate static method.
        // -----------------------------------------------------------------
        Object accessorObj = AccessorFactory.class
                .getMethod("getAccessor", Class.class, String.class)
                .invoke(null, Sample.class, "value");
        assertNotNull("Accessor should not be null after registration", accessorObj);
        Accessor accessor = (Accessor) accessorObj;

        // -----------------------------------------------------------------
        // Verify that the read method associated with the accessor is the one we registered
        // Again we use reflection to stay compatible with possible API changes.
        // -----------------------------------------------------------------
        Method readMethod = (Method) accessor.getClass()
                .getMethod("getReadMethod")
                .invoke(accessor);
        assertNotNull("Read method should be present", readMethod);
        assertEquals("retrieveValue", readMethod.getName());

        // -----------------------------------------------------------------
        // Clean‑up: remove the permanent registration so it does not affect other tests
        // -----------------------------------------------------------------
        // The registration is stored inside AccessorFactory in a private static map
        // called 'nonStandardGetters'.  We clear the entry for Sample.class via reflection.
        try {
            java.lang.reflect.Field mapField = AccessorFactory.class.getDeclaredField("nonStandardGetters");
            mapField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<Class<?>, Map<String, String>> map = (Map<Class<?>, Map<String, String>>) mapField.get(null);
            if (map != null) {
                map.remove(Sample.class);
            }
        } catch (NoSuchFieldException ignored) {
            // If the internal implementation changes, the test will still have verified the
            // registration; the cleanup is best‑effort only.
        }
    }
}
