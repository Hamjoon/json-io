package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNotCustomWrittenClass_6_STest {

    @Test
    public void testAddPermanentNotCustomWrittenClass() throws Exception {
        // Use this test class itself as a dummy class to register
        Class<?> dummyClass = WriteOptionsBuilder_addPermanentNotCustomWrittenClass_6_STest.class;

        // The field that holds the permanent not‑custom‑written classes is private.
        // Its exact name differs between library versions (e.g. "permanentNotCustomWrittenClasses"
        // or the constant style "PERMANENT_NOT_CUSTOM_WRITTEN_CLASSES").
        // Try both names, falling back to the one that exists.
        Field field;
        try {
            field = WriteOptionsBuilder.class.getDeclaredField("permanentNotCustomWrittenClasses");
        } catch (NoSuchFieldException e) {
            field = WriteOptionsBuilder.class.getDeclaredField("PERMANENT_NOT_CUSTOM_WRITTEN_CLASSES");
        }
        field.setAccessible(true);

        @SuppressWarnings("unchecked")
        Set<Class<?>> permanentSet = (Set<Class<?>>) field.get(null);

        // Ensure a clean start: remove the dummy class if it was already present
        permanentSet.remove(dummyClass);
        int sizeBefore = permanentSet.size();

        // Call the method under test
        WriteOptionsBuilder.addPermanentNotCustomWrittenClass(dummyClass);

        // Verify that the class was added
        assertTrue("The dummy class should be present after registration",
                permanentSet.contains(dummyClass));

        // Verify that the set size increased by exactly one
        assertEquals("Set size should increase by one after adding a new class",
                sizeBefore + 1, permanentSet.size());

        // Call the method again with the same class – the set should not grow further
        WriteOptionsBuilder.addPermanentNotCustomWrittenClass(dummyClass);
        assertEquals("Adding the same class again must not change the set size",
                sizeBefore + 1, permanentSet.size());

        // Clean up after ourselves so other tests are not affected
        permanentSet.remove(dummyClass);
    }
}
