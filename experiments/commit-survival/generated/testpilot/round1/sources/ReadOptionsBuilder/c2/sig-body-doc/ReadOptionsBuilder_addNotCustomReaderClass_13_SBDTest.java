package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.Set;

/**
 * Tests for {@link ReadOptionsBuilder#addNotCustomReaderClass(Class)}.
 */
public class ReadOptionsBuilder_addNotCustomReaderClass_13_SBDTest {

    @Test
    public void testAddNotCustomReaderClass() throws Exception {
        // Arrange: create a builder and add two distinct classes
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addNotCustomReaderClass(String.class)
                .addNotCustomReaderClass(Integer.class);

        // Act: build the ReadOptions instance
        Object readOptions = builder.build();   // the concrete type is ReadOptions

        // Use reflection to obtain the private Set<Class<?>> notCustomReadClasses field
        Field field = readOptions.getClass().getDeclaredField("notCustomReadClasses");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomSet = (Set<Class<?>>) field.get(readOptions);

        // Assert: both classes are present in the set
        assertNotNull("The notCustomReadClasses set should not be null", notCustomSet);
        assertThat("Set should contain String.class", notCustomSet, Matchers.hasItem(String.class));
        assertThat("Set should contain Integer.class", notCustomSet, Matchers.hasItem(Integer.class));
        assertEquals("Set size should be exactly 2", 2, notCustomSet.size());
    }
}
