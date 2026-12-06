package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNonRef_5_SBDTest {

    /** Simple class used only for this test */
    private static final class TestBean {}

    @Test
    public void testAddPermanentNonRef() {
        // 1. Verify that the class is *not* considered a permanent non‑referenceable class
        WriteOptions before = WriteOptionsBuilder.create();
        assertFalse("TestBean should not be non‑referenceable before registration",
                before.isNonReferenceable(TestBean.class));

        // 2. Register the class as a permanent non‑referenceable type
        WriteOptionsBuilder.addPermanentNonRef(TestBean.class);

        // 3. Build a new WriteOptions instance and verify the registration took effect
        WriteOptions after = WriteOptionsBuilder.create();
        assertTrue("TestBean should be non‑referenceable after registration",
                after.isNonReferenceable(TestBean.class));

        // 4. Clean up the static state so that other tests are not polluted
        try {
            java.lang.reflect.Field field = WriteOptionsBuilder.class.getDeclaredField("BASE_NON_REFS");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            java.util.Set<Class<?>> set = (java.util.Set<Class<?>>) field.get(null);
            set.remove(TestBean.class);
        } catch (Exception e) {
            fail("Failed to clean up permanent non‑referenceable registration: " + e);
        }
    }
}
