package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceNotCustomReaderClasses_14_SBDTest {

    @Test
    public void testReplaceNotCustomReaderClasses() throws Exception {
        // Arrange – create a builder and two different class collections
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        Set<Class<?>> firstSet = new HashSet<>(Arrays.asList(String.class, Integer.class));
        Set<Class<?>> secondSet = new HashSet<>(Collections.singletonList(Double.class));

        // Act – first replacement
        builder.replaceNotCustomReaderClasses(firstSet);

        // Use reflection to obtain the internal notCustomReadClasses set
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field notCustomField = options.getClass().getDeclaredField("notCustomReadClasses");
        notCustomField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> internalSet = (Set<Class<?>>) notCustomField.get(options);

        // Assert – after first call the internal set matches firstSet
        assertEquals("The internal notCustomReadClasses should contain exactly the first collection",
                firstSet, internalSet);

        // Act – second replacement (should clear previous entries)
        builder.replaceNotCustomReaderClasses(secondSet);

        // Re‑fetch the internal set (the same object is reused)
        @SuppressWarnings("unchecked")
        Set<Class<?>> internalSetAfterSecond = (Set<Class<?>>) notCustomField.get(options);

        // Assert – after second call only the second collection remains
        assertEquals("The internal notCustomReadClasses should be replaced by the second collection",
                secondSet, internalSetAfterSecond);
        assertFalse("Previous classes must have been cleared",
                internalSetAfterSecond.contains(String.class) || internalSetAfterSecond.contains(Integer.class));
    }
}
