package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNotCustomReadClass_8_SBDTest {

    // a simple dummy class used only for this test
    private static class DummyClass {}

    @Test
    public void testAddPermanentNotCustomReadClass() throws Exception {
        // Ensure the dummy class is not already present (defensive)
        removeFromPermanentSetIfPresent(DummyClass.class);

        // Add the dummy class permanently
        ReadOptionsBuilder.addPermanentNotCustomReadClass(DummyClass.class);

        // Build a fresh ReadOptions instance
        ReadOptions options = new ReadOptionsBuilder().build();

        // Verify that the dummy class appears in the not‑custom read class set
        Set<Class<?>> notCustomSet = getNotCustomReadClasses(options);
        assertTrue("DummyClass should be present in the not‑custom read set", notCustomSet.contains(DummyClass.class));

        // Clean up: remove the dummy class from the permanent set so other tests are not affected
        removeFromPermanentSetIfPresent(DummyClass.class);
    }

    /**
     * Uses reflection to obtain the Set<Class<?>> returned by ReadOptions#getNotCustomReadClasses()
     * (the method is package‑private in the library, so we fall back to field access if needed).
     */
    @SuppressWarnings("unchecked")
    private static Set<Class<?>> getNotCustomReadClasses(ReadOptions options) throws Exception {
        try {
            // Prefer a public getter if it exists
            return (Set<Class<?>>) options.getClass()
                    .getMethod("getNotCustomReadClasses")
                    .invoke(options);
        } catch (NoSuchMethodException e) {
            // Fall back to the private field named "notCustomReadClasses"
            Field f = options.getClass().getDeclaredField("notCustomReadClasses");
            f.setAccessible(true);
            return (Set<Class<?>>) f.get(options);
        }
    }

    /**
     * Removes a class from the static permanent set used by ReadOptionsBuilder.
     * This keeps the test isolated and prevents side‑effects for other tests.
     */
    @SuppressWarnings("unchecked")
    private static void removeFromPermanentSetIfPresent(Class<?> clazz) throws Exception {
        Field baseSetField = ReadOptionsBuilder.class.getDeclaredField("BASE_NOT_CUSTOM_READ");
        baseSetField.setAccessible(true);
        Set<Class<?>> baseSet = (Set<Class<?>>) baseSetField.get(null);
        baseSet.remove(clazz);
    }
}
