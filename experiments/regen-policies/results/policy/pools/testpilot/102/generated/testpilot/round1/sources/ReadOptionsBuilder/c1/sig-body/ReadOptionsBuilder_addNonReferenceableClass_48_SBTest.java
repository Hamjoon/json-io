package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Set;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addNonReferenceableClass_48_SBTest {

    @Test
    public void testAddNonReferenceableClass() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: add a class to the non‑referenceable list
        ReadOptionsBuilder returned = builder.addNonReferenceableClass(String.class);

        // Assert: the builder returns itself (fluent API)
        assertSame("addNonReferenceableClass should return the same builder instance", builder, returned);

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, retrieve the Set that holds non‑referenceable classes
        Field nonRefClassesField = options.getClass().getDeclaredField("nonRefClasses");
        nonRefClassesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> nonRefClasses = (Set<Class<?>>) nonRefClassesField.get(options);

        // Verify that the set now contains the class we added
        assertTrue("The non‑referenceable class set should contain String.class after addition",
                nonRefClasses.contains(String.class));
    }
}
