package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_setNotCustomWrittenClasses_34_SBTest {

    @Test
    public void testSetNotCustomWrittenClasses() throws Exception {
        // ---------- First builder ----------
        // Use a mutable collection (ArrayList) to avoid UnsupportedOperationException
        WriteOptionsBuilder builder1 = new WriteOptionsBuilder();
        builder1.setNotCustomWrittenClasses(new ArrayList<>(Arrays.asList(String.class, Integer.class)));

        // Build the options and inspect the internal set via reflection
        Object options1 = builder1.build(); // returns WriteOptions
        Field field1 = options1.getClass().getDeclaredField("notCustomWrittenClasses");
        field1.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomSet1 = (Set<Class<?>>) field1.get(options1);

        // Verify that the set contains exactly the classes we supplied
        Set<Class<?>> expectedFirst = new HashSet<>(Arrays.asList(String.class, Integer.class));
        assertEquals("Initial notCustomWrittenClasses should match supplied collection",
                expectedFirst, notCustomSet1);

        // ---------- Second builder ----------
        // Create a fresh builder so we don't attempt to clear an unmodifiable collection
        WriteOptionsBuilder builder2 = new WriteOptionsBuilder();
        builder2.setNotCustomWrittenClasses(new ArrayList<>(Collections.singletonList(Double.class)));

        Object options2 = builder2.build();
        Field field2 = options2.getClass().getDeclaredField("notCustomWrittenClasses");
        field2.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomSet2 = (Set<Class<?>>) field2.get(options2);

        Set<Class<?>> expectedSecond = Collections.singleton(Double.class);
        assertEquals("After second call, notCustomWrittenClasses should contain only the new class",
                expectedSecond, notCustomSet2);
    }
}
