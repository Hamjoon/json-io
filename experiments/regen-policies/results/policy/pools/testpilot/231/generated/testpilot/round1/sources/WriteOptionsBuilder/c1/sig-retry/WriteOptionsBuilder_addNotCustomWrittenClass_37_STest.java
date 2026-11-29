package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNotCustomWrittenClass_37_STest {

    @Test
    public void testAddNotCustomWrittenClass() throws Exception {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – add a class that should be treated as “not custom written”
        WriteOptionsBuilder returned = builder.addNotCustomWrittenClass(String.class);

        // Assert – the builder should be returned (fluent API)
        assertSame("addNotCustomWrittenClass should return the same builder instance",
                builder, returned);

        // Verify the builder now contains the class in its internal set
        Set<Class<?>> builderSet = builder.getNotCustomWrittenClasses();
        assertNotNull("Builder's not‑custom‑written class set should not be null", builderSet);
        assertTrue("Builder's not‑custom‑written class set must contain String.class",
                builderSet.contains(String.class));

        // Build the options
        WriteOptions options = builder.build();

        assertNotNull("WriteOptions should not be null", options);

        // Use reflection to inspect the private field inside WriteOptions
        Field field = WriteOptions.class.getDeclaredField("notCustomWrittenClasses");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> optionsSet = (Set<Class<?>>) field.get(options);

        assertNotNull("WriteOptions' not‑custom‑written class set should not be null", optionsSet);
        assertTrue("WriteOptions' not‑custom‑written class set must contain String.class",
                optionsSet.contains(String.class));
    }
}
