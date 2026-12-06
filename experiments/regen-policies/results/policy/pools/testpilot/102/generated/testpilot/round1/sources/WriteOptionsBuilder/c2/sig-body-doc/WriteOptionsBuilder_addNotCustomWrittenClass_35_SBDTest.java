package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collection;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNotCustomWrittenClass_35_SBDTest {

    @Test
    public void testAddNotCustomWrittenClass() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: add a class to the not‑custom‑written list and capture the returned builder
        WriteOptionsBuilder returned = builder.addNotCustomWrittenClass(String.class);

        // Assert 1: the method returns the same builder instance (fluent API)
        assertSame("addNotCustomWrittenClass should return the same builder for chaining", builder, returned);

        // Assert 2: the internal collection now contains the added class.
        // The builder holds a private field named "options" which in turn holds a collection
        // called "notCustomWrittenClasses".  Use reflection to reach it.
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The type of the collection is not part of the public API, so we treat it as a generic Collection.
        Field notCustomField = options.getClass().getDeclaredField("notCustomWrittenClasses");
        notCustomField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Collection<Class<?>> notCustomClasses = (Collection<Class<?>>) notCustomField.get(options);

        assertNotNull("The notCustomWrittenClasses collection should exist", notCustomClasses);
        assertTrue("The collection should contain the class that was added",
                notCustomClasses.contains(String.class));
    }
}
