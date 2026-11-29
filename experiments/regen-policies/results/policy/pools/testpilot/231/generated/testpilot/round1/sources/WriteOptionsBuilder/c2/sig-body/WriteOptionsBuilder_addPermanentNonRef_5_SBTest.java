package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Set;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNonRef_5_SBTest {

    // Simple dummy class used for testing
    private static class Dummy {}

    @Test
    public void testAddPermanentNonRef() throws Exception {
        // Obtain the private static BASE_NON_REFS field via reflection
        Field baseNonRefsField = WriteOptionsBuilder.class.getDeclaredField("BASE_NON_REFS");
        baseNonRefsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> baseNonRefs = (Set<Class<?>>) baseNonRefsField.get(null);

        // Ensure a clean state for the Dummy class
        baseNonRefs.remove(Dummy.class);
        assertFalse("BASE_NON_REFS should not contain Dummy before test", baseNonRefs.contains(Dummy.class));

        // First addition – should add the class
        WriteOptionsBuilder.addPermanentNonRef(Dummy.class);
        assertTrue("BASE_NON_REFS should contain Dummy after first add", baseNonRefs.contains(Dummy.class));

        // Capture size after first addition
        int sizeAfterFirstAdd = baseNonRefs.size();

        // Second addition – should not create a duplicate entry
        WriteOptionsBuilder.addPermanentNonRef(Dummy.class);
        assertTrue("BASE_NON_REFS should still contain Dummy after second add", baseNonRefs.contains(Dummy.class));
        assertEquals("BASE_NON_REFS size should not increase on duplicate add",
                sizeAfterFirstAdd, baseNonRefs.size());
    }
}
