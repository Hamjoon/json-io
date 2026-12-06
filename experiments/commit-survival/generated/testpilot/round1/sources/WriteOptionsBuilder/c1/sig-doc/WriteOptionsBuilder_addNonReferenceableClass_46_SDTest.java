package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNonReferenceableClass_46_SDTest {

    @Test
    public void testAddNonReferenceableClass() throws Exception {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – add a class that should be treated as non‑referenceable
        builder.addNonReferenceableClass(String.class);

        // Assert – the internal set of non‑referenceable classes contains the added class
        Field field = WriteOptionsBuilder.class.getDeclaredField("nonReferenceableClasses");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> nonRefSet = (Set<Class<?>>) field.get(builder);

        assertNotNull("The non‑referenceable class set should not be null", nonRefSet);
        assertTrue("The set should contain String.class after addNonReferenceableClass",
                nonRefSet.contains(String.class));
    }
}
