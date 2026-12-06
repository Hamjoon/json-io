package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Map;

/**
 * Tests for {@link WriteOptionsBuilder#addCustomWrittenClass(Class, JsonWriter.JsonClassWriter)}.
 */
public class WriteOptionsBuilder_addCustomWrittenClass_36_STest {

    // a simple dummy class used as the key for the custom writer map
    private static class Dummy {}

    @Test
    public void testAddCustomWrittenClass() {
        // arrange – create a custom writer that writes a fixed JSON fragment
        JsonWriter.JsonClassWriter customWriter = new JsonWriter.JsonClassWriter() {
            @Override
            public void write(Object obj, JsonWriter writer, WriteOptions options) {
                writer.write("{\"custom\":true}");
            }
        };

        // act – add the custom writer to a fresh builder and build the options
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.addCustomWrittenClass(Dummy.class, customWriter);
        WriteOptions options = builder.build();

        // assert – the builder should be returned for fluent usage
        assertSame("addCustomWrittenClass should return the same builder instance", builder, returned);

        // assert – the resulting WriteOptions must contain the custom writer entry
        // The custom writers map is exposed via the builder (WriteOptions does not expose it directly)
        Map<Class<?>, JsonWriter.JsonClassWriter> customMap = builder.getCustomWriters();
        assertNotNull("Custom writers map must not be null", customMap);
        assertThat("Custom writers map must contain the Dummy class", customMap, Matchers.hasKey(Dummy.class));
        assertSame("The stored writer must be the same instance that was added",
                customWriter, customMap.get(Dummy.class));
    }
}
