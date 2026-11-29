package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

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
        Class<?> clazz = String.class;

        // Act – add a non‑referenceable class
        builder.addNonReferenceableClass(clazz);

        // Assert – the class is stored inside the builder's internal options
        try {
            // Access the private 'options' field of WriteOptionsBuilder
            Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
            optionsField.setAccessible(true);
            Object options = optionsField.get(builder);

            // Access the private 'nonRefClasses' field of the options object
            Field nonRefField = options.getClass().getDeclaredField("nonRefClasses");
            nonRefField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Set<Class<?>> nonRefSet = (Set<Class<?>>) nonRefField.get(options);

            assertNotNull("nonRefClasses set should not be null", nonRefSet);
            assertTrue("nonRefClasses should contain the added class", nonRefSet.contains(clazz));
        } catch (Exception e) {
            fail("Reflection failed while inspecting internal state: " + e);
        }

        // Act & Assert – passing null must result in an IllegalArgumentException
        try {
            builder.addNonReferenceableClass(null);
            fail("Expected IllegalArgumentException when adding a null class");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("clazz cannot be null"));
        }
    }
}
