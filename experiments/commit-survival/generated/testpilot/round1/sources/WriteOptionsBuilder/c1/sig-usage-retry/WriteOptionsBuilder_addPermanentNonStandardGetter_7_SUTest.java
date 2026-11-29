package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNonStandardGetter_7_SUTest {

    @Test
    public void testAddPermanentNonStandardGetter() throws Exception {
        // -----------------------------------------------------------------
        // A simple dummy class with a non‑standard getter method.
        // -----------------------------------------------------------------
        class Dummy {
            public int getNumber() { return 42; }
        }

        // -----------------------------------------------------------------
        // Obtain the internal static map that stores permanent non‑standard
        // getters.  The field name in the library is either
        // PERMANENT_NON_STANDARD_GETTERS (uppercase) or
        // permanentNonStandardGetters (camel case).  We try both.
        // -----------------------------------------------------------------
        Field mapField;
        try {
            mapField = WriteOptionsBuilder.class.getDeclaredField("PERMANENT_NON_STANDARD_GETTERS");
        } catch (NoSuchFieldException e) {
            mapField = WriteOptionsBuilder.class.getDeclaredField("permanentNonStandardGetters");
        }
        mapField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, Accessor>> outerMap =
                (Map<Class<?>, Map<String, Accessor>>) mapField.get(null);
        // Ensure a clean state for the test.
        outerMap.clear();

        // -----------------------------------------------------------------
        // Register the non‑standard getter.
        // -----------------------------------------------------------------
        WriteOptionsBuilder.addPermanentNonStandardGetter(Dummy.class, "number", "getNumber");

        // -----------------------------------------------------------------
        // Verify that the registration took place.
        // -----------------------------------------------------------------
        assertTrue("The outer map must contain an entry for Dummy.class",
                outerMap.containsKey(Dummy.class));

        Map<String, Accessor> innerMap = outerMap.get(Dummy.class);
        assertNotNull("The inner map for Dummy.class must not be null", innerMap);
        assertTrue("The inner map must contain the field name 'number'",
                innerMap.containsKey("number"));

        Accessor accessor = innerMap.get("number");
        assertNotNull("The accessor for field 'number' must be non‑null", accessor);

        // The Accessor implementation should expose the underlying Method.
        // In json‑io the Accessor interface provides a getMember() method that
        // returns the reflective Member (Method or Field).  We cast it to Method.
        assertTrue("Accessor should wrap a Method", accessor.getMember() instanceof Method);
        Method method = (Method) accessor.getMember();

        assertNotNull("Accessor should expose a Method instance", method);
        assertEquals("The method name stored in the accessor must match the registration",
                "getNumber", method.getName());
    }
}
