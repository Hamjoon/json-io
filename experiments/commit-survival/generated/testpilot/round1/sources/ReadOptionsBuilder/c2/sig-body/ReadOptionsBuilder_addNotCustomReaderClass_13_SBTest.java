package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Set;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addNotCustomReaderClass_13_SBTest {

    @Test
    public void testAddNotCustomReaderClass() throws Exception {
        // Arrange: create a new builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: add a class and capture the returned builder (fluent API)
        ReadOptionsBuilder returned = builder.addNotCustomReaderClass(String.class);
        // add a second class to ensure the set can hold multiple entries
        builder.addNotCustomReaderClass(Integer.class);

        // Build the options object
        ReadOptions options = builder.build();

        // Assert: the returned builder is the same instance (fluent)
        assertSame("addNotCustomReaderClass should return the same builder instance", builder, returned);

        // Use reflection to access the private Set<Class<?>> notCustomReadClasses field
        Field field = ReadOptions.class.getDeclaredField("notCustomReadClasses");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomSet = (Set<Class<?>>) field.get(options);

        // Verify that both classes were added
        assertNotNull("The notCustomReadClasses set should not be null", notCustomSet);
        assertTrue("String.class should be present in notCustomReadClasses", notCustomSet.contains(String.class));
        assertTrue("Integer.class should be present in notCustomReadClasses", notCustomSet.contains(Integer.class));
        // Ensure no unexpected classes are present
        assertEquals("Exactly two classes should be in notCustomReadClasses", 2, notCustomSet.size());
    }
}
