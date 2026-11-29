package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#setNotCustomWrittenClasses(java.util.Collection)}.
 */
public class WriteOptionsBuilder_setNotCustomWrittenClasses_38_SDTest {

    @Test
    public void testSetNotCustomWrittenClasses() throws Exception {
        // Create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // First collection of classes
        List<Class<?>> first = Arrays.asList(String.class, Integer.class);
        builder.setNotCustomWrittenClasses(first);

        // Access the private field that stores the classes
        Field field = WriteOptionsBuilder.class.getDeclaredField("notCustomWrittenClasses");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> internalSet = (Set<Class<?>>) field.get(builder);

        // Verify that the internal set contains exactly the classes we supplied
        assertNotNull("Internal set should not be null after first call", internalSet);
        assertThat("Internal set should contain String and Integer",
                internalSet, Matchers.containsInAnyOrder(String.class, Integer.class));

        // Second collection – should replace the previous contents
        builder.setNotCustomWrittenClasses(Collections.singletonList(Double.class));
        @SuppressWarnings("unchecked")
        Set<Class<?>> internalSetAfterSecond = (Set<Class<?>>) field.get(builder);

        // Verify that only Double.class remains
        assertNotNull("Internal set should not be null after second call", internalSetAfterSecond);
        assertThat("Internal set should contain only Double after replacement",
                internalSetAfterSecond, Matchers.contains(Double.class));
        assertEquals("Internal set should have size 1 after replacement", 1, internalSetAfterSecond.size());
    }
}
