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
 * MethodHandle, or reflective Field.set). An {@link Injector} instance
 * is created via {@link Unsafe#allocateInstance(Class)} to avoid invoking
 * any constructor logic that might depend on unavailable runtime state.
 *
 * The failure in the original test was caused by the internal {@code field}
 * reference inside {@code Injector} being {@code null}.  The guard clause
 * that checks the target object is evaluated *after* the code attempts to
 * read the field name, which resulted in a {@link NullPointerException}.
 *
 * To fix the test we initialise the private {@code field} member with a
 * real {@link Field} instance (taken from a simple dummy class).  This
 * allows the guard clause to be exercised correctly and the expected
 * {@link JsonIoException} to be thrown.
 */
public class Injector_inject_3_SBTest {

    /** Simple dummy class used only to obtain a real {@link Field} instance. */
    private static class Dummy {
        public Object dummyField;
    }

    @Test
    public void testInject() throws Exception {
        // Obtain the Unsafe instance (required for allocation without constructor)
        Field unsafeField = Unsafe.class.getDeclaredField("theUnsafe");
        unsafeField.setAccessible(true);
        Unsafe unsafe = (Unsafe) unsafeField.get(null);

        // Allocate an Injector instance without running any constructor code.
        Injector injector = (Injector) unsafe.allocateInstance(Injector.class);

        // Initialise the private 'field' member of Injector with a real Field.
        // This prevents a NullPointerException when the guard clause is evaluated.
        Field injectorField = Injector.class.getDeclaredField("field");
        injectorField.setAccessible(true);
        Field dummyField = Dummy.class.getDeclaredField("dummyField");
        injectorField.set(injector, dummyField);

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
