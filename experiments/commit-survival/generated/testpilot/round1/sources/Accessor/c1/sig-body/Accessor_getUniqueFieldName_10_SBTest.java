package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Constructor;

public class Accessor_getUniqueFieldName_10_SBTest {

    // Simple class used only to obtain a java.lang.reflect.Field instance.
    private static class Dummy {
        public int sampleField;
    }

    @Test
    public void testGetUniqueFieldName() throws Exception {
        // Obtain the Field object for Dummy.sampleField
        Field field = Dummy.class.getDeclaredField("sampleField");

        // Accessor has a (Field, String, String) constructor that sets the unique field name.
        Constructor<Accessor> ctor = Accessor.class.getDeclaredConstructor(Field.class, String.class, String.class);
        ctor.setAccessible(true);

        // Create an Accessor instance with a known unique field name.
        String expectedUniqueName = "uniqueSampleField";
        Accessor accessor = ctor.newInstance(field, "sampleField", expectedUniqueName);

        // Verify that getUniqueFieldName returns exactly the value supplied to the constructor.
        assertEquals("The unique field name should match the value passed to the constructor",
                     expectedUniqueName, accessor.getUniqueFieldName());

        // Ensure it does not mistakenly return a different value.
        assertNotEquals("The unique field name should not match an incorrect value",
                        "someOtherName", accessor.getUniqueFieldName());
    }
}
