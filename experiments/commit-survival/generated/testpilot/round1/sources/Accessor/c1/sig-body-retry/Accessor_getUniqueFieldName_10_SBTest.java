package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class Accessor_getUniqueFieldName_10_SBTest {

    /** Simple class used only to obtain a java.lang.reflect.Field instance. */
    private static class Dummy {
        public int sampleField;
    }

    @Test
    public void testGetUniqueFieldName() throws Exception {
        // Obtain the Field object for Dummy.sampleField
        Field field = Dummy.class.getDeclaredField("sampleField");

        /*
         * The Accessor class does **not** have a (Field, String, String) constructor.
         * It does have a (Field, String) constructor that initialises the accessor
         * with the field and its logical name.  The unique field name is stored in a
         * private field called "uniqueFieldName".  We therefore:
         *
         * 1. Use the existing two‑argument constructor to create an instance.
         * 2. Use reflection to inject a known value into the private
         *    "uniqueFieldName" field.
         * 3. Verify that Accessor#getUniqueFieldName() returns the injected value.
         */
        Constructor<Accessor> ctor = Accessor.class.getDeclaredConstructor(Field.class, String.class);
        ctor.setAccessible(true);
        Accessor accessor = ctor.newInstance(field, "sampleField");

        // Inject the expected unique name via reflection.
        String expectedUniqueName = "uniqueSampleField";
        Field uniqueNameField = Accessor.class.getDeclaredField("uniqueFieldName");
        uniqueNameField.setAccessible(true);
        uniqueNameField.set(accessor, expectedUniqueName);

        // Verify that getUniqueFieldName returns exactly the value we set.
        assertEquals(
                "The unique field name should match the value passed to the constructor (or set via reflection)",
                expectedUniqueName,
                accessor.getUniqueFieldName()
        );

        // Ensure it does not mistakenly return a different value.
        assertNotEquals(
                "The unique field name should not match an incorrect value",
                "someOtherName",
                accessor.getUniqueFieldName()
        );
    }
}
