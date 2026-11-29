package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceNotCustomReaderClasses_15_SBTest {

    @Test
    public void testReplaceNotCustomReaderClasses() throws Exception {
        // Arrange – create a builder and set an initial collection
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.replaceNotCustomReaderClasses(Collections.singletonList(Double.class));

        // Act – replace with a new collection
        builder.replaceNotCustomReaderClasses(Arrays.asList(String.class, Integer.class));

        // Use reflection to obtain the internal Set<Class<?>> notCustomReadClasses
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field notCustomSetField = options.getClass().getDeclaredField("notCustomReadClasses");
        notCustomSetField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomSet = (Set<Class<?>>) notCustomSetField.get(options);

        // Assert – the set should contain exactly the new classes and nothing else
        assertEquals("The notCustomReadClasses set should contain exactly 2 elements", 2, notCustomSet.size());
        assertTrue("Set should contain String.class", notCustomSet.contains(String.class));
        assertTrue("Set should contain Integer.class", notCustomSet.contains(Integer.class));
        assertFalse("Set should not contain Double.class after replacement", notCustomSet.contains(Double.class));
    }
}
