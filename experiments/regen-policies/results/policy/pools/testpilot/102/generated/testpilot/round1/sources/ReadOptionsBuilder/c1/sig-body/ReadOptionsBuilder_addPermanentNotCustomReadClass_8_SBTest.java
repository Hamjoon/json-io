package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Set;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNotCustomReadClass_8_SBTest {

    // A simple class used for testing
    private static class DummyTestClass {}

    @Test
    public void testAddPermanentNotCustomReadClass() throws Exception {
        // Access the internal set that stores the permanent not‑custom‑read classes
        Field field = ReadOptionsBuilder.class.getDeclaredField("BASE_NOT_CUSTOM_READ");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> baseNotCustomRead = (Set<Class<?>>) field.get(null);

        // Ensure the test class is not already present
        assertFalse("Pre‑condition failed: set should not contain DummyTestClass",
                baseNotCustomRead.contains(DummyTestClass.class));

        // Record the size before adding
        int sizeBefore = baseNotCustomRead.size();

        // Invoke the method under test
        ReadOptionsBuilder.addPermanentNotCustomReadClass(DummyTestClass.class);

        // Verify that the class was added
        assertTrue("BASE_NOT_CUSTOM_READ should contain DummyTestClass after addition",
                baseNotCustomRead.contains(DummyTestClass.class));

        // Verify that the size increased by exactly one
        assertEquals("Set size should increase by one after addition",
                sizeBefore + 1, baseNotCustomRead.size());

        // Clean up: remove the test class to avoid side‑effects on other tests
        baseNotCustomRead.remove(DummyTestClass.class);
    }
}
