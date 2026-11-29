package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Set;

public class ReadOptionsBuilder_addNotCustomReaderClass_14_SBTest {

    @Test
    public void testAddNotCustomReaderClass() {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act
        ReadOptionsBuilder returned = builder.addNotCustomReaderClass(String.class);

        // Assert that the builder is returned for fluent usage
        assertSame("Method should return the same builder instance", builder, returned);

        // Use reflection to inspect the internal state
        try {
            // Access the private 'options' field inside ReadOptionsBuilder
            Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
            optionsField.setAccessible(true);
            Object options = optionsField.get(builder);

            // Access the private 'notCustomReadClasses' Set inside the options object
            Field setField = options.getClass().getDeclaredField("notCustomReadClasses");
            setField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Set<Class<?>> notCustomSet = (Set<Class<?>>) setField.get(options);

            // Verify that the class was added
            assertTrue("The notCustomReadClasses set should contain String.class",
                       notCustomSet.contains(String.class));

            // The set may already contain default entries; ensure it has at least one element
            assertTrue("The notCustomReadClasses set should contain at least one entry",
                       notCustomSet.size() >= 1);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed while verifying internal state: " + e);
        }
    }
}
