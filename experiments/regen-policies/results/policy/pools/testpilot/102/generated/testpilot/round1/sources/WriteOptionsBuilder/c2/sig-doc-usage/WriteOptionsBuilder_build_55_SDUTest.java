package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the {@link WriteOptionsBuilder#build()} method to ensure that the
 * {@link WriteOptions} instance reflects the configuration supplied to the
 * builder.
 */
public class WriteOptionsBuilder_build_55_SDUTest {

    @Test
    public void testBuild() throws Exception {
        // Arrange – configure the builder with a couple of distinct options
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .prettyPrint(true)
                .writeLongsAsStrings(true);

        // Act – build the WriteOptions instance
        WriteOptions options = builder.build();

        // Assert – the returned object is not null
        assertNotNull("WriteOptions should not be null", options);

        // Use reflection to verify that the internal state matches the builder settings
        // prettyPrint
        Field prettyPrintField = options.getClass().getDeclaredField("prettyPrint");
        prettyPrintField.setAccessible(true);
        boolean prettyPrintValue = (Boolean) prettyPrintField.get(options);
        assertTrue("prettyPrint should be true", prettyPrintValue);

        // writeLongsAsStrings
        Field writeLongsField = options.getClass().getDeclaredField("writeLongsAsStrings");
        writeLongsField.setAccessible(true);
        boolean writeLongsValue = (Boolean) writeLongsField.get(options);
        assertTrue("writeLongsAsStrings should be true", writeLongsValue);
    }
}
