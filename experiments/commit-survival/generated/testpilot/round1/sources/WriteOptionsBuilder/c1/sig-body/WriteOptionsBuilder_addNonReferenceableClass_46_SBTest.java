package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.Set;

public class WriteOptionsBuilder_addNonReferenceableClass_46_SBTest {

    @Test
    public void testAddNonReferenceableClass() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Verify that a null argument results in an IllegalArgumentException with the expected message
        try {
            builder.addNonReferenceableClass(null);
            fail("Expected IllegalArgumentException when clazz is null");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("clazz cannot be null"));
        }

        // Add a concrete class and verify it is stored in the internal non‑referenceable set
        builder.addNonReferenceableClass(String.class);

        // Use reflection to reach the private 'options' field inside WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, retrieve the private 'nonRefClasses' Set
        Field nonRefClassesField = options.getClass().getDeclaredField("nonRefClasses");
        nonRefClassesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> nonRefClasses = (Set<Class<?>>) nonRefClassesField.get(options);

        // Assert that the set now contains the class we added
        assertTrue("nonRefClasses should contain String.class", nonRefClasses.contains(String.class));
    }
}
