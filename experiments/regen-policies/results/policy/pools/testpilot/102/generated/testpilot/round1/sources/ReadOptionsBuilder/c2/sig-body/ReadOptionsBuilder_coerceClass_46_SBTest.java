package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Map;
import java.util.ArrayList;
import java.util.LinkedList;

public class ReadOptionsBuilder_coerceClass_46_SBTest {

    @Test
    public void testCoerceClass() {
        // Arrange – create a builder and configure coercions
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // valid class name – should be recorded
        builder.coerceClass("java.util.ArrayList", LinkedList.class);

        // invalid class name – should be ignored (no exception, no entry)
        builder.coerceClass("com.nonexistent.FooBar", String.class);

        // Act – build the ReadOptions instance
        ReadOptions options = builder.build();

        // Assert – the coercedTypes map contains the expected entry and nothing else
        assertNotNull("ReadOptions must not be null", options);
        Map<Class<?>, Class<?>> coerced = options.getCoercedTypes();

        // The map must contain the mapping from ArrayList to LinkedList
        assertThat("Coerced map should contain the expected entry",
                coerced, Matchers.hasEntry(ArrayList.class, LinkedList.class));

        // No other entries should be present (size should be exactly 1)
        assertEquals("Coerced map should contain only one entry", 1, coerced.size());
    }
}
