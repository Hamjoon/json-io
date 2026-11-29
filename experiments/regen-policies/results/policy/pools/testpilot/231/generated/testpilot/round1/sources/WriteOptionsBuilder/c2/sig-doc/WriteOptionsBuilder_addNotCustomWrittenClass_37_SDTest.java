package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNotCustomWrittenClass_37_SDTest {

    @Test
    public void testAddNotCustomWrittenClass() throws Exception {
        // Arrange – create a fresh builder instance
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – add a class to the not‑custom‑written list and capture the returned builder
        WriteOptionsBuilder returned = builder.addNotCustomWrittenClass(String.class);

        // Assert – the method should return the same builder (fluent API)
        assertSame("addNotCustomWrittenClass should return the same builder instance", builder, returned);

        // Use reflection to obtain the internal Set that stores the classes
        Field field = WriteOptionsBuilder.class.getDeclaredField("notCustomWrittenClasses");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomSet = (Set<Class<?>>) field.get(builder);

        // Verify that the Set now contains the class we added
        assertNotNull("Internal notCustomWrittenClasses set should not be null", notCustomSet);
        assertTrue("Set should contain the class that was added", notCustomSet.contains(String.class));

        // Adding another class should simply enlarge the set
        builder.addNotCustomWrittenClass(Integer.class);
        assertTrue("Set should contain the second class that was added", notCustomSet.contains(Integer.class));
        assertEquals("Set size should be 2 after adding two distinct classes", 2, notCustomSet.size());
    }
}
