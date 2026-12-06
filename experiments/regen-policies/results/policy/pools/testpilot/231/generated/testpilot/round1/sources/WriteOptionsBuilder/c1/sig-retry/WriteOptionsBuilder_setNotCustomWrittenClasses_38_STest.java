package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.junit.Assert.assertThat;
import org.hamcrest.Matchers;
import java.util.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#setNotCustomWrittenClasses(Collection)}.
 */
public class WriteOptionsBuilder_setNotCustomWrittenClasses_38_STest {

    @Test
    public void testSetNotCustomWrittenClasses() throws Exception {
        // Arrange: create a builder and a collection of classes to register
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Collection<Class<?>> notCustom = Arrays.asList(String.class, Integer.class, List.class);

        // Act: set the collection on the builder
        builder.setNotCustomWrittenClasses(notCustom);

        // Use reflection to obtain the private field that stores the collection
        Field field = WriteOptionsBuilder.class.getDeclaredField("notCustomWrittenClasses");
        field.setAccessible(true);
        Object stored = field.get(builder);

        // Assert: the stored object is a collection containing exactly the supplied classes
        assertTrue("Stored value should be a Collection", stored instanceof Collection);
        @SuppressWarnings("unchecked")
        Collection<Class<?>> storedCollection = (Collection<Class<?>>) stored;

        // The builder should keep the exact collection (or a copy with the same elements)
        assertEquals("Number of stored classes should match", notCustom.size(), storedCollection.size());
        assertThat("Stored collection should contain all supplied classes",
                storedCollection, Matchers.containsInAnyOrder(notCustom.toArray()));
    }
}
