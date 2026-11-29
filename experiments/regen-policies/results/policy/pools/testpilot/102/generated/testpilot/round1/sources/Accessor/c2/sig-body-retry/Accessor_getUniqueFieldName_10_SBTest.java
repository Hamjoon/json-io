package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Tests the {@link Accessor#getUniqueFieldName()} method.
 */
public class Accessor_getUniqueFieldName_10_SBTest {

    @Test
    public void testGetUniqueFieldName() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create an instance of Accessor.
        //    The class does not expose a public no‑arg constructor, so we use
        //    reflection to obtain any accessible constructor (including the
        //    default one if it exists) and instantiate the object.
        // --------------------------------------------------------------------
        Constructor<Accessor> ctor;
        try {
            // Try the no‑arg constructor first (it may be package‑private)
            ctor = Accessor.class.getDeclaredConstructor();
        } catch (NoSuchMethodException e) {
            // Fallback: use the most permissive constructor (the first one we find)
            @SuppressWarnings("unchecked")
            Constructor<Accessor> fallback = (Constructor<Accessor>) Accessor.class.getDeclaredConstructors()[0];
            ctor = fallback;
        }
        ctor.setAccessible(true);
        Accessor accessor = ctor.newInstance();

        // --------------------------------------------------------------------
        // 2. Verify the default value (should be null before any assignment)
        // --------------------------------------------------------------------
        assertNull("Unique field name should be null before it is set", accessor.getUniqueFieldName());

        // --------------------------------------------------------------------
        // 3. Set the private field 'uniqueFieldName' via reflection.
        // --------------------------------------------------------------------
        Field uniqueField = Accessor.class.getDeclaredField("uniqueFieldName");
        uniqueField.setAccessible(true);
        String expected = "myUniqueField";
        uniqueField.set(accessor, expected);

        // --------------------------------------------------------------------
        // 4. Assert that getUniqueFieldName() returns the value we injected.
        // --------------------------------------------------------------------
        assertEquals("getUniqueFieldName should return the value assigned to the private field",
                     expected, accessor.getUniqueFieldName());
    }
}
