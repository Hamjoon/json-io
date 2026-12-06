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
 *
 * The original test accessed a non‑existent field on {@code WriteOptionsBuilder}. The
 * {@code notCustomWrittenClasses} collection is actually stored inside the {@code WriteOptions}
 * instance that the builder creates. This fixed test uses reflection to reach that inner
 * field via the builder's {@code options} field.
 */
public class WriteOptionsBuilder_setNotCustomWrittenClasses_38_SDTest {

    /**
     * Retrieves the internal {@code notCustomWrittenClasses} set from a {@code WriteOptionsBuilder}
     * instance using reflection.
     *
     * @param builder the builder to inspect
     * @return the mutable {@code Set<Class<?>>} used internally
     * @throws Exception if reflection fails
     */
    @SuppressWarnings("unchecked")
    private static Set<Class<?>> getInternalNotCustomWrittenClasses(WriteOptionsBuilder builder) throws Exception {
        // The builder holds a WriteOptions instance in a private field called "options"
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object writeOptions = optionsField.get(builder);

        // Inside WriteOptions the set is stored in a private field named "notCustomWrittenClasses"
        Field notCustomField = writeOptions.getClass().getDeclaredField("notCustomWrittenClasses");
        notCustomField.setAccessible(true);
        return (Set<Class<?>>) notCustomField.get(writeOptions);
    }

    @Test
    public void testSetNotCustomWrittenClasses() throws Exception {
        // Create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // First collection of classes
        List<Class<?>> first = Arrays.asList(String.class, Integer.class);
        builder.setNotCustomWrittenClasses(first);

        // Access the private set that stores the classes
        Set<Class<?>> internalSet = getInternalNotCustomWrittenClasses(builder);

        // Verify that the internal set contains exactly the classes we supplied
        assertNotNull("Internal set should not be null after first call", internalSet);
        assertThat("Internal set should contain String and Integer",
                internalSet, Matchers.containsInAnyOrder(String.class, Integer.class));

        // Second collection – should replace the previous contents
        builder.setNotCustomWrittenClasses(Collections.singletonList(Double.class));
        Set<Class<?>> internalSetAfterSecond = getInternalNotCustomWrittenClasses(builder);

        // Verify that only Double.class remains
        assertNotNull("Internal set should not be null after second call", internalSetAfterSecond);
        assertThat("Internal set should contain only Double after replacement",
                internalSetAfterSecond, Matchers.contains(Double.class));
        assertEquals("Internal set should have size 1 after replacement", 1, internalSetAfterSecond.size());
    }
}
