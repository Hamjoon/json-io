package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_build_57_SUTest {

    @Test
    public void testBuild() {
        // Create a fresh builder for the first instance
        WriteOptionsBuilder firstBuilder = new WriteOptionsBuilder();

        // Build the first WriteOptions instance
        WriteOptions first = firstBuilder.build();
        assertNotNull("First build should not be null", first);
        assertTrue("First build should be an instance of WriteOptions", first instanceof WriteOptions);

        // Create a new builder for the second instance (do not reuse the same builder)
        WriteOptionsBuilder secondBuilder = new WriteOptionsBuilder();

        // Build the second WriteOptions instance
        WriteOptions second = secondBuilder.build();
        assertNotNull("Second build should not be null", second);
        assertTrue("Second build should be an instance of WriteOptions", second instanceof WriteOptions);

        // The two instances must be distinct objects
        assertNotSame("Two builds from separate builders should produce different WriteOptions objects", first, second);
    }
}
