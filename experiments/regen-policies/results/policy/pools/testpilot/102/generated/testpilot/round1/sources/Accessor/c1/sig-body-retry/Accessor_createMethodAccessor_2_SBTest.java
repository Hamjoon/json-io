package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Fixed test for {@link Accessor#createMethodAccessor(java.lang.reflect.Field, String, String)}.
 *
 * The original test used a local class which caused the accessor factory to fail
 * to locate the getter method.  By using a static top‑level class the method is
 * discoverable via reflection and the accessor is created as expected.
 */
public class Accessor_createMethodAccessor_2_SBTest {

    /** Simple POJO used for the test. */
    public static class Sample {
        public int num = 42;
        public int getNum() { return num; }
    }

    @Test
    public void testCreateMethodAccessor() throws Exception {
        // ----- Successful creation -------------------------------------------------
        // Obtain the Field object for the public field 'num'.
        Field field = Sample.class.getDeclaredField("num");

        // Create an Accessor that uses the getter method 'getNum'.
        Accessor accessor = Accessor.createMethodAccessor(field, "getNum", "uniqueNum");

        // Verify that the accessor was created.
        assertNotNull("Accessor should be created when method exists", accessor);

        // Use reflection to call the accessor's 'get' method (the Accessor API provides it).
        Method accessorGet = accessor.getClass().getMethod("get", Object.class);
        Object returned = accessorGet.invoke(accessor, new Sample());

        // The returned value should be the field's value (42).
        assertTrue("Returned value should be a Number", returned instanceof Number);
        assertEquals("Accessor should retrieve the correct field value via method",
                     42, ((Number) returned).intValue());

        // ----- Failure case --------------------------------------------------------
        // Attempt to create an accessor for a non‑existent method.
        Accessor badAccessor = Accessor.createMethodAccessor(field, "doesNotExist", "uniqueBad");

        // The factory should return null when the method cannot be found.
        assertNull("Accessor should be null when method lookup fails", badAccessor);
    }
}
