package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceNotCustomReaderClasses_15_STest {

    @Test
    public void testReplaceNotCustomReaderClasses() throws Exception {
        // Create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // First collection of classes
        List<Class<?>> first = Arrays.asList(String.class, Integer.class);
        // Call the method and verify it returns the same builder (fluent API)
        ReadOptionsBuilder returned = builder.replaceNotCustomReaderClasses(first);
        assertSame("replaceNotCustomReaderClasses should return the same builder instance", builder, returned);

        // Use reflection to inspect the private field that stores the classes
        Field field = ReadOptionsBuilder.class.getDeclaredField("notCustomReaderClasses");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> internalSet = (Set<Class<?>>) field.get(builder);

        // Verify the internal set now contains exactly the classes from the first collection
        assertEquals("Internal set size should match the first collection size", first.size(), internalSet.size());
        assertTrue("Internal set should contain all classes from the first collection", internalSet.containsAll(first));

        // Second collection – should replace the previous contents
        List<Class<?>> second = Collections.singletonList(Double.class);
        builder.replaceNotCustomReaderClasses(second);
        @SuppressWarnings("unchecked")
        Set<Class<?>> internalSetAfterReplace = (Set<Class<?>>) field.get(builder);

        // Verify the internal set now reflects only the second collection
        assertEquals("Internal set should be replaced with the second collection size", second.size(), internalSetAfterReplace.size());
        assertTrue("Internal set should contain the class from the second collection", internalSetAfterReplace.containsAll(second));
        assertFalse("Internal set should no longer contain classes from the first collection", internalSetAfterReplace.contains(String.class));
        assertFalse("Internal set should no longer contain classes from the first collection", internalSetAfterReplace.contains(Integer.class));
    }
}
