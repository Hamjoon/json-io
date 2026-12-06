package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Type;

import static org.junit.Assert.*;

public class JsonReader_toJava_3_SBDTest {

    @Test
    public void testToJava_returnsNullWhenRootIsNull() throws Exception {
        // JsonReader does not have a no‑arg constructor; use the constructor that accepts ReadOptions.
        JsonReader reader = new JsonReader(new ReadOptions());

        // Any reference type works as the target type.
        Type targetType = String.class;
        Object result = reader.toJava(targetType, null);

        // The method should return null when the supplied root object is null.
        assertNull("toJava should return null when the supplied root object is null", result);
    }
}
