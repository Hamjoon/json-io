package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.util.Arrays;
import java.util.Collection;
import java.util.Set;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceNotCustomReaderClasses_15_SDTest {

    @Test
    public void testReplaceNotCustomReaderClasses() {
        // Arrange: create a builder and add an initial class to the not‑custom list
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.addNotCustomReaderClass(String.class); // should be removed after replace

        // Act: replace the not‑custom list with a new collection
        Collection<Class<?>> newNotCustom = Arrays.asList(Integer.class, Double.class);
        builder.replaceNotCustomReaderClasses(newNotCustom);
        ReadOptions options = builder.build();

        // Assert: the built options contain exactly the new classes and not the old one
        // The builder exposes the current not‑custom set; after replacement it should
        // reflect the same data that the built ReadOptions will use.
        Set<Class<?>> result = builder.getNotCustomReaderClasses();

        assertEquals("The not‑custom class set should contain exactly 2 entries", 2, result.size());
        assertTrue("Result should contain Integer.class", result.contains(Integer.class));
        assertTrue("Result should contain Double.class", result.contains(Double.class));
        assertFalse("Result should not contain String.class (old entry)", result.contains(String.class));
    }
}
