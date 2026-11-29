package com.cedarsoftware.io.reflect;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;

/**
 * Test that the {@link Accessor#isPublic()} method correctly reflects the value of the
 * private {@code isPublic} field, regardless of how the {@link Accessor} instance was
 * constructed.
 *
 * The {@code Accessor} class does not have a no‑arg constructor – it requires several
 * arguments (Field, MethodHandle, name, type, isStatic, isPublic).  For the purpose of
 * this test we can safely pass {@code null} or dummy values for the first five arguments,
 * because the test only exercises the {@code isPublic()} getter after manually setting
 * the private field via reflection.
 */
public class Accessor_isPublic_12_SBTest {

    @Test
    public void testIsPublic() throws Exception {
        // Dummy arguments required by the Accessor constructor.
        Field   dummyField   = null;
        MethodHandle dummyMH = null;
        String  dummyName   = "";
        String  dummyType   = "";
        boolean dummyStatic = false;
        boolean dummyPublic = false; // initial value – will be overwritten via reflection

        // Create two concrete Accessor instances using the required constructor.
        Accessor accessorTrue  = new Accessor(dummyField, dummyMH, dummyName, dummyType, dummyStatic, dummyPublic);
        Accessor accessorFalse = new Accessor(dummyField, dummyMH, dummyName, dummyType, dummyStatic, dummyPublic);

        // Access the private boolean field named "isPublic".
        Field isPublicField = Accessor.class.getDeclaredField("isPublic");
        isPublicField.setAccessible(true);

        // Set the field to true and verify the getter returns true.
        isPublicField.setBoolean(accessorTrue, true);
        assertTrue("Accessor should report public when isPublic field is true",
                accessorTrue.isPublic());

        // Set the field to false and verify the getter returns false.
        isPublicField.setBoolean(accessorFalse, false);
        assertFalse("Accessor should report non‑public when isPublic field is false",
                accessorFalse.isPublic());
    }
}
