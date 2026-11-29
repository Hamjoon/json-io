package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsNativeJsonObjects_20_SUTest {

    @Test
    public void testReturnAsNativeJsonObjects() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: enable native JSON object return and build the options
        ReadOptions options = builder.returnAsNativeJsonObjects().build();

        // Assert: the flag is set to true
        // The ReadOptions class exposes this flag via the getter getReturnAsNativeJsonObjects()
        assertTrue("returnAsNativeJsonObjects should be true after invoking the builder method",
                options.getReturnAsNativeJsonObjects());

        // Additionally verify that other flags retain their default values (optional sanity check)
        // For example, the default for 'useMaps' is false in Json-io
        // This ensures we are not inadvertently altering unrelated options.
        // Uncomment the line below if the ReadOptions class provides such a getter.
        // assertFalse(options.isUseMaps());
    }
}
