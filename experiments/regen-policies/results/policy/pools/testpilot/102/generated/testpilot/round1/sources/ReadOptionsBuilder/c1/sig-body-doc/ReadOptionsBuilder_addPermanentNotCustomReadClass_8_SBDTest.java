package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNotCustomReadClass_8_SBDTest {

    /**
     * Verifies that {@code ReadOptionsBuilder.addPermanentNotCustomReadClass(Class)} adds the supplied class to the
     * permanent “not‑custom” read list such that any subsequently created {@code ReadOptions} (via a fresh
     * {@code ReadOptionsBuilder}) contains the class.
     */
    @Test
    public void testAddPermanentNotCustomReadClass() throws Exception {
        // a dummy class that is not part of the library's default not‑custom list
        class Dummy {}

        // -----------------------------------------------------------------
        // 1. Verify that a fresh builder does NOT contain Dummy initially
        // -----------------------------------------------------------------
        ReadOptionsBuilder freshBuilder1 = new ReadOptionsBuilder();
        Set<Class<?>> notCustomSet1 = getNotCustomSetFromBuilder(freshBuilder1);
        assertFalse("Dummy should not be present before adding permanently", notCustomSet1.contains(Dummy.class));

        // -----------------------------------------------------------------
        // 2. Add Dummy permanently
        // -----------------------------------------------------------------
        ReadOptionsBuilder.addPermanentNotCustomReadClass(Dummy.class);

        // -----------------------------------------------------------------
        // 3. Verify that a NEW builder now contains Dummy
        // -----------------------------------------------------------------
        ReadOptionsBuilder freshBuilder2 = new ReadOptionsBuilder();
        Set<Class<?>> notCustomSet2 = getNotCustomSetFromBuilder(freshBuilder2);
        assertTrue("Dummy should be present after permanent addition", notCustomSet2.contains(Dummy.class));

        // -----------------------------------------------------------------
        // 4. Clean‑up: remove Dummy from the static permanent set so other tests are not polluted
        // -----------------------------------------------------------------
        removeFromPermanentSet(Dummy.class);
    }

    /**
     * Retrieves the internal {@code notCustomReadClasses} set from a {@code ReadOptionsBuilder}
     * via reflection.
     */
    @SuppressWarnings("unchecked")
    private static Set<Class<?>> getNotCustomSetFromBuilder(ReadOptionsBuilder builder) throws Exception {
        Field field = ReadOptionsBuilder.class.getDeclaredField("notCustomReadClasses");
        field.setAccessible(true);
        return (Set<Class<?>>) field.get(builder);
    }

    /**
     * Removes a class from the static {@code BASE_NOT_CUSTOM_READ} set used by the builder.
     * This method is only used for test clean‑up.
     */
    @SuppressWarnings("unchecked")
    private static void removeFromPermanentSet(Class<?> clazz) throws Exception {
        Field baseField = ReadOptionsBuilder.class.getDeclaredField("BASE_NOT_CUSTOM_READ");
        baseField.setAccessible(true);
        Set<Class<?>> baseSet = (Set<Class<?>>) baseField.get(null);
        baseSet.remove(clazz);
    }
}
