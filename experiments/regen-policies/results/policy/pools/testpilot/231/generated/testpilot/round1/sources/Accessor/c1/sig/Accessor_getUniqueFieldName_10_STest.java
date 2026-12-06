package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Tests for {@link Accessor#getUniqueFieldName()}.
 *
 * The {@code Accessor} class stores a logical field name (the name of the
 * property) and, optionally, a unique name that is used when the same logical
 * name appears more than once in a class hierarchy.  The contract of
 * {@code getUniqueFieldName()} is:
 * <ul>
 *   <li>If a unique name has been set, it is returned.</li>
 *   <li>Otherwise the logical name is returned.</li>
 * </ul>
 *
 * This test creates an {@code Accessor} instance via reflection (the class has
 * a package‑private no‑arg constructor) and manipulates its private fields
 * directly to verify the behaviour.
 */
public class Accessor_getUniqueFieldName_10_STest {

    @Test
    public void testGetUniqueFieldName() throws Exception {
        // Obtain the no‑arg constructor (it is package‑private) and instantiate.
        Constructor<Accessor> ctor = Accessor.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        Accessor accessor = ctor.newInstance();

        // Access the private fields that back the accessor.
        Field nameField = Accessor.class.getDeclaredField("name");
        nameField.setAccessible(true);
        Field uniqueNameField = Accessor.class.getDeclaredField("uniqueName");
        uniqueNameField.setAccessible(true);

        // 1. When only the logical name is set, getUniqueFieldName() should return it.
        nameField.set(accessor, "myField");
        uniqueNameField.set(accessor, null); // ensure no unique name
        assertEquals("myField", accessor.getUniqueFieldName());

        // 2. When a unique name is supplied, it should be returned instead of the logical name.
        uniqueNameField.set(accessor, "myField_1");
        assertEquals("myField_1", accessor.getUniqueFieldName());

        // 3. Changing the logical name after a unique name is set must not affect the result.
        nameField.set(accessor, "otherField");
        assertEquals("myField_1", accessor.getUniqueFieldName());

        // 4. Resetting the unique name to null falls back to the (new) logical name.
        uniqueNameField.set(accessor, null);
        assertEquals("otherField", accessor.getUniqueFieldName());
    }
}
