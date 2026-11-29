package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Set;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link WriteOptionsBuilder#addNotCustomWrittenClass(Class)}.
 */
public class WriteOptionsBuilder_addNotCustomWrittenClass_37_SDTest {

    @Test
    public void testAddNotCustomWrittenClass() throws Exception {
        // Arrange – create a fresh builder and add a class to the not‑custom‑written list
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addNotCustomWrittenClass(String.class);

        // Build the WriteOptions instance – the internal set lives in the built options object
        WriteOptions options = builder.build();

        // Use reflection to obtain the internal Set that stores the classes.
        // The field name is defined in WriteOptions (not in the builder).
        Field field = WriteOptions.class.getDeclaredField("notCustomWrittenClasses");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomSet = (Set<Class<?>>) field.get(options);

        // Assert – the set contains the class we added and no other unexpected entries
        assertNotNull("The internal not‑custom‑written set should not be null", notCustomSet);
        assertThat("The set should contain the class that was added",
                notCustomSet, Matchers.hasItem(String.class));
        // The set should contain exactly one element (the one we added)
        assertEquals("The set should contain exactly one class", 1, notCustomSet.size());
    }
}
