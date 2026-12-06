package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_setNotCustomWrittenClasses_34_SBDTest {

    @Test
    public void testSetNotCustomWrittenClasses() throws Exception {
        // Create a builder and set an initial collection of classes
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.setNotCustomWrittenClasses(Arrays.asList(String.class, Integer.class));

        // Verify that the internal collection now contains the two initial classes
        Set<Class<?>> initialSet = getNotCustomWrittenClassesFromBuilder(builder);
        assertEquals(new HashSet<>(Arrays.asList(String.class, Integer.class)), initialSet);

        // Replace the collection with a new one containing a single different class
        builder.setNotCustomWrittenClasses(Collections.singletonList(Double.class));

        // Verify that the previous classes were cleared and only Double.class remains
        Set<Class<?>> replacedSet = getNotCustomWrittenClassesFromBuilder(builder);
        assertEquals(Collections.singleton(Double.class), replacedSet);

        // Finally, pass an empty collection and ensure the internal set becomes empty
        builder.setNotCustomWrittenClasses(Collections.emptyList());
        Set<Class<?>> emptiedSet = getNotCustomWrittenClassesFromBuilder(builder);
        assertTrue(emptiedSet.isEmpty());
    }

    /**
     * Uses reflection to extract the {@code notCustomWrittenClasses} Set from the
     * {@code WriteOptionsBuilder}'s internal {@code options} object.
     */
    @SuppressWarnings("unchecked")
    private Set<Class<?>> getNotCustomWrittenClassesFromBuilder(WriteOptionsBuilder builder) throws Exception {
        // Access the private 'options' field inside WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Access the private 'notCustomWrittenClasses' field inside the options object
        Field notCustomField = options.getClass().getDeclaredField("notCustomWrittenClasses");
        notCustomField.setAccessible(true);
        Object setObj = notCustomField.get(options);

        // The field is expected to be a Set<Class<?>>; cast safely
        return (Set<Class<?>>) setObj;
    }
}
