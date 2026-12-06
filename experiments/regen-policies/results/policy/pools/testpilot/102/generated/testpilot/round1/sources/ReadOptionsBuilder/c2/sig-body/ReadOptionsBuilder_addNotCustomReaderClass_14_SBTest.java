package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addNotCustomReaderClass_14_SBTest {

    @Test
    public void testAddNotCustomReaderClass() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act – add a few classes
        builder.addNotCustomReaderClass(String.class)
               .addNotCustomReaderClass(Integer.class);

        // Use reflection to reach the internal Set that stores the classes
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The field inside the options object that holds the class set is named "notCustomReadClasses"
        Field setField = options.getClass().getDeclaredField("notCustomReadClasses");
        setField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomSet = (Set<Class<?>>) setField.get(options);

        // Assert – the set contains exactly the classes we added
        assertNotNull("The internal notCustomReadClasses set should not be null", notCustomSet);
        assertEquals("The set should contain exactly two entries", 2, notCustomSet.size());
        assertTrue("Set should contain String.class", notCustomSet.contains(String.class));
        assertTrue("Set should contain Integer.class", notCustomSet.contains(Integer.class));

        // Verify that the method returns the builder itself (fluent API)
        ReadOptionsBuilder returned = builder.addNotCustomReaderClass(Double.class);
        assertSame("addNotCustomReaderClass should return the same builder instance", builder, returned);
        // Ensure the newly added class is now present
        assertTrue("Set should now contain Double.class", notCustomSet.contains(Double.class));
    }
}
