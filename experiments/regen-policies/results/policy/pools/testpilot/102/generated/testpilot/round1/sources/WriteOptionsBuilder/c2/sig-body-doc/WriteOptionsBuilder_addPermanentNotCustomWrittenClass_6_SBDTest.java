package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNotCustomWrittenClass_6_SBDTest {

    /**
     * Verifies that {@link WriteOptionsBuilder#addPermanentNotCustomWrittenClass(Class)} adds the supplied
     * class to the internal permanent‑not‑custom‑written set.
     *
     * The test accesses the private static {@code BASE_NOT_CUSTOM_WRITTEN} field via reflection,
     * ensures the test class is not already present, invokes the method under test, and then
     * asserts that the class is now contained in the set.  Finally the test cleans up by
     * removing the class from the set so that other tests are not affected.
     */
    @Test
    public void testAddPermanentNotCustomWrittenClass() throws Exception {
        // The class we will add – using an inner test class to avoid colliding with real types.
        class DummyClass {}

        // Obtain the private static Set<Class<?>> BASE_NOT_CUSTOM_WRITTEN from WriteOptionsBuilder.
        Field field = WriteOptionsBuilder.class.getDeclaredField("BASE_NOT_CUSTOM_WRITTEN");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> baseSet = (Set<Class<?>>) field.get(null);

        // Ensure a clean start: remove the class if it somehow already exists.
        baseSet.remove(DummyClass.class);
        assertFalse("Pre‑condition failed: set should not contain DummyClass", baseSet.contains(DummyClass.class));

        // Call the method under test.
        WriteOptionsBuilder.addPermanentNotCustomWrittenClass(DummyClass.class);

        // Verify that the class was added.
        assertTrue("BASE_NOT_CUSTOM_WRITTEN should contain DummyClass after addition",
                baseSet.contains(DummyClass.class));

        // Clean up – remove the class so the static state does not leak to other tests.
        baseSet.remove(DummyClass.class);
        assertFalse("Cleanup failed: set should no longer contain DummyClass", baseSet.contains(DummyClass.class));
    }
}
