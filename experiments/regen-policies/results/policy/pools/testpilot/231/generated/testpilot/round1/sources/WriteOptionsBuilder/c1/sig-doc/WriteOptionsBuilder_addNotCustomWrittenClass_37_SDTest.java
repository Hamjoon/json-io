package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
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
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – add a class to the not‑custom‑written list
        builder.addNotCustomWrittenClass(String.class);

        // Use reflection to obtain the internal Set that stores the classes.
        // The field name is based on the source code of json‑io (as of the latest version).
        Field field = WriteOptionsBuilder.class.getDeclaredField("notCustomWrittenClasses");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomSet = (Set<Class<?>>) field.get(builder);

        // Assert – the set contains the class we added and no other unexpected entries
        assertNotNull("The internal not‑custom‑written set should not be null", notCustomSet);
        assertThat("The set should contain the class that was added",
                notCustomSet, Matchers.hasItem(String.class));
        // The set should contain exactly one element (the one we added)
        assertEquals("The set should contain exactly one class", 1, notCustomSet.size());
    }
}
