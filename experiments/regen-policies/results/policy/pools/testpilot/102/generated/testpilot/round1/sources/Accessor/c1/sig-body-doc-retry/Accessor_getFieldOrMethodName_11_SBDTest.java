package com.cedarsoftware.io.reflect;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Field;

/**
 * Tests for {@link Accessor#getFieldOrMethodName()}.
 */
public class Accessor_getFieldOrMethodName_11_SBDTest {

    @Test
    public void testGetFieldOrMethodName() throws Throwable {
        // Arrange – obtain a harmless MethodHandle (Object.toString) and a name.
        MethodHandles.Lookup lookup = MethodHandles.lookup();
        MethodHandle mh = lookup.findVirtual(Object.class,
                                            "toString",
                                            MethodType.methodType(String.class));

        String expectedName = "toString";

        // Act – create the Accessor instance using the package‑private constructor.
        // The constructor signature is:
        // Accessor(Field field, MethodHandle handle, String fieldOrMethodName,
        //          String className, boolean isGetter, boolean isSetter)
        Accessor accessor = new Accessor(
                null,               // no backing Field
                mh,                 // the MethodHandle we created
                expectedName,       // the name we want to retrieve later
                Object.class.getName(), // declaring class name (any non‑null value works)
                false,              // not a getter
                false);             // not a setter

        // Assert – the accessor should return the name we supplied.
        assertEquals("The field/method name returned by getFieldOrMethodName() is incorrect.",
                     expectedName,
                     accessor.getFieldOrMethodName());
    }
}
