package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNotCustomWrittenClass_6_SBDTest {

    @Test
    public void testAddPermanentNotCustomWrittenClass() throws Exception {
        // Obtain the private static field that holds the permanent not‑custom‑written classes.
        Field field = WriteOptionsBuilder.class.getDeclaredField("BASE_NOT_CUSTOM_WRITTEN");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> baseSet = (Set<Class<?>>) field.get(null);

        // Ensure a clean state before the test.
        baseSet.clear();

        // The class we will add.
        Class<?> testClass = String.class;

        // Call the method under test.
        WriteOptionsBuilder.addPermanentNotCustomWrittenClass(testClass);

        // Verify that the class was added to the internal set.
        assertTrue("The class should be present in BASE_NOT_CUSTOM_WRITTEN after adding",
                baseSet.contains(testClass));

        // Clean up for other tests.
        baseSet.clear();
    }
}
