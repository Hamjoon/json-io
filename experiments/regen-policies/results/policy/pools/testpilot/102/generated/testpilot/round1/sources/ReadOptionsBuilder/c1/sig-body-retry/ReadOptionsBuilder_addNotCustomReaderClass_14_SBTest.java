package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Set;
import java.util.Arrays;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addNotCustomReaderClass_14_SBTest {

    @Test
    public void testAddNotCustomReaderClass() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: add a class and capture the returned builder for fluent‑API verification
        ReadOptionsBuilder returned = builder.addNotCustomReaderClass(String.class);
        builder.addNotCustomReaderClass(Integer.class); // add a second class

        // Assert: the method returns the same builder instance (fluent API)
        assertSame("addNotCustomReaderClass should return the same builder instance", builder, returned);

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, retrieve the Set that holds the not‑custom classes
        Field notCustomSetField = options.getClass().getDeclaredField("notCustomReadClasses");
        notCustomSetField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomSet = (Set<Class<?>>) notCustomSetField.get(options);

        // Verify that the set is not null and contains the classes we added
        assertNotNull("The notCustomReadClasses set should not be null", notCustomSet);
        assertTrue("The set should contain String.class", notCustomSet.contains(String.class));
        assertTrue("The set should contain Integer.class", notCustomSet.contains(Integer.class));

        // Additionally, ensure that both classes are present (useful if the set contains other defaults)
        assertTrue("The set should contain both added classes",
                notCustomSet.containsAll(Arrays.asList(String.class, Integer.class)));
    }
}
