package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.util.Set;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ReadOptionsBuilder_addNotCustomReaderClass_14_STest {

    @Test
    public void testAddNotCustomReaderClass() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: add two distinct classes to the "not custom reader" list
        builder.addNotCustomReaderClass(String.class);
        builder.addNotCustomReaderClass(Integer.class);

        // Build the options and retrieve the internal set
        ReadOptions options = builder.build();
        Set<Class<?>> notCustomSet = options.getNotCustomReaderClasses();

        // Assert: the set contains both classes and is not null
        assertNotNull("The not‑custom‑reader set should not be null", notCustomSet);
        assertThat("The set should contain the added classes",
                notCustomSet, Matchers.hasItems(String.class, Integer.class));

        // Capture the size after the two distinct additions
        int sizeAfterTwoAdds = notCustomSet.size();

        // Act again: add a duplicate class
        builder.addNotCustomReaderClass(String.class);
        ReadOptions optionsAfterDuplicate = builder.build();
        Set<Class<?>> notCustomSetAfterDuplicate = optionsAfterDuplicate.getNotCustomReaderClasses();

        // Assert: the size should remain unchanged (no duplicates)
        assertEquals("Adding a duplicate class should not increase the set size",
                sizeAfterTwoAdds, notCustomSetAfterDuplicate.size());
    }
}
