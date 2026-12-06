package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.List;
import java.util.Arrays;

/**
 * Tests for {@link WriteOptionsBuilder#setNotCustomWrittenClasses(java.util.Collection)}.
 */
public class WriteOptionsBuilder_setNotCustomWrittenClasses_36_STest {

    @Test
    public void testSetNotCustomWrittenClasses() throws Exception {
        // Arrange – create a builder and a collection of classes to register
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        List<Class<?>> classes = Arrays.asList(String.class, Integer.class);

        // Act – invoke the method under test
        WriteOptionsBuilder returned = builder.setNotCustomWrittenClasses(classes);

        // Assert – the method should be fluent (return the same builder)
        assertSame("setNotCustomWrittenClasses should return the same builder instance", builder, returned);

        // -----------------------------------------------------------------
        // Find the internal field that holds the not‑custom‑written classes.
        // The exact field name is not part of the public API, so we locate it
        // dynamically by looking for a Collection field whose name contains
        // "notcustom". This makes the test robust against future refactorings.
        // -----------------------------------------------------------------
        Field targetField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Collection.class.isAssignableFrom(f.getType())
                && f.getName().toLowerCase().contains("notcustom")) {
                targetField = f;
                break;
            }
        }
        assertNotNull("Could not locate the internal collection field for not‑custom written classes", targetField);
        targetField.setAccessible(true);
        Object internal = targetField.get(builder);

        // -----------------------------------------------------------------
        // Verify the internal collection contents.
        // -----------------------------------------------------------------
        assertTrue("Internal field should be a Collection", internal instanceof Collection);
        @SuppressWarnings("unchecked")
        Collection<Class<?>> internalCollection = (Collection<Class<?>>) internal;

        assertEquals("Internal collection size should match the supplied collection",
                classes.size(), internalCollection.size());
        assertThat("Internal collection should contain exactly the supplied classes",
                internalCollection, Matchers.containsInAnyOrder(classes.toArray()));
    }
}
