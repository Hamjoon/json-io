package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import java.util.Arrays;
import java.util.Collection;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilder_setNotCustomWrittenClasses_34_SDTest {

    @Test
    public void testSetNotCustomWrittenClasses() {
        // First set of classes
        Collection<Class<?>> first = Arrays.asList(String.class, Integer.class);
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.setNotCustomWrittenClasses(first);
        WriteOptions opts = builder.build();

        // Verify that the first collection is stored correctly
        assertThat(opts.getNotCustomWrittenClasses(),
                containsInAnyOrder(String.class, Integer.class));

        // Replace with a different collection
        Collection<Class<?>> second = Arrays.asList(Double.class);
        builder.setNotCustomWrittenClasses(second);
        opts = builder.build();

        // Verify that the previous collection has been replaced
        assertThat(opts.getNotCustomWrittenClasses(),
                contains(Double.class));
        // Ensure the old classes are no longer present
        assertFalse(opts.getNotCustomWrittenClasses().contains(String.class));
        assertFalse(opts.getNotCustomWrittenClasses().contains(Integer.class));
    }
}
