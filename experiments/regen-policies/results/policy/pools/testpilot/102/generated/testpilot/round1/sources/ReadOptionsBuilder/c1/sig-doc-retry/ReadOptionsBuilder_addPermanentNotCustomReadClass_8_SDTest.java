package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNotCustomReadClass_8_SDTest {

    // a simple dummy class used only for this test
    private static class DummyClass {}

    @Test
    public void testAddPermanentNotCustomReadClass() throws Exception {
        // -----------------------------------------------------------------
        // 1. Ensure the permanent set does not already contain DummyClass.
        //    (We clean it up after the test, but we also remove it now in case
        //     a previous test left it there.)
        // -----------------------------------------------------------------
        Field permField = ReadOptionsBuilder.class.getDeclaredField("PERMANENT_NOT_CUSTOM_READ_CLASSES");
        permField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> permanentSet = (Set<Class<?>>) permField.get(null);
        permanentSet.remove(DummyClass.class);

        // -----------------------------------------------------------------
        // 2. Call the static method under test.
        // -----------------------------------------------------------------
        ReadOptionsBuilder.addPermanentNotCustomReadClass(DummyClass.class);

        // -----------------------------------------------------------------
        // 3. Build a fresh ReadOptions instance and verify that the dummy class
        //    is present in its not‑custom‑read list.
        // -----------------------------------------------------------------
        ReadOptions options = new ReadOptionsBuilder().build();

        // The ReadOptions class does not expose a public getter for the
        // not‑custom‑read set, so we obtain it via reflection.
        Field notCustomField = ReadOptions.class.getDeclaredField("notCustomReadClasses");
        notCustomField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustom = (Set<Class<?>>) notCustomField.get(options);

        assertNotNull("Not‑custom read class set should not be null", notCustom);
        assertTrue("DummyClass should be registered as a permanent not‑custom read class",
                notCustom.contains(DummyClass.class));

        // -----------------------------------------------------------------
        // 4. Clean up – remove the dummy class from the permanent set so that
        //    other tests are not affected.
        // -----------------------------------------------------------------
        permanentSet.remove(DummyClass.class);
    }
}
