package com.cedarsoftware.io.reflect;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.Set;

/**
 * Tests for {@link Injector#getUniqueFieldName()}.
 */
public class Injector_getUniqueFieldName_8_STest {

    @Test
    public void testGetUniqueFieldName() {
        // The Injector class does not expose a no‑arg constructor.
        // For the purpose of testing {@code getUniqueFieldName()} we can
        // safely use the constructor that accepts a Field, two Strings and a boolean,
        // passing {@code null} / {@code false} because the method does not depend on
        // any of those values.
        Injector injector = new Injector((Field) null, null, null, false);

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
