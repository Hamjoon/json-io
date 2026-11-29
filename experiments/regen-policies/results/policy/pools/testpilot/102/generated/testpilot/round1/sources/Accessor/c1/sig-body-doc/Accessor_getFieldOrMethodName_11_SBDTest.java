package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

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

        // Act – create the Accessor instance using the public (or package‑private) constructor.
        // The Accessor class in json‑io has a constructor: Accessor(MethodHandle handle, String fieldOrMethodName)
        Accessor accessor = new Accessor(mh, expectedName);

        // Assert – the accessor should return the name we supplied.
        assertEquals("The field/method name returned by getFieldOrMethodName() is incorrect.",
                     expectedName,
                     accessor.getFieldOrMethodName());
    }
}
