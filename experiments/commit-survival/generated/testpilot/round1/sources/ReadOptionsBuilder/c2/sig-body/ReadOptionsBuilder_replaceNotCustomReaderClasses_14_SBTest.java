package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceNotCustomReaderClasses_14_SBTest {

    @Test
    public void testReplaceNotCustomReaderClasses() throws Exception {
        // Arrange – create a builder and set an initial collection
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.replaceNotCustomReaderClasses(Arrays.asList(String.class, Integer.class));

        // Act – replace with a new collection containing a single different class
        builder.replaceNotCustomReaderClasses(Collections.singletonList(Double.class));

        // Use reflection to obtain the internal Set<Class<?>> notCustomReadClasses
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field notCustomField = options.getClass().getDeclaredField("notCustomReadClasses");
        notCustomField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomSet = (Set<Class<?>>) notCustomField.get(options);

        // Assert – the set should contain only Double.class and no longer contain the previous entries
        Set<Class<?>> expected = new HashSet<>(Collections.singletonList(Double.class));
        assertEquals("The notCustomReadClasses set should be replaced with the new collection",
                expected, notCustomSet);

        // Additional check – replacing with an empty collection clears the set
        builder.replaceNotCustomReaderClasses(Collections.emptyList());
        @SuppressWarnings("unchecked")
        Set<Class<?>> clearedSet = (Set<Class<?>>) notCustomField.get(options);
        assertTrue("The notCustomReadClasses set should be empty after replacing with an empty collection",
                clearedSet.isEmpty());
    }
}
