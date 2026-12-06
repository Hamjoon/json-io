package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNonStandardGetter_7_SDTest {

    @Test
    public void testAddPermanentNonStandardGetter() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // A simple class with a non‑standard getter method.
        class Sample {
            public int customGet() {
                return 42;
            }
        }

        // Register the non‑standard getter.
        WriteOptionsBuilder.addPermanentNonStandardGetter(Sample.class, "value", "customGet");

        // ----- Act -----------------------------------------------------------
        // Build a WriteOptions instance after the registration.
        WriteOptions options = new WriteOptionsBuilder().build();

        // Retrieve the internal map that holds permanent non‑standard getters via reflection.
        Field mapField = WriteOptions.class.getDeclaredField("nonStandardGetters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, Accessor>> nonStandardGetters =
                (Map<Class<?>, Map<String, Accessor>>) mapField.get(options);

        // ----- Assert --------------------------------------------------------
        assertNotNull("The non‑standard getter map must not be null", nonStandardGetters);
        assertTrue("The map must contain an entry for Sample.class", nonStandardGetters.containsKey(Sample.class));

        Map<String, Accessor> classMap = nonStandardGetters.get(Sample.class);
        assertNotNull("The inner map for Sample.class must not be null", classMap);
        assertTrue("The inner map must contain the field name 'value'", classMap.containsKey("value"));

        Accessor accessor = classMap.get("value");
        assertNotNull("The accessor for field 'value' must not be null", accessor);

        // Verify that the accessor actually invokes the expected method.
        Sample instance = new Sample();

        // The Accessor implementation may expose a method named "get" or "getValue".
        // Use reflection to call whichever is present.
        Method accessorMethod;
        try {
            accessorMethod = accessor.getClass().getMethod("get", Object.class);
        } catch (NoSuchMethodException e) {
            accessorMethod = accessor.getClass().getMethod("getValue", Object.class);
        }

        Object result = accessorMethod.invoke(accessor, instance);
        assertEquals("The accessor should return the value from customGet()", 42, result);
    }
}
