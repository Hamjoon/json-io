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

        // The builder keeps the set of non‑referenceable classes in a private field.
        // Use reflection to obtain that field and verify its contents.
        Field nrField = builder.getClass().getDeclaredField("nonReferenceableClasses");
        nrField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> nonRefSet = (Set<Class<?>>) nrField.get(builder);

        // Assert: the set contains the class we added and nothing else (size == 1)
        assertNotNull("nonReferenceableClasses set should not be null", nonRefSet);
        assertEquals("nonReferenceableClasses set should contain exactly one entry", 1, nonRefSet.size());
        assertTrue("nonReferenceableClasses set should contain String.class", nonRefSet.contains(String.class));

        // Additionally, ensure that the built ReadOptions instance carries the same information.
        // ReadOptions exposes the same set via a public getter (if present); otherwise we fall back
        // to reflection on the ReadOptions instance.
        Object readOptions = builder.build(); // concrete type: com.cedarsoftware.io.ReadOptions
        Set<Class<?>> readOptionsSet;
        try {
            // Prefer the public accessor if it exists.
            readOptionsSet = (Set<Class<?>>) readOptions.getClass()
                    .getMethod("getNonReferenceableClasses")
                    .invoke(readOptions);
        } catch (NoSuchMethodException e) {
            // No public accessor – use reflection on the private field.
            Field roField = readOptions.getClass().getDeclaredField("nonReferenceableClasses");
            roField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Set<Class<?>> tmp = (Set<Class<?>>) roField.get(readOptions);
            readOptionsSet = tmp;
        }

        assertNotNull("ReadOptions nonReferenceableClasses set should not be null", readOptionsSet);
        assertEquals("ReadOptions nonReferenceableClasses set should contain exactly one entry", 1, readOptionsSet.size());
        assertTrue("ReadOptions nonReferenceableClasses set should contain String.class", readOptionsSet.contains(String.class));
    }
}
