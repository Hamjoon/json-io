package com.cedarsoftware.io.reflect;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import sun.reflect.ReflectionFactory;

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
 * no public constructor) and manipulates its private fields directly to verify
 * the behaviour.
 */
public class Accessor_getUniqueFieldName_10_STest {

    /**
     * Creates an {@code Accessor} instance without invoking any constructor.
     * This works even when the class does not expose a no‑arg constructor.
     */
    private Accessor createAccessorInstance() throws Exception {
        // Use the serialization magic to obtain a constructor that bypasses the
        // class's own constructors.
        Constructor<Object> objCtor = Object.class.getDeclaredConstructor();
        Constructor<Accessor> accessorCtor = ReflectionFactory.getReflectionFactory()
                .newConstructorForSerialization(Accessor.class, objCtor);
        accessorCtor.setAccessible(true);
        return accessorCtor.newInstance();
    }

    @Test
    public void testGetUniqueFieldName() throws Exception {
        // Obtain an Accessor instance without calling any of its real constructors.
        Accessor accessor = createAccessorInstance();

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
