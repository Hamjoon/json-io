package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link ReadOptionsBuilder#addPermanentCoercedType(Class, Class)}.
 */
public class ReadOptionsBuilder_addPermanentCoercedType_3_STest {

    /** Simple source class used for the coercion mapping. */
    public static class SourceClass { }

    /** Simple destination class used for the coercion mapping. */
    public static class DestinationClass { }

    @Test
    public void testAddPermanentCoercedType() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: add a permanent coercion from SourceClass to DestinationClass
        builder.addPermanentCoercedType(SourceClass.class, DestinationClass.class);
        ReadOptions options = builder.build();

        // Assert: the built ReadOptions must contain the mapping we added
        Map<Class<?>, Class<?>> map = options.getPermanentCoercedTypes();
        assertNotNull("Permanent coerced types map should not be null", map);
        assertTrue("Map should contain the source class as a key", map.containsKey(SourceClass.class));
        assertEquals("The destination class should be the one we registered",
                DestinationClass.class, map.get(SourceClass.class));
    }
}
