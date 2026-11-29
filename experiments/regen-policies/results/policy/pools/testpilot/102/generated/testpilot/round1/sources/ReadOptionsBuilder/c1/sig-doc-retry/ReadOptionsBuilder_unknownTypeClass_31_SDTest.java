package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_unknownTypeClass_31_SDTest {

    @Test
    public void testUnknownTypeClass() {
        // JSON that references a class that cannot be instantiated (abstract class)
        String json = "{\"@type\":\"java.util.AbstractList\"}";

        // 1. Without configuring unknownTypeClass the library should throw JsonIoException
        try {
            // Use the overload that accepts a ReadOptions instance with default settings
            JsonIo.readObject(json, new ReadOptionsBuilder().build());
            fail("Expected JsonIoException because the type cannot be instantiated");
        } catch (JsonIoException ignored) {
            // expected path
        }

        // 2. Configure unknownTypeClass to LinkedHashMap and verify that the JSON is read
        //    into an instance of that class instead of throwing an exception.
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .unknownTypeClass(LinkedHashMap.class);

        ReadOptions options = builder.build();

        Object result = JsonIo.readObject(json, options);

        assertTrue("Result should be an instance of LinkedHashMap", result instanceof LinkedHashMap);
        // The map should be empty because the JSON contains no fields other than @type
        assertTrue("The resulting map should be empty", ((Map<?, ?>) result).isEmpty());
    }
}
