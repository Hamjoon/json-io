package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.util.*;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceNotCustomReaderClasses_15_SBTest {

    @Test
    public void testReplaceNotCustomReaderClasses() throws Exception {
        // Create a new builder instance
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // First replacement list
        List<Class<?>> firstList = Arrays.asList(String.class, Integer.class);
        builder.replaceNotCustomReaderClasses(firstList);

        // Access the private 'options' field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Access the private 'notCustomReadClasses' field inside the options object
        Field notCustomField = options.getClass().getDeclaredField("notCustomReadClasses");
        notCustomField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomSet = (Set<Class<?>>) notCustomField.get(options);

        // Verify that the set contains exactly the classes from the first list
        assertEquals("The notCustomReadClasses set should contain exactly 2 elements after first call",
                2, notCustomSet.size());
        assertTrue("Set should contain String.class", notCustomSet.contains(String.class));
        assertTrue("Set should contain Integer.class", notCustomSet.contains(Integer.class));

        // Second replacement list (should replace the previous contents)
        List<Class<?>> secondList = Collections.singletonList(Double.class);
        builder.replaceNotCustomReaderClasses(secondList);

        // The same Set instance should now reflect the new contents
        assertEquals("The notCustomReadClasses set should contain exactly 1 element after second call",
                1, notCustomSet.size());
        assertTrue("Set should contain Double.class", notCustomSet.contains(Double.class));
        assertFalse("Set should no longer contain String.class", notCustomSet.contains(String.class));
        assertFalse("Set should no longer contain Integer.class", notCustomSet.contains(Integer.class));
    }
}
