package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNotCustomWrittenClass_37_SBDTest {

    @Test
    public void testAddNotCustomWrittenClass() throws Exception {
        // Arrange: create a fresh builder and a class to add
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Class<?> toAdd = java.util.Date.class;

        // Act: add the class and capture the returned builder
        WriteOptionsBuilder returned = builder.addNotCustomWrittenClass(toAdd);

        // Assert: the method returns the same builder (fluent API)
        assertSame("addNotCustomWrittenClass should return the same builder instance", builder, returned);

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, retrieve the Set that holds the not‑custom‑written classes
        Field notCustomSetField = options.getClass().getDeclaredField("notCustomWrittenClasses");
        notCustomSetField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomSet = (Set<Class<?>>) notCustomSetField.get(options);

        // Verify that the set now contains the class we added
        assertTrue("The notCustomWrittenClasses set should contain the added class",
                notCustomSet.contains(toAdd));
    }
}
