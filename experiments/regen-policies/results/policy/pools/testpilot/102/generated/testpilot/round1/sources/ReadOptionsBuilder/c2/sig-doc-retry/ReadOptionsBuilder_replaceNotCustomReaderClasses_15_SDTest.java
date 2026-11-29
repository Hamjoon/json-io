package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceNotCustomReaderClasses_15_SDTest {

    @Test
    public void testReplaceNotCustomReaderClasses() {
        // First, set an initial collection of classes
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .replaceNotCustomReaderClasses(Arrays.asList(String.class, Integer.class));

        ReadOptions options = builder.build();
        Set<Class<?>> initialSet = options.getNotCustomReaderClassSet();   // <-- corrected method name
        assertEquals("Initial set should contain exactly two classes", 2, initialSet.size());
        assertTrue(initialSet.contains(String.class));
        assertTrue(initialSet.contains(Integer.class));

        // Now replace the collection with a different one
        builder.replaceNotCustomReaderClasses(Collections.singletonList(Double.class));
        ReadOptions replacedOptions = builder.build();
        Set<Class<?>> replacedSet = replacedOptions.getNotCustomReaderClassSet(); // <-- corrected method name

        // The previous classes must be gone and only the new one must remain
        assertEquals("Replaced set should contain exactly one class", 1, replacedSet.size());
        assertTrue("Replaced set should contain Double.class", replacedSet.contains(Double.class));
        assertFalse("Replaced set should no longer contain String.class", replacedSet.contains(String.class));
        assertFalse("Replaced set should no longer contain Integer.class", replacedSet.contains(Integer.class));
    }
}
