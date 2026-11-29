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
public class WriteOptionsBuilder_addNonReferenceableClass_48_SBDTest {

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
        } catch (Exception e) {
            fail("Reflection failed while verifying internal state: " + e);
        }

        // Act & Assert – passing null must throw an IllegalArgumentException (as enforced by Convention.throwIfNull)
        try {
            builder.addNonReferenceableClass(null);
            fail("Expected IllegalArgumentException when adding a null class");
        } catch (Exception e) {
            assertThat(e, Matchers.instanceOf(IllegalArgumentException.class));
        }
    }
}
