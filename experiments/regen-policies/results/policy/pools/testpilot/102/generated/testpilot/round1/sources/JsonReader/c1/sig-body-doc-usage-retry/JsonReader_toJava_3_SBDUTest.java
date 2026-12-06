package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Type;

import static org.junit.Assert.*;

public class JsonReader_toJava_3_SBDUTest {

    @Test
    public void testToJava() {
        // Create a JsonReader with default ReadOptions (no custom configuration)
        JsonReader reader = new JsonReader(new ReadOptions());

        // -----------------------------------------------------------------
        // 1) Primitive conversion – a String that should be converted to an
        //    Integer because the requested root type is Integer.class.
        // -----------------------------------------------------------------
        Type intType = Integer.class;
        Object stringRoot = "12345";
        Object intResult = reader.toJava(intType, stringRoot);
        assertTrue("Result should be an Integer", intResult instanceof Integer);
        assertEquals(Integer.valueOf(12345), intResult);

        // -----------------------------------------------------------------
        // 2) Primitive conversion – a Number that should be converted to a
        //    String because the requested root type is String.class.
        // -----------------------------------------------------------------
        Type stringType = String.class;
        Object numberRoot = 9876;               // an Integer instance
        Object stringResult = reader.toJava(stringType, numberRoot);
        assertTrue("Result should be a String", stringResult instanceof String);
        assertEquals("9876", stringResult);
    }
}
