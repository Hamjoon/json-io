package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNotCustomWrittenClass_33_STest {

    @Test
    public void testAddNotCustomWrittenClass() throws Exception {
        // Arrange – create a fresh builder instance
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – add a class that should be treated as “not custom written”
        WriteOptionsBuilder returned = builder.addNotCustomWrittenClass(String.class);

        // Assert – the method returns the same builder (fluent API)
        assertSame("addNotCustomWrittenClass should return the same builder instance",
                builder, returned);

        // Use reflection to obtain the internal Set that stores the classes
        Field field = WriteOptionsBuilder.class.getDeclaredField("notCustomWrittenClasses");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomSet = (Set<Class<?>>) field.get(builder);

        // Verify that the set now contains the class we added
        assertNotNull("Internal notCustomWrittenClasses set should not be null", notCustomSet);
        assertTrue("Set should contain String.class after addNotCustomWrittenClass",
                notCustomSet.contains(String.class));
    }
}
