package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.util.*;
import java.lang.reflect.*;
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
        Set<Class<?>> notCustomSet = getNotCustomReadClasses(builder);
        assertThat(notCustomSet, containsInAnyOrder(String.class, Integer.class));

        // Replace with a new collection containing a different class
        builder.replaceNotCustomReaderClasses(Collections.singletonList(Double.class));

        // Verify that the previous entries were cleared and only the new class remains
        notCustomSet = getNotCustomReadClasses(builder);
        assertThat(notCustomSet, contains(Double.class));
        assertFalse("Old class should have been removed", notCustomSet.contains(String.class));
        assertFalse("Old class should have been removed", notCustomSet.contains(Integer.class));
    }

    /**
     * Uses reflection to obtain the private {@code notCustomReadClasses} set from the builder's
     * internal {@code options} object.
     */
    @SuppressWarnings("unchecked")
    private static Set<Class<?>> getNotCustomReadClasses(ReadOptionsBuilder builder) throws Exception {
        // Access the private field 'options' inside ReadOptionsBuilder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Access the private field 'notCustomReadClasses' inside the options object
        Field notCustomField = options.getClass().getDeclaredField("notCustomReadClasses");
        notCustomField.setAccessible(true);
        return (Set<Class<?>>) notCustomField.get(options);
    }
}
