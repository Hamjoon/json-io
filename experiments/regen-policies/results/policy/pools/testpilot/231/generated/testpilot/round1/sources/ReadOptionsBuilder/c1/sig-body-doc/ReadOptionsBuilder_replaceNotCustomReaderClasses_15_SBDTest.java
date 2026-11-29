package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.util.*;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceNotCustomReaderClasses_15_SBDTest {

    // Dummy classes used for testing
    private static class DummyA {}
    private static class DummyB {}

    @Test
    public void testReplaceNotCustomReaderClasses() throws Exception {
        // Create a builder and set an initial list of classes
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Collection<Class<?>> initial = Arrays.asList(DummyA.class, DummyB.class);
        builder.replaceNotCustomReaderClasses(initial);

        // Use reflection to obtain the internal ReadOptions instance
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object readOptions = optionsField.get(builder);

        // Obtain the internal Set<Class<?>> notCustomReadClasses field
        Field notCustomField = readOptions.getClass().getDeclaredField("notCustomReadClasses");
        notCustomField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomSet = (Set<Class<?>>) notCustomField.get(readOptions);

        // Verify that the set contains exactly the initial classes
        assertEquals("Initial not‑custom set size", 2, notCustomSet.size());
        assertTrue(notCustomSet.contains(DummyA.class));
        assertTrue(notCustomSet.contains(DummyB.class));

        // Replace with a new collection containing only DummyB
        Collection<Class<?>> replacement = Collections.singleton(DummyB.class);
        builder.replaceNotCustomReaderClasses(replacement);

        // The internal set should now contain only DummyB
        assertEquals("After replacement set size", 1, notCustomSet.size());
        assertTrue("DummyB should be present after replacement", notCustomSet.contains(DummyB.class));
        assertFalse("DummyA should have been removed after replacement", notCustomSet.contains(DummyA.class));
    }
}
