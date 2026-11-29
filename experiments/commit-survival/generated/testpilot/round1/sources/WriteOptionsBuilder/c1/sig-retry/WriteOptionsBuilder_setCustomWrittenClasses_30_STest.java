package com.cedarsoftware.io;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonWriter;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_setCustomWrittenClasses_30_STest {

    @Test
    public void testSetCustomWrittenClasses() throws Exception {
        // ----- arrange -------------------------------------------------------
        // create a dummy JsonClassWriter implementation (no‑op)
        JsonWriter.JsonClassWriter dummyWriter = new JsonWriter.JsonClassWriter() {
            // JsonClassWriter in the current library version has no abstract methods,
            // so an empty anonymous class is sufficient.
        };

        // map containing a single entry
        Map<Class<?>, JsonWriter.JsonClassWriter> customMap = new HashMap<>();
        customMap.put(String.class, dummyWriter);

        // builder instance
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // ----- act -----------------------------------------------------------
        // set the custom map and build the WriteOptions
        WriteOptionsBuilder returnedBuilder = builder.setCustomWrittenClasses(customMap);
        WriteOptions options = builder.build();

        // ----- assert ---------------------------------------------------------
        // the builder should be returned for chaining
        assertSame("setCustomWrittenClasses should return the same builder instance",
                builder, returnedBuilder);

        // options must not be null
        assertNotNull("WriteOptions should not be null", options);

        // retrieve the internal customWrittenClasses field via reflection
        java.lang.reflect.Field field = options.getClass().getDeclaredField("customWrittenClasses");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> resultMap =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) field.get(options);

        // the map stored inside WriteOptions must be the same instance we supplied
        assertSame("The custom map should be the same instance as provided",
                customMap, resultMap);

        // sanity checks on the map contents
        assertEquals("Map should contain exactly one entry", 1, resultMap.size());
        assertSame("The writer for String.class should be the dummy writer",
                dummyWriter, resultMap.get(String.class));
    }
}
