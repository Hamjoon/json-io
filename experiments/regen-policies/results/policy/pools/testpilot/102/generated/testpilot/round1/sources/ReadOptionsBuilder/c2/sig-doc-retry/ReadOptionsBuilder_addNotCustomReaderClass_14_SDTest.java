package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import java.util.Set;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.MatcherAssert.assertThat;

public class ReadOptionsBuilder_addNotCustomReaderClass_14_SDTest {

    @Test
    public void testAddNotCustomReaderClass() {
        // Arrange – create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act – add two classes and verify the method returns the same builder for chaining
        ReadOptionsBuilder returned = builder.addNotCustomReaderClass(Integer.class);
        assertSame("addNotCustomReaderClass should return the same builder instance for chaining",
                builder, returned);
        builder.addNotCustomReaderClass(Double.class);

        // Build the ReadOptions instance (just to ensure the builder can still build)
        ReadOptions options = builder.build();
        assertNotNull("ReadOptions should be built successfully", options);

        // Assert – the not‑custom reader class set contains both added classes
        // The builder exposes the set directly; use it for verification.
        Set<Class<?>> notCustomSet = builder.getNotCustomReaderClasses();
        assertNotNull("The not‑custom reader class set should not be null", notCustomSet);
        assertThat("The set should contain the classes added via addNotCustomReaderClass",
                notCustomSet, hasItems(Integer.class, Double.class));
    }
}
