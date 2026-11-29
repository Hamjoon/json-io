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

        // Use reflection to obtain the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object optionsBefore = optionsField.get(builder);

        // Retrieve the private Set<Class<?>> notCustomWrittenClasses (may be null)
        Field setField = optionsBefore.getClass().getDeclaredField("notCustomWrittenClasses");
        setField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> beforeSet = (Set<Class<?>>) setField.get(optionsBefore);
        int initialSize = beforeSet == null ? 0 : beforeSet.size();

        // Act: add a class and capture the returned builder
        WriteOptionsBuilder returned = builder.addNotCustomWrittenClass(String.class);

        // Assert: the method returns the same builder (fluent API)
        assertSame("addNotCustomWrittenClass should return the same builder instance", builder, returned);

        // Retrieve the set again after the call
        Object optionsAfter = optionsField.get(builder);
        Field setFieldAfter = optionsAfter.getClass().getDeclaredField("notCustomWrittenClasses");
        setFieldAfter.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> afterSet = (Set<Class<?>>) setFieldAfter.get(optionsAfter);

        // Verify that the set is not null and contains the added class
        assertNotNull("The notCustomWrittenClasses set should have been created", afterSet);
        assertThat("The set should contain the class that was added", afterSet,
                Matchers.hasItem(String.class));

        // Verify that exactly one new entry was added
        int expectedSize = initialSize + 1;
        assertEquals("The set should contain exactly one additional entry", expectedSize, afterSet.size());
    }
}
