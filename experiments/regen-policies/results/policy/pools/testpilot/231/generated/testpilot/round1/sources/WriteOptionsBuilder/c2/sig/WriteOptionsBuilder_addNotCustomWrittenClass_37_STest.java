package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;
import java.util.Set;
import java.util.ArrayList;

/**
 * Tests for {@link WriteOptionsBuilder#addNotCustomWrittenClass(Class)}.
 */
public class WriteOptionsBuilder_addNotCustomWrittenClass_37_STest {

    @Test
    public void testAddNotCustomWrittenClass() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Class<?> testClass = ArrayList.class;

        // Act
        builder.addNotCustomWrittenClass(testClass);

        // Use reflection to obtain the private Set that stores the classes
        Field field = WriteOptionsBuilder.class.getDeclaredField("notCustomWrittenClasses");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomSet = (Set<Class<?>>) field.get(builder);

        // Assert that the set was created and contains the added class
        assertNotNull("The notCustomWrittenClasses set should be instantiated after adding a class", notCustomSet);
        assertThat("The set should contain the class that was added", notCustomSet, Matchers.hasItem(testClass));

        // Adding the same class again must not change the size (no duplicates)
        int sizeBefore = notCustomSet.size();
        builder.addNotCustomWrittenClass(testClass);
        assertEquals("Adding the same class again should not increase the set size", sizeBefore, notCustomSet.size());
    }
}
