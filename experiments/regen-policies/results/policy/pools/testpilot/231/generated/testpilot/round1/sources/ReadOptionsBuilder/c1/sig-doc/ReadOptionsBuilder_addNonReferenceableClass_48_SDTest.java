package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Set;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addNonReferenceableClass_48_SDTest {

    @Test
    public void testAddNonReferenceableClass() throws Exception {
        // Arrange: create a builder and add a class that should be treated as non‑referenceable
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.addNonReferenceableClass(String.class);

        // Act: build the ReadOptions instance
        Object readOptions = builder.build();   // the concrete type is com.cedarsoftware.io.ReadOptions

        // Use reflection to obtain the private Set<Class<?>> field that stores the non‑referenceable classes
        Field nrField = readOptions.getClass().getDeclaredField("nonReferenceableClasses");
        nrField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> nonRefSet = (Set<Class<?>>) nrField.get(readOptions);

        // Assert: the set contains the class we added and nothing else (size == 1)
        assertNotNull("nonReferenceableClasses set should not be null", nonRefSet);
        assertEquals("nonReferenceableClasses set should contain exactly one entry", 1, nonRefSet.size());
        assertTrue("nonReferenceableClasses set should contain String.class", nonRefSet.contains(String.class));
    }
}
