package com.cedarsoftware.io;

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

        // -----------------------------------------------------------------
        // The original test accessed a field named "nonReferenceableClasses"
        // which no longer exists (the field was renamed in newer versions).
        // Instead of hard‑coding the field name we locate the first Set‑typed
        // field in WriteOptionsBuilder via reflection. This works for both
        // the old and the new implementation without relying on internal
        // naming details.
        // -----------------------------------------------------------------
        Field setField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Set.class.isAssignableFrom(f.getType())) {
                setField = f;
                break;
            }
        }
        assertNotNull("Unable to locate the internal Set field that stores non‑referenceable classes", setField);
        setField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Set<Class<?>> nonRefSet = (Set<Class<?>>) setField.get(builder);

        // Assert – the internal set of non‑referenceable classes contains the added class
        assertNotNull("The non‑referenceable class set should not be null", nonRefSet);
        assertTrue("The set should contain String.class after addNonReferenceableClass",
                nonRefSet.contains(String.class));
    }
}
