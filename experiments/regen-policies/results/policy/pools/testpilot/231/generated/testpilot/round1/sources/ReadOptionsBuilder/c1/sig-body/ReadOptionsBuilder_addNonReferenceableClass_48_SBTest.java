package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addNonReferenceableClass_48_SBTest {

    @Test
    public void testAddNonReferenceableClass() throws Exception {
        // Arrange: create a builder and a class to register as non‑referenceable
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Class<?> testClass = java.util.Date.class;

        // Act: add the class via the method under test
        builder.addNonReferenceableClass(testClass);

        // Assert: use reflection to reach the internal Set that stores the classes
        // The builder holds an internal "options" object; that object has a "nonRefClasses" field.
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field nonRefField = options.getClass().getDeclaredField("nonRefClasses");
        nonRefField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> nonRefSet = (Set<Class<?>>) nonRefField.get(options);

        assertNotNull("The non‑referenceable class set should not be null", nonRefSet);
        assertTrue("The set should contain the class added via addNonReferenceableClass",
                nonRefSet.contains(testClass));
    }
}
