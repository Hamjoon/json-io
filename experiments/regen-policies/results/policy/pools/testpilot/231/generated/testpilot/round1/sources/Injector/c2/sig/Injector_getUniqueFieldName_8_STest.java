package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashSet;
import java.util.Set;

/**
 * Tests for {@link Injector#getUniqueFieldName()}.
 */
public class Injector_getUniqueFieldName_8_STest {

    @Test
    public void testGetUniqueFieldName() {
        Injector injector = new Injector();

        // Call the method several times and collect the results.
        Set<String> names = new HashSet<>();
        for (int i = 0; i < 5; i++) {
            String name = injector.getUniqueFieldName();
            // The name must be non‑null and non‑empty.
            assertNotNull("Returned name should not be null", name);
            assertFalse("Returned name should not be empty", name.isEmpty());

            // Each name must be unique across calls.
            assertTrue("Returned name must be unique", names.add(name));
        }

        // Additional sanity check: the set should contain exactly 5 entries.
        assertEquals("Exactly five unique names should have been generated", 5, names.size());
    }
}
