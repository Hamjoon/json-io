package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addNonReferenceableClass_48_SBDTest {

    @Test
    public void testAddNonReferenceableClass() throws Exception {
        // Arrange – create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act – add two different classes and obtain the built options
        builder.addNonReferenceableClass(String.class)
               .addNonReferenceableClass(Integer.class);
        ReadOptions options = builder.build();

        // Use reflection to reach the private Set<Class<?>> nonReferenceableClasses field
        Field nonRefField = ReadOptions.class.getDeclaredField("nonReferenceableClasses");
        nonRefField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> nonRefClasses = (Set<Class<?>>) nonRefField.get(options);

        // Assert – the set must contain the classes we added and nothing else
        assertNotNull("nonReferenceableClasses set should not be null", nonRefClasses);
        assertEquals("Exactly two classes should be registered as non‑referenceable",
                     2, nonRefClasses.size());
        assertTrue("String.class should be registered as non‑referenceable",
                   nonRefClasses.contains(String.class));
        assertTrue("Integer.class should be registered as non‑referenceable",
                   nonRefClasses.contains(Integer.class));
    }
}
