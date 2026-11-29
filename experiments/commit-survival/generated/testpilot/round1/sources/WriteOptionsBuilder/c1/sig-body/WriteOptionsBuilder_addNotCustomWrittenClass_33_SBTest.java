package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNotCustomWrittenClass_33_SBTest {

    @Test
    public void testAddNotCustomWrittenClass() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Class<?> testClass = String.class; // any class will do

        // Act
        WriteOptionsBuilder returned = builder.addNotCustomWrittenClass(testClass);

        // Assert that the fluent API returns the same builder instance
        assertSame("addNotCustomWrittenClass should return the same builder instance", builder, returned);

        // Use reflection to reach the internal options object
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Use reflection to reach the notCustomWrittenClasses set inside the options object
        Field notCustomSetField = options.getClass().getDeclaredField("notCustomWrittenClasses");
        notCustomSetField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomSet = (Set<Class<?>>) notCustomSetField.get(options);

        // Verify that the class was added to the set
        assertTrue("The class should be present in notCustomWrittenClasses after adding",
                notCustomSet.contains(testClass));
    }
}
