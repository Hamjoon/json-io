package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonWriter;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link WriteOptionsBuilder#setCustomWrittenClasses(java.util.Map)}.
 */
public class WriteOptionsBuilder_setCustomWrittenClasses_32_SDTest {

    @Test
    public void testSetCustomWrittenClasses() {
        // ---- First map -------------------------------------------------------
        Map<Class<?>, JsonWriter.JsonClassWriter> firstMap = new HashMap<>();
        JsonWriter.JsonClassWriter firstWriter = new JsonWriter.JsonClassWriter() {
            @Override
            public void write(Object obj, JsonWriter jsonWriter, WriteOptions options) {
                jsonWriter.writeString("first");
            }
        };
        firstMap.put(Integer.class, firstWriter);

        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.setCustomWrittenClasses(firstMap);
        WriteOptions optsAfterFirst = builder.build();

        // Verify that the builder stored exactly the map we supplied
        assertThat(optsAfterFirst.getCustomClassWriters(), Matchers.sameInstance(firstMap));
        assertThat(optsAfterFirst.getCustomClassWriters().size(), Matchers.is(1));
        assertThat(optsAfterFirst.getCustomClassWriters().get(Integer.class), Matchers.sameInstance(firstWriter));

        // ---- Second map (should replace the first) -------------------------
        Map<Class<?>, JsonWriter.JsonClassWriter> secondMap = new HashMap<>();
        JsonWriter.JsonClassWriter secondWriter = new JsonWriter.JsonClassWriter() {
            @Override
            public void write(Object obj, JsonWriter jsonWriter, WriteOptions options) {
                jsonWriter.writeString("second");
            }
        };
        secondMap.put(String.class, secondWriter);

        // Call the method a second time – it must replace the previous map
        builder.setCustomWrittenClasses(secondMap);
        WriteOptions optsAfterSecond = builder.build();

        // Verify that the new map is now the one used
        assertThat(optsAfterSecond.getCustomClassWriters(), Matchers.sameInstance(secondMap));
        assertThat(optsAfterSecond.getCustomClassWriters().size(), Matchers.is(1));
        assertNull(optsAfterSecond.getCustomClassWriters().get(Integer.class));
        assertThat(optsAfterSecond.getCustomClassWriters().get(String.class), Matchers.sameInstance(secondWriter));
    }
}
