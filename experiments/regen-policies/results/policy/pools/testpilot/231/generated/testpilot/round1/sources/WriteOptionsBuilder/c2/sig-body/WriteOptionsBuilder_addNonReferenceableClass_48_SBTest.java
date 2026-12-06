package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNonReferenceableClass_48_SBTest {

    @Test
    public void testAddNonReferenceableClass() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Class<?> testClass = String.class;

        // Act – add a valid class
        builder.addNonReferenceableClass(testClass);

        // Use reflection to reach the private 'options' field and its 'nonRefClasses' set
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field nonRefField = options.getClass().getDeclaredField("nonRefClasses");
        nonRefField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> nonRefSet = (Set<Class<?>>) nonRefField.get(options);

        // Assert – the set contains the class we added
        assertTrue("nonRefClasses should contain the added class", nonRefSet.contains(testClass));

        // Act & Assert – adding a null class should throw an IllegalArgumentException
        try {
            builder.addNonReferenceableClass(null);
            fail("Expected IllegalArgumentException when adding null class");
        } catch (IllegalArgumentException e) {
            // Expected exception – verify the message contains the expected text
            assertTrue(e.getMessage().contains("clazz cannot be null"));
        }
    }
}
