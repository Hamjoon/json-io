package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Type;

import static org.junit.Assert.*;

public class JsonReader_toJava_3_SBDTest {

    @Test
    public void testToJava_returnsNullWhenRootIsNull() throws Exception {
        // Arrange: create a JsonReader instance using a constructor that does not require an InputStream
        JsonReader reader = new JsonReader(new ReadOptions());

        // Act: invoke toJava with a non‑null target type but a null root object
        Type targetType = String.class; // any reference type works
        Object result = reader.toJava(targetType, null);

        // Assert: the method should return null for a null root, regardless of the target type
        assertNull("toJava should return null when the supplied root object is null", result);
    }
}
