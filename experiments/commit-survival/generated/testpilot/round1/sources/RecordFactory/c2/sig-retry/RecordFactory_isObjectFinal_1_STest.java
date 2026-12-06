package com.cedarsoftware.io.factory;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Test that {@link RecordFactory#isObjectFinal()} correctly identifies records (which are
 * implicitly final) and non‑record classes.
 *
 * The {@code RecordFactory} in this project provides only a no‑arg constructor.
 * The class it should operate on is stored in a private {@code Class<?>} field.
 * This test uses reflection to inject the target class into the factory instance
 * before invoking {@code isObjectFinal()}.
 */
public class RecordFactory_isObjectFinal_1_STest {

    // A simple Java record (implicitly final)
    public record SampleRecord(int id, String name) {}

    // A regular (non‑record) class for contrast
    public static class NormalClass {}

    @Test
    public void testIsObjectFinal() throws Exception {
        // ---- Record (should be reported as final) ----
        RecordFactory recordFactory = new RecordFactory();
        injectTargetClass(recordFactory, SampleRecord.class);
        assertTrue("RecordFactory should consider a record final",
                recordFactory.isObjectFinal());

        // ---- Normal class (should NOT be reported as final) ----
        RecordFactory normalFactory = new RecordFactory();
        injectTargetClass(normalFactory, NormalClass.class);
        assertFalse("RecordFactory should not consider a non‑record class final",
                normalFactory.isObjectFinal());
    }

    /**
     * Uses reflection to set the private {@code Class<?>} field inside {@link RecordFactory}
     * to the supplied {@code targetClass}. The exact field name is not relied upon; the
     * first field of type {@code Class} is used.
     *
     * @param factory     the RecordFactory instance to modify
     * @param targetClass the class that the factory should treat as its target
     * @throws Exception if reflection fails or no suitable field is found
     */
    private static void injectTargetClass(RecordFactory factory, Class<?> targetClass) throws Exception {
        for (Field field : factory.getClass().getDeclaredFields()) {
            if (Class.class.isAssignableFrom(field.getType())) {
                field.setAccessible(true);
                field.set(factory, targetClass);
                return;
            }
        }
        throw new IllegalStateException("RecordFactory does not contain a Class<?> field to inject");
    }
}
