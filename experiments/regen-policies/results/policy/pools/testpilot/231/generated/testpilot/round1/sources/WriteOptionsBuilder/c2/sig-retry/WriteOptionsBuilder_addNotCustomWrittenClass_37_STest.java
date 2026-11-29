package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;
import java.util.Set;

/**
 * Tests for {@link WriteOptionsBuilder#addNotCustomWrittenClass(Class)}.
 *
 * The original test accessed a non‑existent field {@code notCustomWrittenClasses}
 * on {@code WriteOptionsBuilder}.  The actual storage lives inside the
 * {@link WriteOptions} instance produced by the builder.  This test now builds the
 * {@code WriteOptions} object and inspects that internal set via reflection.
 */
public class WriteOptionsBuilder_addNotCustomWrittenClass_37_STest {

    @Test
    public void testAddNotCustomWrittenClass() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Class<?> testClass = java.util.ArrayList.class;

        // Act – add the class once
        builder.addNotCustomWrittenClass(testClass);
        WriteOptions options = builder.build();

        // Use reflection to obtain the private Set that stores the classes
        Field field = WriteOptions.class.getDeclaredField("notCustomWrittenClasses");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomSet = (Set<Class<?>>) field.get(options);

        // Assert that the set was created and contains the added class
        assertNotNull("The notCustomWrittenClasses set should be instantiated after adding a class",
                      notCustomSet);
        assertThat("The set should contain the class that was added",
                   notCustomSet, Matchers.hasItem(testClass));

        // Adding the same class again must not change the size (no duplicates)
        int sizeBefore = notCustomSet.size();
        builder.addNotCustomWrittenClass(testClass);
        WriteOptions optionsAfterDuplicate = builder.build();
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomSetAfterDuplicate = (Set<Class<?>>) field.get(optionsAfterDuplicate);
        assertEquals("Adding the same class again should not increase the set size",
                     sizeBefore, notCustomSetAfterDuplicate.size());
    }
}
