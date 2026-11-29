package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.util.*;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_setNotCustomWrittenClasses_38_SBTest {

    @Test
    public void testSetNotCustomWrittenClasses() throws Exception {
        // Arrange: create a builder and two different class collections
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        Collection<Class<?>> first = Arrays.asList(String.class, Integer.class);
        Collection<Class<?>> second = Collections.singletonList(Double.class);

        // Act: set the first collection
        builder.setNotCustomWrittenClasses(first);

        // Use reflection to obtain the internal 'options.notCustomWrittenClasses' set
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field notCustomField = options.getClass().getDeclaredField("notCustomWrittenClasses");
        notCustomField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomSet = (Set<Class<?>>) notCustomField.get(options);

        // Assert: the internal set contains exactly the classes from the first collection
        assertEquals("Unexpected size after first set", 2, notCustomSet.size());
        assertTrue("String.class should be present", notCustomSet.contains(String.class));
        assertTrue("Integer.class should be present", notCustomSet.contains(Integer.class));

        // Act: set a different collection, which should replace the previous contents
        builder.setNotCustomWrittenClasses(second);
        // Refresh the internal set reference (the same Set instance is reused, but its contents change)
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomSetAfterSecond = (Set<Class<?>>) notCustomField.get(options);

        // Assert: the set now contains only Double.class
        assertEquals("Unexpected size after second set", 1, notCustomSetAfterSecond.size());
        assertTrue("Double.class should be present", notCustomSetAfterSecond.contains(Double.class));
        assertFalse("String.class should no longer be present", notCustomSetAfterSecond.contains(String.class));
    }
}
