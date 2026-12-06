package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNotCustomWrittenClass_35_SBTest {

    // Simple dummy class used for the test
    private static class Dummy {}

    @Test
    public void testAddNotCustomWrittenClass() throws Exception {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – add the Dummy class and capture the returned builder (fluent API)
        WriteOptionsBuilder returned = builder.addNotCustomWrittenClass(Dummy.class);

        // Build the WriteOptions instance that holds the internal state
        WriteOptions options = builder.build();

        // Assert – the returned builder should be the same instance (fluent)
        assertSame("addNotCustomWrittenClass should return the same builder instance",
                builder, returned);

        // Use reflection to access the private Set<Class<?>> notCustomWrittenClasses field
        Field field = WriteOptions.class.getDeclaredField("notCustomWrittenClasses");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomSet = (Set<Class<?>>) field.get(options);

        // Verify that the set contains the Dummy class and only that class
        assertNotNull("The notCustomWrittenClasses set should not be null", notCustomSet);
        assertTrue("The set should contain the class added via addNotCustomWrittenClass",
                notCustomSet.contains(Dummy.class));
        assertEquals("The set should contain exactly one entry", 1, notCustomSet.size());
    }
}
