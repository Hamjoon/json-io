package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.util.*;
import java.lang.reflect.Field;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ReadOptionsBuilder_replaceNotCustomReaderClasses_15_SBDTest {

    @Test
    public void testReplaceNotCustomReaderClasses() throws Exception {
        // Create a builder and set an initial collection of classes
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.replaceNotCustomReaderClasses(Arrays.asList(String.class, Integer.class));

        // Verify that the internal notCustomReadClasses contains exactly the two classes
        Set<Class<?>> firstSet = getNotCustomReadClasses(builder);
        assertThat(firstSet, containsInAnyOrder(String.class, Integer.class));
        assertEquals(2, firstSet.size());

        // Replace with a new collection containing a single different class
        builder.replaceNotCustomReaderClasses(Collections.singletonList(Double.class));

        // Verify that the previous classes have been cleared and only the new class remains
        Set<Class<?>> secondSet = getNotCustomReadClasses(builder);
        assertThat(secondSet, contains(Double.class));
        assertEquals(1, secondSet.size());
        assertFalse(secondSet.contains(String.class));
        assertFalse(secondSet.contains(Integer.class));
    }

    /**
     * Uses reflection to obtain the private {@code notCustomReadClasses} set from the builder's
     * internal {@code options} object.
     */
    @SuppressWarnings("unchecked")
    private Set<Class<?>> getNotCustomReadClasses(ReadOptionsBuilder builder) throws Exception {
        // The builder holds a private field named "options"
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The options object holds a private field named "notCustomReadClasses"
        Field notCustomField = options.getClass().getDeclaredField("notCustomReadClasses");
        notCustomField.setAccessible(true);
        return (Set<Class<?>>) notCustomField.get(options);
    }
}
