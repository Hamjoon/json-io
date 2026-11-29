package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_setNotCustomWrittenClasses_38_SBDTest {

    @Test
    public void testSetNotCustomWrittenClasses() throws Exception {
        // Create a builder and set an initial collection of classes
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.setNotCustomWrittenClasses(Arrays.asList(String.class, Integer.class));

        // Use reflection to obtain the internal WriteOptions instance
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object writeOptions = optionsField.get(builder);

        // Obtain the Set that holds the not‑custom‑written classes
        Field notCustomField = writeOptions.getClass().getDeclaredField("notCustomWrittenClasses");
        notCustomField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomSet = (Set<Class<?>>) notCustomField.get(writeOptions);

        // Verify that the set contains exactly the classes we added
        Set<Class<?>> expectedFirst = new HashSet<>(Arrays.asList(String.class, Integer.class));
        assertEquals("Initial notCustomWrittenClasses should match the supplied collection",
                expectedFirst, notCustomSet);

        // Call the method again with a different collection – it should clear the old entries
        builder.setNotCustomWrittenClasses(Collections.singletonList(Double.class));

        // Re‑read the internal set (the same reference is kept)
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomSetAfter = (Set<Class<?>>) notCustomField.get(writeOptions);
        Set<Class<?>> expectedSecond = Collections.singleton(Double.class);
        assertEquals("After second call the set should contain only the new class",
                expectedSecond, notCustomSetAfter);
    }
}
