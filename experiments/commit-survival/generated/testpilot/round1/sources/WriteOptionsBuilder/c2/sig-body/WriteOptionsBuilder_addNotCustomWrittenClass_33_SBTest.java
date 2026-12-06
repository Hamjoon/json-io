package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNotCustomWrittenClass_33_SBTest {

    @Test
    public void testAddNotCustomWrittenClass() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: add a class that should be recorded as "not custom written"
        builder.addNotCustomWrittenClass(String.class);
        builder.addNotCustomWrittenClass(Integer.class);

        // Build the options object that holds the internal state
        WriteOptions options = builder.build();

        // Use reflection to access the private Set<Class<?>> notCustomWrittenClasses field
        Field field = WriteOptions.class.getDeclaredField("notCustomWrittenClasses");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomSet = (Set<Class<?>>) field.get(options);

        // Assert: the set contains the classes we added and nothing else
        assertNotNull("The notCustomWrittenClasses set should not be null", notCustomSet);
        assertEquals("The set should contain exactly two entries", 2, notCustomSet.size());
        assertTrue("The set should contain String.class", notCustomSet.contains(String.class));
        assertTrue("The set should contain Integer.class", notCustomSet.contains(Integer.class));
    }
}
