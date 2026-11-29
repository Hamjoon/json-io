package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;

/**
 * Tests for {@link WriteOptionsBuilder#setNotCustomWrittenClasses(Collection)}.
 */
public class WriteOptionsBuilder_setNotCustomWrittenClasses_38_SBDTest {

    @Test
    public void testSetNotCustomWrittenClasses() throws Exception {
        // Create a builder and set an initial collection of classes.
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.setNotCustomWrittenClasses(Arrays.asList(String.class, Integer.class));

        // Replace the collection with a new one.
        builder.setNotCustomWrittenClasses(Collections.singletonList(Double.class));

        // Use reflection to obtain the internal WriteOptions instance.
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // From the WriteOptions instance, obtain the notCustomWrittenClasses field.
        Field notCustomField = options.getClass().getDeclaredField("notCustomWrittenClasses");
        notCustomField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Collection<Class<?>> notCustom = (Collection<Class<?>>) notCustomField.get(options);

        // Verify that the previous classes were cleared and only the new class remains.
        assertThat(notCustom, Matchers.contains(Double.class));
        assertEquals(1, notCustom.size());

        // Now clear the list by passing an empty collection.
        builder.setNotCustomWrittenClasses(Collections.emptyList());
        @SuppressWarnings("unchecked")
        Collection<Class<?>> cleared = (Collection<Class<?>>) notCustomField.get(options);
        assertTrue("The notCustomWrittenClasses collection should be empty after setting an empty list", cleared.isEmpty());
    }
}
