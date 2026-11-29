package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.Set;

/**
 * Tests for {@link WriteOptionsBuilder#addNonReferenceableClass(Class)}.
 */
public class WriteOptionsBuilder_addNonReferenceableClass_46_SBDTest {

    @Test
    public void testAddNonReferenceableClass() {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // -----------------------------------------------------------------
        // Obtain the internal set that holds the non‑referenceable classes
        // before we add anything, so we can compare sizes later.
        // -----------------------------------------------------------------
        Set<Class<?>> nonRefSetBefore;
        try {
            Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
            optionsField.setAccessible(true);
            Object options = optionsField.get(builder);

            Field nonRefField = options.getClass().getDeclaredField("nonRefClasses");
            nonRefField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Set<Class<?>> tmp = (Set<Class<?>>) nonRefField.get(options);
            nonRefSetBefore = tmp;
        } catch (Exception e) {
            fail("Reflection failed while obtaining initial internal state: " + e);
            return; // never reached
        }

        int sizeBefore = nonRefSetBefore.size();

        // Act – add a concrete class
        builder.addNonReferenceableClass(Integer.class);

        // -----------------------------------------------------------------
        // Re‑inspect the internal set after the addition.
        // -----------------------------------------------------------------
        try {
            Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
            optionsField.setAccessible(true);
            Object options = optionsField.get(builder);

            Field nonRefField = options.getClass().getDeclaredField("nonRefClasses");
            nonRefField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Set<Class<?>> nonRefSetAfter = (Set<Class<?>>) nonRefField.get(options);

            // The set must now contain the class we added.
            assertTrue("nonRefClasses should contain Integer.class", nonRefSetAfter.contains(Integer.class));

            // The size should have increased by exactly one (unless the class was already present).
            assertTrue("nonRefClasses size should be greater than before adding",
                    nonRefSetAfter.size() > sizeBefore);
        } catch (Exception e) {
            fail("Reflection failed while inspecting internal state after addition: " + e);
        }

        // Act & Assert – passing null must result in an exception (the builder validates arguments)
        try {
            builder.addNonReferenceableClass(null);
            fail("Expected an exception when adding a null class");
        } catch (Exception e) {
            // The exact exception type depends on the library's validation;
            // it is expected to be IllegalArgumentException or NullPointerException.
            assertTrue("Exception should be IllegalArgumentException or NullPointerException",
                    e instanceof IllegalArgumentException || e instanceof NullPointerException);
        }
    }
}
