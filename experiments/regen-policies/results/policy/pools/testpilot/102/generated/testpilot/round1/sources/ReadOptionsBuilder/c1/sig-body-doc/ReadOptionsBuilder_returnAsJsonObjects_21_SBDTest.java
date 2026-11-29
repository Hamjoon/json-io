package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

/**
 * Tests the {@link ReadOptionsBuilder#returnAsJsonObjects()} method.
 */
public class ReadOptionsBuilder_returnAsJsonObjects_21_SBDTest {

    @Test
    public void testReturnAsJsonObjects() {
        // Arrange: create a new builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: configure the builder to return JSON objects
        builder.returnAsJsonObjects();
        ReadOptions options = builder.build();

        // Assert: the return type should be JSON_OBJECTS
        assertNotNull("ReadOptions should not be null", options);
        assertThat("Return type should be JSON_OBJECTS",
                options.getReturnType(),
                is(ReadOptions.ReturnType.JSON_OBJECTS));
    }
}
