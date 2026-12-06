package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_setNotCustomWrittenClasses_34_SBTest {

    @Test
    public void testSetNotCustomWrittenClasses() throws Exception {
        // Create a builder and set an initial collection of classes
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.setNotCustomWrittenClasses(Arrays.asList(String.class, Integer.class));

        // Build the options and inspect the internal set via reflection
        Object options = builder.build(); // returns WriteOptions
        Field field = options.getClass().getDeclaredField("notCustomWrittenClasses");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomSet = (Set<Class<?>>) field.get(options);

        // Verify that the set contains exactly the classes we supplied
        Set<Class<?>> expectedFirst = new HashSet<>(Arrays.asList(String.class, Integer.class));
        assertEquals("Initial notCustomWrittenClasses should match supplied collection", expectedFirst, notCustomSet);

        // Now replace the collection with a different one and verify the previous values are cleared
        builder.setNotCustomWrittenClasses(Collections.singletonList(Double.class));
        Object options2 = builder.build();
        Field field2 = options2.getClass().getDeclaredField("notCustomWrittenClasses");
        field2.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomSet2 = (Set<Class<?>>) field2.get(options2);

        Set<Class<?>> expectedSecond = Collections.singleton(Double.class);
        assertEquals("After second call, notCustomWrittenClasses should be replaced", expectedSecond, notCustomSet2);
    }
}
