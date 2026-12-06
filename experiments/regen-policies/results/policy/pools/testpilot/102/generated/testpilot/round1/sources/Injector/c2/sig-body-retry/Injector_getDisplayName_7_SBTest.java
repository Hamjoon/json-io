package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import sun.misc.Unsafe;

/**
 * Fixed test for {@link Injector#getDisplayName()}.
 *
 * The original test attempted to instantiate {@code Injector} via a no‑arg constructor,
 * which does not exist.  This version creates an instance without invoking any constructor
 * by using {@link Unsafe#allocateInstance(Class)}.  The rest of the test remains unchanged:
 * it verifies the default value of {@code displayName}, sets the private field via reflection,
 * and checks that {@code getDisplayName()} returns the injected value.
 */
public class Injector_getDisplayName_7_SBTest {

    /**
     * Retrieves the {@link Unsafe} instance via reflection.
     *
     * @return the platform {@code Unsafe} instance
     * @throws Exception if the reflective access fails
     */
    private static Unsafe getUnsafe() throws Exception {
        Field unsafeField = Unsafe.class.getDeclaredField("theUnsafe");
        unsafeField.setAccessible(true);
        return (Unsafe) unsafeField.get(null);
    }

    @Test
    public void testGetDisplayName() throws Exception {
        // Create an Injector instance without invoking any constructor
        Unsafe unsafe = getUnsafe();
        Injector injector = (Injector) unsafe.allocateInstance(Injector.class);

        // 1. Verify the default value (should be null)
        assertNull("Display name should be null before it is set", injector.getDisplayName());

        // 2. Set the private field 'displayName' via reflection
        Field displayNameField = Injector.class.getDeclaredField("displayName");
        displayNameField.setAccessible(true);
        String expected = "TestDisplayName";
        displayNameField.set(injector, expected);

        // 3. Verify that getDisplayName returns the value we injected
        assertEquals("getDisplayName should return the value set via reflection",
                     expected, injector.getDisplayName());
    }
}
