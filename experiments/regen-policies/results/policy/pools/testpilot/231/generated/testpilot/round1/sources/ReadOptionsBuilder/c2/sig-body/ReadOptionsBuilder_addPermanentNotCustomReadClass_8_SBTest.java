package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Set;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNotCustomReadClass_8_SBTest {

    // Simple dummy class used for testing
    private static class Dummy {}

    @Test
    public void testAddPermanentNotCustomReadClass() throws Exception {
        // Obtain the private static field that holds the permanent not‑custom‑read classes
        Field field = ReadOptionsBuilder.class.getDeclaredField("BASE_NOT_CUSTOM_READ");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> baseNotCustomRead = (Set<Class<?>>) field.get(null);

        // Ensure a clean state before the test
        baseNotCustomRead.clear();
        assertFalse("Set should not contain Dummy before adding", baseNotCustomRead.contains(Dummy.class));

        // Invoke the method under test
        ReadOptionsBuilder.addPermanentNotCustomReadClass(Dummy.class);

        // Verify that the class was added
        assertTrue("Set should contain Dummy after adding", baseNotCustomRead.contains(Dummy.class));
        assertEquals("Set should contain exactly one entry", 1, baseNotCustomRead.size());

        // Adding the same class again should not create duplicates
        ReadOptionsBuilder.addPermanentNotCustomReadClass(Dummy.class);
        assertTrue("Set should still contain Dummy after duplicate add", baseNotCustomRead.contains(Dummy.class));
        assertEquals("Set size should remain unchanged after duplicate add", 1, baseNotCustomRead.size());
    }
}
