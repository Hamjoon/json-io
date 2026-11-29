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

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The 'options' object should have a Set<Class<?>> field named 'notCustomReadClasses'
        Field notCustomSetField = options.getClass().getDeclaredField("notCustomReadClasses");
        notCustomSetField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomSet = (Set<Class<?>>) notCustomSetField.get(options);

        // Record the initial size of the set (the builder may pre‑populate it with defaults)
        int initialSize = notCustomSet != null ? notCustomSet.size() : 0;

        // Act – add the dummy class and capture the returned builder for chaining verification
        ReadOptionsBuilder returnedBuilder = builder.addNotCustomReaderClass(dummyClass);

        // Assert – the returned builder must be the same instance (fluent API)
        assertSame("addNotCustomReaderClass should return the same builder instance", builder, returnedBuilder);

        // Verify that the set has been initialised (it may have been null before the first add)
        assertNotNull("The notCustomReadClasses set should have been initialised", notCustomSet);

        // Verify that the set now contains the dummy class
        assertTrue("The set should contain the class added via addNotCustomReaderClass", notCustomSet.contains(dummyClass));

        // Verify that exactly one new entry has been added
        assertEquals("The set should contain exactly one additional entry", initialSize + 1, notCustomSet.size());
    }

    // A simple placeholder class used only for testing purposes.
    private static class Dummy {
    }
}
