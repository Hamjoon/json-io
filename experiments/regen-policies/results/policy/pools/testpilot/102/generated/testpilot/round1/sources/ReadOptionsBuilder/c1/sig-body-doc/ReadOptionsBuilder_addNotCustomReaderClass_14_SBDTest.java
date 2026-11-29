package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addNotCustomReaderClass_14_SBDTest {

    /**
     * Verifies that {@code ReadOptionsBuilder#addNotCustomReaderClass(Class)} correctly registers the supplied
     * class in the internal {@code notCustomReadClasses} collection and that the method returns the same builder
     * instance to allow fluent chaining.
     */
    @Test
    public void testAddNotCustomReaderClass() throws Exception {
        // Arrange – create a fresh builder and a dummy class to register
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Class<?> dummyClass = Dummy.class;

        // Act – add the dummy class and capture the returned builder for chaining verification
        ReadOptionsBuilder returnedBuilder = builder.addNotCustomReaderClass(dummyClass);

        // Assert – the returned builder must be the same instance (fluent API)
        assertSame("addNotCustomReaderClass should return the same builder instance", builder, returnedBuilder);

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The 'options' object should have a Set<Class<?>> field named 'notCustomReadClasses'
        Field notCustomSetField = options.getClass().getDeclaredField("notCustomReadClasses");
        notCustomSetField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomSet = (Set<Class<?>>) notCustomSetField.get(options);

        // Verify that the set now contains the dummy class and only that class
        assertNotNull("The notCustomReadClasses set should have been initialised", notCustomSet);
        assertTrue("The set should contain the class added via addNotCustomReaderClass", notCustomSet.contains(dummyClass));
        assertEquals("The set should contain exactly one entry", 1, notCustomSet.size());
    }

    // A simple placeholder class used only for testing purposes.
    private static class Dummy {
    }
}
