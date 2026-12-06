package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addNonReferenceableClass_48_SBTest {

    @Test
    public void testAddNonReferenceableClass() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act
        ReadOptionsBuilder returned = builder.addNonReferenceableClass(String.class);

        // Verify that the fluent API returns the same builder instance
        assertSame("addNonReferenceableClass should return the same builder instance", builder, returned);

        // Use reflection to inspect the internal state of the builder
        // 1. Get the private 'options' field from the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        assertNotNull("The internal options object should not be null", options);

        // 2. Get the private 'nonRefClasses' field from the options object
        Field nonRefField = options.getClass().getDeclaredField("nonRefClasses");
        nonRefField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> nonRefClasses = (Set<Class<?>>) nonRefField.get(options);
        assertNotNull("The nonRefClasses set should not be null", nonRefClasses);

        // 3. Verify that the class we added is present in the set
        assertTrue("nonRefClasses should contain String.class after addNonReferenceableClass",
                nonRefClasses.contains(String.class));
    }
}
