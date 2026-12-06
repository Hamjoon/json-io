package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_setNotCustomWrittenClasses_38_STest {

    @Test
    public void testSetNotCustomWrittenClasses() throws Exception {
        // Prepare a collection of classes to be used as the "not custom written" list
        List<Class<?>> notCustom = new ArrayList<>();
        notCustom.add(String.class);
        notCustom.add(Integer.class);

        // Create a fresh builder instance
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Invoke the method under test and capture the returned builder (fluent API)
        WriteOptionsBuilder returned = builder.setNotCustomWrittenClasses(notCustom);

        // Verify that the method returns the same builder instance (fluent style)
        assertSame("setNotCustomWrittenClasses should return the same builder instance", builder, returned);

        // Build the WriteOptions instance that the builder creates
        WriteOptions options = builder.build();

        // Use reflection to access the private field that stores the collection inside WriteOptions
        Field field = WriteOptions.class.getDeclaredField("notCustomWrittenClasses");
        field.setAccessible(true);
        Object fieldValue = field.get(options);

        // The field should not be null
        assertNotNull("The internal notCustomWrittenClasses field should not be null after setting", fieldValue);

        // It should be the exact same collection instance that we passed in
        assertSame("The internal collection should be the same instance that was supplied",
                notCustom, fieldValue);

        // Additionally, verify the contents are as expected
        @SuppressWarnings("unchecked")
        Collection<Class<?>> stored = (Collection<Class<?>>) fieldValue;
        assertEquals("The stored collection should contain exactly the supplied classes",
                notCustom.size(), stored.size());
        assertTrue("Stored collection should contain String.class", stored.contains(String.class));
        assertTrue("Stored collection should contain Integer.class", stored.contains(Integer.class));
    }
}
