package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Set;

public class WriteOptionsBuilder_addPermanentNonRef_5_SBDTest {

    // Simple dummy class used for testing
    private static class DummyClass {}

    @Test
    public void testAddPermanentNonRef() throws Exception {
        // Access the private static BASE_NON_REFS field via reflection
        Field field = WriteOptionsBuilder.class.getDeclaredField("BASE_NON_REFS");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> baseNonRefs = (Set<Class<?>>) field.get(null);

        // Ensure a clean state: remove DummyClass if it was left over from a previous run
        baseNonRefs.remove(DummyClass.class);

        // Verify that DummyClass is not present initially
        assertFalse("DummyClass should not be present before adding", baseNonRefs.contains(DummyClass.class));

        // Call the method under test
        WriteOptionsBuilder.addPermanentNonRef(DummyClass.class);

        // Verify that DummyClass has been added
        assertTrue("DummyClass should be present after adding", baseNonRefs.contains(DummyClass.class));

        // Clean up to avoid side‑effects for other tests
        baseNonRefs.remove(DummyClass.class);
        assertFalse("DummyClass should be removed during cleanup", baseNonRefs.contains(DummyClass.class));
    }
}
