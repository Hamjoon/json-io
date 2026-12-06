package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNotCustomWrittenClass_35_SDTest {

    @Test
    public void testAddNotCustomWrittenClass() throws Exception {
        // obtain a fresh builder instance
        WriteOptionsBuilder builder = WriteOptionsBuilder.builder();

        // invoke the method under test and verify fluent return
        WriteOptionsBuilder returned = builder.addNotCustomWrittenClass(String.class);
        assertSame("addNotCustomWrittenClass should return the same builder instance for chaining",
                builder, returned);

        // The internal collection that stores the classes is private.
        // Use reflection to obtain it – the field name in json‑io is
        // either 'notCustomWrittenClasses' or 'notCustomWrittenClassSet'.
        Field field;
        try {
            field = WriteOptionsBuilder.class.getDeclaredField("notCustomWrittenClasses");
        } catch (NoSuchFieldException e) {
            field = WriteOptionsBuilder.class.getDeclaredField("notCustomWrittenClassSet");
        }
        field.setAccessible(true);

        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomSet = (Set<Class<?>>) field.get(builder);
        assertNotNull("Internal not‑custom‑written class set must be instantiated", notCustomSet);
        assertTrue("The set should contain the class that was added",
                notCustomSet.contains(String.class));
    }
}
