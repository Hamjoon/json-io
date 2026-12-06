package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNotCustomReadClass_8_SBDTest {

    @Test
    public void testAddPermanentNotCustomReadClass() throws Exception {
        // A simple class used only for this test
        class Dummy {}

        // Access the internal static set that holds the permanent “not‑custom” classes
        Field baseSetField = ReadOptionsBuilder.class.getDeclaredField("BASE_NOT_CUSTOM_READ");
        baseSetField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> baseSet = (Set<Class<?>>) baseSetField.get(null);

        // Ensure a clean start – remove the test class if it was left over from a previous run
        baseSet.remove(Dummy.class);
        assertFalse("Pre‑condition failed: set should not contain Dummy before test", baseSet.contains(Dummy.class));

        // Invoke the method under test
        ReadOptionsBuilder.addPermanentNotCustomReadClass(Dummy.class);

        // Verify that the class was added to the permanent set
        assertTrue("Dummy class should have been added to BASE_NOT_CUSTOM_READ", baseSet.contains(Dummy.class));

        // Clean‑up: remove the test class so it does not affect other tests
        baseSet.remove(Dummy.class);
        assertFalse("Cleanup failed: set should no longer contain Dummy", baseSet.contains(Dummy.class));
    }
}
