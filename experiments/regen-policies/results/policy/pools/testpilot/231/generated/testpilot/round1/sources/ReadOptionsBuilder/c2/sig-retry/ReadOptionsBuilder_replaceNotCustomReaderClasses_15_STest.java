package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceNotCustomReaderClasses_15_STest {

    @Test
    public void testReplaceNotCustomReaderClasses() {
        // Create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // First collection of classes
        List<Class<?>> first = Arrays.asList(String.class, Integer.class);

        // Call the method and verify it returns the same builder (fluent API)
        ReadOptionsBuilder returned = builder.replaceNotCustomReaderClasses(first);
        assertSame("replaceNotCustomReaderClasses should return the same builder instance",
                builder, returned);

        // Build the options and inspect the stored set via the public getter
        ReadOptions options = builder.build();
        Set<Class<?>> internalSet = options.getNotCustomReaderClasses();

        // Verify the internal set now contains exactly the classes from the first collection
        assertEquals("Internal set size should match the first collection size",
                first.size(), internalSet.size());
        assertTrue("Internal set should contain all classes from the first collection",
                internalSet.containsAll(first));

        // Second collection – should replace the previous contents
        List<Class<?>> second = Collections.singletonList(Double.class);
        builder.replaceNotCustomReaderClasses(second);
        ReadOptions optionsAfterReplace = builder.build();
        Set<Class<?>> internalSetAfterReplace = optionsAfterReplace.getNotCustomReaderClasses();

        // Verify the internal set now reflects only the second collection
        assertEquals("Internal set should be replaced with the second collection size",
                second.size(), internalSetAfterReplace.size());
        assertTrue("Internal set should contain the class from the second collection",
                internalSetAfterReplace.containsAll(second));
        assertFalse("Internal set should no longer contain classes from the first collection",
                internalSetAfterReplace.contains(String.class));
        assertFalse("Internal set should no longer contain classes from the first collection",
                internalSetAfterReplace.contains(Integer.class));
    }
}
