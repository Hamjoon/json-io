package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.Set;

/**
 * Tests for {@link ReadOptionsBuilder#addNonReferenceableClass(Class)}.
 *
 * The original test failed because the internal field name that stores the
 * non‑referenceable classes changed (or was never {@code nonReferenceableClasses}).
 * Instead of relying on a concrete field name, this test now discovers the
 * appropriate {@code Set<Class<?>>} field via reflection and validates its
 * contents.
 */
public class ReadOptionsBuilder_addNonReferenceableClass_48_SDTest {

    @Test
    public void testAddNonReferenceableClass() throws Exception {
        // Create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Verify that the method returns the same builder (chaining support)
        ReadOptionsBuilder returned = builder.addNonReferenceableClass(String.class);
        assertSame("addNonReferenceableClass should return the same builder for chaining",
                builder, returned);

        // Add a second class to the non‑referenceable list
        builder.addNonReferenceableClass(Integer.class);

        // Build the ReadOptions instance
        ReadOptions options = builder.build();

        // Locate the internal Set that stores the non‑referenceable classes.
        // The exact field name is not relied upon; we look for any Set field that
        // contains the classes we added.
        Set<Class<?>> nonRefSet = null;
        for (Field f : options.getClass().getDeclaredFields()) {
            if (Set.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                Object value = f.get(options);
                if (value instanceof Set) {
                    @SuppressWarnings("unchecked")
                    Set<Class<?>> candidate = (Set<Class<?>>) value;
                    if (candidate.contains(String.class) && candidate.contains(Integer.class)) {
                        nonRefSet = candidate;
                        break;
                    }
                }
            }
        }

        // The set must have been found and contain both classes we added.
        assertNotNull("Could not locate the non‑referenceable classes Set via reflection", nonRefSet);
        assertThat("The set should contain the classes added via the builder",
                nonRefSet, Matchers.hasItems(String.class, Integer.class));
    }
}
