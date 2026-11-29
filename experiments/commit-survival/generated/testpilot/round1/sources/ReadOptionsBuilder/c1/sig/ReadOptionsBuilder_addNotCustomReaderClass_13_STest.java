package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;

public class ReadOptionsBuilder_addNotCustomReaderClass_13_STest {

    @Test
    public void testAddNotCustomReaderClass() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: add a class to the not‑custom‑reader list and capture the returned builder
        ReadOptionsBuilder returned = builder.addNotCustomReaderClass(String.class);

        // Assert: the method should return the same builder instance (fluent API)
        assertSame("addNotCustomReaderClass should return the same builder for chaining", builder, returned);

        // Build the ReadOptions and verify the internal set contains the added class
        ReadOptions options = builder.build();
        assertNotNull("ReadOptions should not be null after build()", options);

        Set<Class<?>> notCustomSet = options.getNotCustomReaderClasses();
        assertNotNull("The not‑custom‑reader class set should be initialized", notCustomSet);
        assertTrue("The set should contain the class added via addNotCustomReaderClass",
                notCustomSet.contains(String.class));
    }
}
