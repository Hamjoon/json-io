package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.lang.invoke.MethodHandle;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class Injector_getUniqueFieldName_8_SBTest {

    @Test
    public void testGetUniqueFieldName() throws Exception {
        // Obtain a non‑public constructor of Injector and create an instance.
        // The exact signature may vary, but all constructors have four parameters.
        Constructor<Injector> ctor = Injector.class.getDeclaredConstructor(
                Field.class,          // the target field (can be null for this test)
                MethodHandle.class,  // a MethodHandle (can be null for this test)
                String.class,        // a String argument (use empty string)
                String.class);       // another String argument (use empty string)
        ctor.setAccessible(true);
        Injector injector = ctor.newInstance(null, null, "", "");

        // Use reflection to set the private field 'uniqueFieldName' to a known value
        Field uniqueField = Injector.class.getDeclaredField("uniqueFieldName");
        uniqueField.setAccessible(true);
        String expected = "myUniqueFieldName";
        uniqueField.set(injector, expected);

        // Verify that getUniqueFieldName() returns the value we set
        assertEquals("The unique field name should match the value set via reflection",
                     expected, injector.getUniqueFieldName());
    }
}
