package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addNotCustomReaderClass_13_SDTest {

    @Test
    public void testAddNotCustomReaderClass() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Define a sample class to add
        class SampleClass {}

        // Act: add two classes (testing chaining as well)
        builder.addNotCustomReaderClass(SampleClass.class)
               .addNotCustomReaderClass(Integer.class);

        // Use reflection to obtain the private Set that stores the classes
        Field field = ReadOptionsBuilder.class.getDeclaredField("notCustomReaderClasses");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomSet = (Set<Class<?>>) field.get(builder);

        // Assert: the internal set contains exactly the classes we added
        assertNotNull("The notCustomReaderClasses set should not be null", notCustomSet);
        assertEquals("The set should contain exactly 2 entries", 2, notCustomSet.size());
        assertTrue("Set should contain SampleClass", notCustomSet.contains(SampleClass.class));
        assertTrue("Set should contain Integer.class", notCustomSet.contains(Integer.class));
    }
}
