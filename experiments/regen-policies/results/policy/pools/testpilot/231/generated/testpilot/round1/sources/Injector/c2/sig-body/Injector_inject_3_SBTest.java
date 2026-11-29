package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import sun.misc.Unsafe;

/**
 * Tests for {@link Injector#inject(Object, Object)}.
 *
 * The test focuses on the null‑object guard clause, which is exercised
 * without needing any of the internal injection mechanisms (VarHandle,
 * MethodHandle, or reflective Field.set).  An {@link Injector} instance
 * is created via {@link Unsafe#allocateInstance(Class)} to avoid invoking
 * any constructor logic that might depend on unavailable runtime state.
 */
public class Injector_inject_3_SBTest {

    @Test
    public void testInject() throws Exception {
        // Obtain the Unsafe instance (required for allocation without constructor)
        Field unsafeField = Unsafe.class.getDeclaredField("theUnsafe");
        unsafeField.setAccessible(true);
        Unsafe unsafe = (Unsafe) unsafeField.get(null);

        // Allocate an Injector instance without running any constructor code.
        Injector injector = (Injector) unsafe.allocateInstance(Injector.class);

        // Verify that invoking inject with a null target object throws the expected exception.
        try {
            injector.inject(null, "anyValue");
            fail("Expected JsonIoException to be thrown when target object is null");
        } catch (JsonIoException e) {
            // The message should contain the specific wording used in the source.
            assertTrue("Exception message should mention attempting to set field on null object",
                    e.getMessage().contains("Attempting to set field"));
        }
    }
}
