package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Set;

/**
 * Tests for {@link WriteOptionsBuilder#addNotCustomWrittenClass(Class)}.
 */
public class WriteOptionsBuilder_addNotCustomWrittenClass_35_SBDTest {

    /** Simple dummy class used for testing. */
    private static class Dummy {}

    @Test
    public void testAddNotCustomWrittenClass() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act
        WriteOptionsBuilder returned = builder.addNotCustomWrittenClass(Dummy.class);

        // Assert that the builder is returned for fluent chaining
        assertSame("Method should return the same builder instance for chaining", builder, returned);

        // Use reflection to obtain the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        assertNotNull("The internal options object should not be null", options);

        // Inside the options object, obtain the 'notCustomWrittenClasses' Set
        Field notCustomSetField = options.getClass().getDeclaredField("notCustomWrittenClasses");
        notCustomSetField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomSet = (Set<Class<?>>) notCustomSetField.get(options);
        assertNotNull("The notCustomWrittenClasses set should not be null", notCustomSet);

        // Verify that the Dummy class was added to the set
        assertTrue("The Dummy class should be present in the notCustomWrittenClasses set",
                notCustomSet.contains(Dummy.class));
    }
}
