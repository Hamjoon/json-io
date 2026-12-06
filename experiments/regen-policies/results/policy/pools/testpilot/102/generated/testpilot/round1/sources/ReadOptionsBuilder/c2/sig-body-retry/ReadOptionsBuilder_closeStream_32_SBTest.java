package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_closeStream_32_SBTest {

    @Test
    public void testCloseStream() {
        // Create a new builder and capture the default closeStream setting
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        boolean defaultClose = builder.build().isCloseStream();

        // Flip the default value and invoke the method under test
        boolean newValue = !defaultClose;
        ReadOptionsBuilder returned = builder.closeStream(newValue);

        // The method should return the same builder instance (fluent API)
        assertSame("closeStream should return the same builder instance", builder, returned);

        // The internal options object must reflect the new value
        assertEquals("closeStream flag should be updated to the provided value",
                     newValue, builder.build().isCloseStream());
    }
}
