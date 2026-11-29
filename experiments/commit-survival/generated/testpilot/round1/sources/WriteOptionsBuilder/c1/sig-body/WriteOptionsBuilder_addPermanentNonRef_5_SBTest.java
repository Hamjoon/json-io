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
        // Obtain the internal BASE_NON_REFS set via reflection.
        Field field = WriteOptionsBuilder.class.getDeclaredField("BASE_NON_REFS");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> baseNonRefs = (Set<Class<?>>) field.get(null);

        // Ensure a clean state for the test.
        baseNonRefs.clear();

        // Call the method under test.
        WriteOptionsBuilder.addPermanentNonRef(Dummy.class);

        // Verify that the class was added to the set.
        assertTrue("BASE_NON_REFS should contain Dummy after addPermanentNonRef",
                baseNonRefs.contains(Dummy.class));

        // Adding the same class again should not cause an error and the set should still contain it.
        WriteOptionsBuilder.addPermanentNonRef(Dummy.class);
        assertEquals("BASE_NON_REFS should contain exactly one entry for Dummy",
                1, baseNonRefs.stream().filter(c -> c == Dummy.class).count());
    }
}
