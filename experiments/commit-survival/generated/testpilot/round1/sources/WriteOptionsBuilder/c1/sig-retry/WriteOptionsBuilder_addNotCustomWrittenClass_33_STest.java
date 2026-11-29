package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNotCustomWrittenClass_33_STest {

    @Test
    public void testAddNotCustomWrittenClass() throws Exception {
        // Arrange – create a fresh builder instance
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – add a class that should be treated as “not custom written”
        WriteOptionsBuilder returned = builder.addNotCustomWrittenClass(String.class);

        // Assert – the method returns the same builder (fluent API)
        assertSame("addNotCustomWrittenClass should return the same builder instance",
                builder, returned);

        // Use reflection to locate the internal Set that stores the classes.
        // The exact field name may vary between library versions, so we search
        // for any Set<Class<?>> field and verify that it contains the added class.
        Field[] fields = WriteOptionsBuilder.class.getDeclaredFields();
        boolean found = false;

        for (Field field : fields) {
            // We are only interested in fields that are a Set (or a subclass thereof)
            if (!Set.class.isAssignableFrom(field.getType())) {
                continue;
            }

            // Make the field accessible and inspect its contents
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            Set<Class<?>> set = (Set<Class<?>>) field.get(builder);

            // Guard against null (some Set fields may be lazily initialised)
            if (set == null) {
                continue;
            }

            // If the set contains the class we added, we have found the correct field
            if (set.contains(String.class)) {
                found = true;
                break;
            }
        }

        assertTrue("The builder should store String.class in one of its internal Set<Class<?>> fields after addNotCustomWrittenClass",
                found);
    }
}
