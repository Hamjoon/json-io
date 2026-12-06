package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_build_57_SUTest {

    @Test
    public void testBuild() {
        // Create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Build the first WriteOptions instance
        WriteOptions first = builder.build();
        assertNotNull("First build should not be null", first);
        assertTrue("First build should be an instance of WriteOptions", first instanceof WriteOptions);

        // Build a second WriteOptions instance without changing the builder
        WriteOptions second = builder.build();
        assertNotNull("Second build should not be null", second);
        assertTrue("Second build should be an instance of WriteOptions", second instanceof WriteOptions);

        // The two instances must be distinct objects (builder should produce a new instance each call)
        assertNotSame("Two successive builds should produce different WriteOptions objects", first, second);
    }
}
