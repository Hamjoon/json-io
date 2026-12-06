package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonReader_toJava_3_SBTest {

    @Test
    public void testToJavaNullRoot() {
        // JsonReader can be instantiated with a null ReadOptions instance; the constructor
        // accepts a ReadOptions object (which may contain a null JSON source) and will
        // not attempt to parse it until a read operation is performed. Passing null is
        // therefore safe for this test, which only exercises the early‑return path of toJava().
        JsonReader reader = new JsonReader((ReadOptions) null);

        // When the root object supplied to toJava is null, the method should
        // immediately return null regardless of the requested target type.
        Object result = reader.toJava(String.class, null);

        assertNull("toJava should return null when the root argument is null", result);
    }
}
