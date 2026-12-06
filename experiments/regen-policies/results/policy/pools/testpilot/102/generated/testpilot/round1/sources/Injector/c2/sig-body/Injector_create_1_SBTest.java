package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class Injector_create_1_SBTest {

    @Test
    public void testCreate() throws Exception {
        // Simple class with a mutable (non‑final) and an immutable (final) field.
        class Sample {
            public int mutable = 5;
            public final int immutable = 10;
        }

        // Obtain the reflective Field objects.
        Field mutableField = Sample.class.getDeclaredField("mutable");
        Field immutableField = Sample.class.getDeclaredField("immutable");

        // Create Injector instances for each field.
        Injector mutableInjector = Injector.create(mutableField, "mutableUnique");
        Injector immutableInjector = Injector.create(immutableField, "immutableUnique");

        // Basic sanity checks.
        assertNotNull("Injector for mutable field should not be null", mutableInjector);
        assertNotNull("Injector for immutable field should not be null", immutableInjector);

        // Extract the internal MethodHandle (if any) from each Injector via reflection.
        MethodHandle mutableHandle = extractMethodHandle(mutableInjector);
        MethodHandle immutableHandle = extractMethodHandle(immutableInjector);

        // For a non‑final field we expect a MethodHandle; for a final field we expect none.
        assertNotNull("Mutable field injector should contain a MethodHandle", mutableHandle);
        assertNull("Immutable (final) field injector should not contain a MethodHandle", immutableHandle);
    }

    /**
     * Uses reflection to locate the first field of type {@link MethodHandle}
     * inside the given Injector instance and returns its value.
     *
     * @param injector the Injector instance to inspect
     * @return the MethodHandle stored inside the Injector, or {@code null} if none is present
     * @throws Exception if reflection fails
     */
    private static MethodHandle extractMethodHandle(Object injector) throws Exception {
        for (Field f : injector.getClass().getDeclaredFields()) {
            if (MethodHandle.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                return (MethodHandle) f.get(injector);
            }
        }
        return null;
    }
}
