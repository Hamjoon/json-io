package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Set;

public class WriteOptionsBuilder_addPermanentNotCustomWrittenClass_6_SBTest {

    @Test
    public void testAddPermanentNotCustomWrittenClass() throws Exception {
        // The class we will add to the permanent not‑custom‑written set
        Class<?> testClass = String.class;

        // Use reflection to obtain the private static field BASE_NOT_CUSTOM_WRITTEN
        Field baseField = WriteOptionsBuilder.class.getDeclaredField("BASE_NOT_CUSTOM_WRITTEN");
        baseField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> baseSet = (Set<Class<?>>) baseField.get(null);

        // Remember the original state so we can restore it after the test
        boolean originallyContained = baseSet.contains(testClass);
        int originalSize = baseSet.size();

        try {
            // Ensure the class is not already present (to make the test deterministic)
            if (originallyContained) {
                baseSet.remove(testClass);
                originalSize--; // adjust expected size after removal
            }

            // Call the method under test
            WriteOptionsBuilder.addPermanentNotCustomWrittenClass(testClass);

            // Verify that the class was added
            assertTrue("BASE_NOT_CUSTOM_WRITTEN should contain the test class after addition",
                    baseSet.contains(testClass));

            // Verify that the size increased by exactly one
            assertEquals("BASE_NOT_CUSTOM_WRITTEN size should increase by one",
                    originalSize + 1, baseSet.size());
        } finally {
            // Clean up: remove the test class if we added it, restoring original state
            if (baseSet.contains(testClass) && !originallyContained) {
                baseSet.remove(testClass);
            }
            // If the class was originally present, ensure it is still present
            if (originallyContained && !baseSet.contains(testClass)) {
                baseSet.add(testClass);
            }
        }
    }
}
