package com.cedarsoftware.io.reflect;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link Accessor#getFieldOrMethodName()}.
 */
public class Accessor_getFieldOrMethodName_11_SBDTest {

    /**
     * Creates an instance of {@link Accessor} without invoking any constructor.
     * This works even if {@code Accessor} does not expose a no‑arg constructor.
     */
    private static Accessor allocateAccessor() throws Exception {
        // Obtain the Unsafe instance (theUnsafe is a private static final field).
        Field unsafeField = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
        unsafeField.setAccessible(true);
        sun.misc.Unsafe unsafe = (sun.misc.Unsafe) unsafeField.get(null);

        // Allocate the object without calling a constructor.
        return (Accessor) unsafe.allocateInstance(Accessor.class);
    }

    @Test
    public void testGetFieldOrMethodName() throws Exception {
        // 1️⃣ Create an Accessor instance without using a constructor.
        Accessor accessor = allocateAccessor();

        // 2️⃣ Access the private field that backs getFieldOrMethodName().
        Field nameField = Accessor.class.getDeclaredField("fieldOrMethodName");
        nameField.setAccessible(true);

        // 3️⃣ Verify that the method returns the value we set.
        String expected = "myTestField";
        nameField.set(accessor, expected);
        assertEquals("The accessor should return the name that was set via reflection",
                     expected, accessor.getFieldOrMethodName());

        // 4️⃣ Verify that a null value is returned unchanged.
        nameField.set(accessor, null);
        assertNull("When the underlying name is null, getFieldOrMethodName() should return null",
                   accessor.getFieldOrMethodName());
    }
}
