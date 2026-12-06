package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Set;

public class ReadOptionsBuilder_addNonReferenceableClass_48_SBDTest {

    @Test
    public void testAddNonReferenceableClass() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: add a class and verify the builder is returned for chaining
        ReadOptionsBuilder returned = builder.addNonReferenceableClass(String.class);
        assertSame("addNonReferenceableClass should return the same builder instance for chaining",
                builder, returned);

        // Add a second class to ensure the internal collection can hold multiple entries
        builder.addNonReferenceableClass(Integer.class);

        // Use reflection to inspect the private 'options' field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The 'options' object should have a private Set<Class<?>> called 'nonRefClasses'
        Field nonRefField = options.getClass().getDeclaredField("nonRefClasses");
        nonRefField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> nonRefClasses = (Set<Class<?>>) nonRefField.get(options);

        // Assert that both classes were added to the non‑referenceable set
        assertTrue("String.class should be present in nonRefClasses", nonRefClasses.contains(String.class));
        assertTrue("Integer.class should be present in nonRefClasses", nonRefClasses.contains(Integer.class));
        // Also verify that the set is not empty
        assertFalse("nonRefClasses should not be empty after additions", nonRefClasses.isEmpty());
    }
}
