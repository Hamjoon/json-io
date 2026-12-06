package com.cedarsoftware.io;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.Set;

/**
 * Tests for {@link WriteOptionsBuilder#addNotCustomWrittenClass(Class)}.
 */
public class WriteOptionsBuilder_addNotCustomWrittenClass_35_SBTest {

    @Test
    public void testAddNotCustomWrittenClass() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: add a class and capture the returned builder
        WriteOptionsBuilder returned = builder.addNotCustomWrittenClass(String.class);

        // Assert: the method returns the same builder (fluent API)
        assertSame("addNotCustomWrittenClass should return the same builder instance", builder, returned);

        // Use reflection to inspect the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, retrieve the private Set<Class<?>> notCustomWrittenClasses
        Field setField = options.getClass().getDeclaredField("notCustomWrittenClasses");
        setField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomWrittenClasses = (Set<Class<?>>) setField.get(options);

        // Verify that the set is not null, contains the added class, and has the expected size
        assertNotNull("The notCustomWrittenClasses set should have been created", notCustomWrittenClasses);
        assertThat("The set should contain the class that was added", notCustomWrittenClasses,
                Matchers.hasItem(String.class));
        assertEquals("The set should contain exactly one entry", 1, notCustomWrittenClasses.size());
    }
}
