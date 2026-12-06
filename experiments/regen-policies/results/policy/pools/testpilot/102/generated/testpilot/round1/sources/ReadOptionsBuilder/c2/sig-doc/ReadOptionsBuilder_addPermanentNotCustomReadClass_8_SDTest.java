package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNotCustomReadClass_8_SDTest {

    /** Simple class used only for this test */
    public static class DummyClass {}

    @Test
    public void testAddPermanentNotCustomReadClass() throws Exception {
        // -----------------------------------------------------------------
        // 1. Verify that a freshly built ReadOptions does NOT contain DummyClass
        // -----------------------------------------------------------------
        ReadOptionsBuilder builder1 = new ReadOptionsBuilder();
        Object readOptions1 = builder1.build();                     // actual type is ReadOptions
        Set<?> notCustomSet1 = getNotCustomReadClassSet(readOptions1);
        assertFalse("DummyClass should not be present before permanent registration",
                notCustomSet1.contains(DummyClass.class));

        // -----------------------------------------------------------------
        // 2. Register DummyClass permanently
        // -----------------------------------------------------------------
        ReadOptionsBuilder.addPermanentNotCustomReadClass(DummyClass.class);

        // -----------------------------------------------------------------
        // 3. Verify that a NEW ReadOptions instance now contains DummyClass
        // -----------------------------------------------------------------
        ReadOptionsBuilder builder2 = new ReadOptionsBuilder();
        Object readOptions2 = builder2.build();
        Set<?> notCustomSet2 = getNotCustomReadClassSet(readOptions2);
        assertTrue("DummyClass should be present after permanent registration",
                notCustomSet2.contains(DummyClass.class));

        // -----------------------------------------------------------------
        // 4. Clean‑up: remove DummyClass from the permanent set so other tests are not affected
        // -----------------------------------------------------------------
        removeFromPermanentSet(DummyClass.class);
    }

    /** Uses reflection to obtain the private Set<Class<?>> notCustomReadClassSet from a ReadOptions instance */
    @SuppressWarnings("unchecked")
    private static Set<?> getNotCustomReadClassSet(Object readOptions) throws Exception {
        Field f = readOptions.getClass().getDeclaredField("notCustomReadClassSet");
        f.setAccessible(true);
        return (Set<?>) f.get(readOptions);
    }

    /** Removes a class from the static permanent set inside ReadOptionsBuilder (used for test clean‑up) */
    @SuppressWarnings("unchecked")
    private static void removeFromPermanentSet(Class<?> clazz) throws Exception {
        Field f = ReadOptionsBuilder.class.getDeclaredField("permanentNotCustomReadClassSet");
        f.setAccessible(true);
        Set<Class<?>> set = (Set<Class<?>>) f.get(null);
        set.remove(clazz);
    }
}
