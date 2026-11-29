package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Tests for {@link Accessor#getFieldOrMethodName()}.
 */
public class Accessor_getFieldOrMethodName_11_SBDTest {

    @Test
    public void testGetFieldOrMethodName() throws Exception {
        // Obtain the no‑arg constructor (it may be private/protected) and instantiate Accessor.
        Constructor<Accessor> ctor = Accessor.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        Accessor accessor = ctor.newInstance();

        // Access the private field that backs getFieldOrMethodName().
        Field nameField = Accessor.class.getDeclaredField("fieldOrMethodName");
        nameField.setAccessible(true);

        // 1. Verify that the method returns the value we set.
        String expected = "myTestField";
        nameField.set(accessor, expected);
        assertEquals("The accessor should return the name that was set via reflection",
                     expected, accessor.getFieldOrMethodName());

        // 2. Verify that a null value is returned unchanged.
        nameField.set(accessor, null);
        assertNull("When the underlying name is null, getFieldOrMethodName() should return null",
                   accessor.getFieldOrMethodName());
    }
}
