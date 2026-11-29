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

        // Act – add a concrete class
        builder.addNonReferenceableClass(Integer.class);

        // Assert – the class is stored in the internal non‑referenceable set
        try {
            // Access the private 'options' field inside WriteOptionsBuilder
            Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
            optionsField.setAccessible(true);
            Object options = optionsField.get(builder);

            // Access the private 'nonRefClasses' field inside the options object
            Field nonRefField = options.getClass().getDeclaredField("nonRefClasses");
            nonRefField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Set<Class<?>> nonRefSet = (Set<Class<?>>) nonRefField.get(options);

            assertTrue("nonRefClasses should contain Integer.class", nonRefSet.contains(Integer.class));
            assertEquals("nonRefClasses should contain exactly one entry", 1, nonRefSet.size());
        } catch (Exception e) {
            fail("Reflection failed while inspecting internal state: " + e);
        }

        // Act & Assert – passing null must result in an exception (the builder validates arguments)
        try {
            builder.addNonReferenceableClass(null);
            fail("Expected an exception when adding a null class");
        } catch (Exception e) {
            // The exact exception type depends on the library's Convention class;
            // it is expected to be IllegalArgumentException or NullPointerException.
            assertTrue("Exception should be IllegalArgumentException or NullPointerException",
                    e instanceof IllegalArgumentException || e instanceof NullPointerException);
        }
    }
}
