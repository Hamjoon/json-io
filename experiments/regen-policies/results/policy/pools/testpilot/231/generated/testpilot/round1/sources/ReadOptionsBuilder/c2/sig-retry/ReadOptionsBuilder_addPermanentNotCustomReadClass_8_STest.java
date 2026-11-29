package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNotCustomReadClass_8_STest {

    /** Simple dummy class used for the test */
    private static class Dummy {}

    /** Helper to read a private field via reflection. */
    @SuppressWarnings("unchecked")
    private static <T> T getPrivateField(Object target, String fieldName) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return (T) f.get(target);
        } catch (NoSuchFieldException e) {
            // try superclass (ReadOptions extends Object, but just in case)
            Class<?> sup = target.getClass().getSuperclass();
            while (sup != null) {
                try {
                    Field f = sup.getDeclaredField(fieldName);
                    f.setAccessible(true);
                    return (T) f.get(target);
                } catch (NoSuchFieldException ignored) {
                    sup = sup.getSuperclass();
                }
            }
            throw new AssertionError("Field '" + fieldName + "' not found in " + target.getClass(), e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access field '" + fieldName + "'", e);
        }
    }

    @Test
    public void testAddPermanentNotCustomReadClass() {
        // Arrange – create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act – add Dummy to the permanent‑not‑custom‑read list and build the options
        builder.addPermanentNotCustomReadClass(Dummy.class);
        ReadOptions options = builder.build();

        // Assert – the class must appear in the permanent‑not‑custom‑read set
        assertNotNull("ReadOptions should not be null", options);

        Set<Class<?>> notCustomSet = getPrivateField(options, "permanentNotCustomReadClasses");
        assertNotNull("Internal set of permanent not‑custom read classes should exist", notCustomSet);
        assertTrue("Dummy class should be registered as permanent not‑custom read",
                notCustomSet.contains(Dummy.class));

        // It must NOT be present in the permanent‑custom‑read set
        Set<Class<?>> customSet = getPrivateField(options, "permanentCustomReadClasses");
        assertNotNull("Internal set of permanent custom read classes should exist", customSet);
        assertFalse("Dummy class must not be in permanent custom read set",
                customSet.contains(Dummy.class));

        // Adding the same class again must not create duplicates (size stays the same)
        int sizeBefore = notCustomSet.size();
        builder.addPermanentNotCustomReadClass(Dummy.class);
        ReadOptions optionsAfter = builder.build();
        Set<Class<?>> notCustomSetAfter = getPrivateField(optionsAfter, "permanentNotCustomReadClasses");
        int sizeAfter = notCustomSetAfter.size();

        assertEquals("Adding the same class twice should not increase the set size",
                sizeBefore, sizeAfter);
    }
}
