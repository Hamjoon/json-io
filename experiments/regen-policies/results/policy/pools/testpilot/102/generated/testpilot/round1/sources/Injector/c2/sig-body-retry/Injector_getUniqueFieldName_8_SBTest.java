package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import sun.misc.Unsafe;

/**
 * Tests for {@link Injector#getUniqueFieldName()}.
 *
 * The original test attempted to instantiate {@link Injector} via a no‑arg constructor,
 * which does not exist.  To create an instance without invoking any constructor we use
 * {@link Unsafe#allocateInstance(Class)}.  This allows us to set the private field
 * {@code uniqueFieldName} via reflection and verify that {@code getUniqueFieldName()}
 * returns the injected value.
 */
public class Injector_getUniqueFieldName_8_SBTest {

    @Test
    public void testGetUniqueFieldName() throws Exception {
        // Obtain the Unsafe instance (theUnsafe is a private static field)
        Field unsafeField = Unsafe.class.getDeclaredField("theUnsafe");
        unsafeField.setAccessible(true);
        Unsafe unsafe = (Unsafe) unsafeField.get(null);

        // Allocate an Injector instance without calling any constructor
        Injector injector = (Injector) unsafe.allocateInstance(Injector.class);

        // Initially the unique field name should be null
        assertNull("uniqueFieldName should be null before it is set",
                injector.getUniqueFieldName());

        // Set the private field 'uniqueFieldName' to a known value
        Field uniqueField = Injector.class.getDeclaredField("uniqueFieldName");
        uniqueField.setAccessible(true);
        String expectedName = "myUniqueField_123";
        uniqueField.set(injector, expectedName);

        // Verify that getUniqueFieldName returns the value we injected
        assertEquals("getUniqueFieldName should return the value set via reflection",
                expectedName, injector.getUniqueFieldName());
    }
}
