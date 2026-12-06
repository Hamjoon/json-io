package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_unknownTypeClass_31_SBTest {

    @Test
    public void testUnknownTypeClass() {
        // Arrange – create a builder and a class to use as the unknown‑type placeholder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Class<?> expected = java.util.ArrayList.class;

        // Act – invoke the method under test
        ReadOptionsBuilder returned = builder.unknownTypeClass(expected);

        // Assert – the builder should be returned (fluent API)
        assertSame("unknownTypeClass should return the same builder instance", builder, returned);

        // Build the options and verify the unknown‑type class was stored correctly
        ReadOptions options = builder.build();
        assertNotNull("ReadOptions should not be null after build()", options);
        assertSame("unknownTypeClass should be set to the supplied class",
                expected, options.getUnknownTypeClass());
    }
}
