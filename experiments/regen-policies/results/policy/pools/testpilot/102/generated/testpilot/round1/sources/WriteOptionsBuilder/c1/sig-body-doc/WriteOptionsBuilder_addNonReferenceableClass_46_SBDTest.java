package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Set;

/**
 * Tests for {@link WriteOptionsBuilder#addNonReferenceableClass(Class)}.
 */
public class WriteOptionsBuilder_addNonReferenceableClass_46_SBDTest {

    @Test
    public void testAddNonReferenceableClass() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // 1. Verify that a null argument is rejected.
        try {
            builder.addNonReferenceableClass(null);
            fail("Expected IllegalArgumentException when clazz is null");
        } catch (IllegalArgumentException ignored) {
            // expected – the method should guard against null arguments.
        }

        // 2. Verify that a valid class is stored in the internal non‑referenceable set.
        class Dummy { }

        builder.addNonReferenceableClass(Dummy.class);

        try {
            // Access the private 'options' field inside WriteOptionsBuilder.
            java.lang.reflect.Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
            optionsField.setAccessible(true);
            Object options = optionsField.get(builder);

            // Access the private 'nonRefClasses' Set inside the options object.
            java.lang.reflect.Field nonRefField = options.getClass().getDeclaredField("nonRefClasses");
            nonRefField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Set<Class<?>> nonRefSet = (Set<Class<?>>) nonRefField.get(options);

            assertTrue("The non‑referenceable set should contain Dummy.class",
                    nonRefSet.contains(Dummy.class));
        } catch (Exception e) {
            fail("Reflection failed while inspecting internal state: " + e);
        }
    }
}
