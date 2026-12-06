package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collection;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_setNotCustomWrittenClasses_36_SDTest {

    @Test
    public void testSetNotCustomWrittenClasses() throws Exception {
        // Create a builder instance using the public constructor (the static builder() method does not exist)
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // First set a collection of classes – this will be overwritten by the next call
        builder.setNotCustomWrittenClasses(Arrays.asList(String.class, Integer.class));

        // Now set a new collection; the previous collection must be replaced
        builder.setNotCustomWrittenClasses(Arrays.asList(Double.class));

        // Use reflection to obtain the internal field that stores the not‑custom‑written classes
        Field field = WriteOptionsBuilder.class.getDeclaredField("notCustomWrittenClasses");
        field.setAccessible(true);
        Object internal = field.get(builder);

        // The field should be a Collection (normally a Set) containing only Double.class
        assertTrue("Internal notCustomWrittenClasses should be a Collection", internal instanceof Collection);
        @SuppressWarnings("unchecked")
        Collection<Class<?>> notCustom = (Collection<Class<?>>) internal;

        // Verify that the collection has been replaced correctly
        assertEquals("Collection should contain exactly one element after replacement", 1, notCustom.size());
        assertTrue("Collection should contain Double.class", notCustom.contains(Double.class));
        assertFalse("Collection should no longer contain String.class", notCustom.contains(String.class));
        assertFalse("Collection should no longer contain Integer.class", notCustom.contains(Integer.class));
    }
}
