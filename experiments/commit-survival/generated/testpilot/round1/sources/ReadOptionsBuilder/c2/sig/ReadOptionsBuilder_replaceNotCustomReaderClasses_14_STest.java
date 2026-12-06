package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceNotCustomReaderClasses_14_STest {

    @Test
    public void testReplaceNotCustomReaderClasses() {
        // Create a new builder instance
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // First, set an initial collection of classes
        List<Class<?>> initial = Arrays.asList(String.class);
        builder.replaceNotCustomReaderClasses(initial);

        // Now replace the collection with a different set of classes
        List<Class<?>> replacement = Arrays.asList(Integer.class, java.util.Date.class);
        builder.replaceNotCustomReaderClasses(replacement);

        // Build the ReadOptions to inspect the internal state
        ReadOptions options = builder.build();

        // Retrieve the not‑custom‑reader‑classes set from the built options
        Set<Class<?>> notCustom = options.getNotCustomReaderClasses();

        // Verify that the set contains exactly the replacement collection
        assertEquals("The not‑custom‑reader‑classes set should contain exactly the replacement classes",
                     replacement.size(), notCustom.size());
        assertTrue("The set should contain Integer.class", notCustom.contains(Integer.class));
        assertTrue("The set should contain java.util.Date.class", notCustom.contains(java.util.Date.class));

        // Verify that the previously added class is no longer present
        assertFalse("The set should no longer contain String.class after replacement",
                    notCustom.contains(String.class));
    }
}
