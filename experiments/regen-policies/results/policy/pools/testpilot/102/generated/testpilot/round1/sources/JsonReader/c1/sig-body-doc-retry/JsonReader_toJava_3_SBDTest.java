package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class JsonReader_toJava_3_SBDTest {

    @Test
    public void testToJava() {
        // Create a JsonReader with default options
        JsonReader reader = new JsonReader(new ReadOptions());

        // -----------------------------------------------------------------
        // 1) Null root – should return null regardless of the requested type
        // -----------------------------------------------------------------
        assertNull("toJava should return null when root is null", reader.toJava(Object.class, null));

        // -----------------------------------------------------------------
        // 2) Primitive conversion – the method should convert the supplied
        //    value to the requested type when it is not a JsonObject or
        //    a root‑level array.
        // -----------------------------------------------------------------
        // Convert a Long to Integer
        Type intType = Integer.class;
        Object intResult = reader.toJava(intType, Long.valueOf(123L));
        assertTrue("Result should be an Integer", intResult instanceof Integer);
        assertEquals("Converted value should match", Integer.valueOf(123), intResult);

        // Convert a String to CharSequence (no conversion needed)
        Type charSeqType = CharSequence.class;
        Object charSeqResult = reader.toJava(charSeqType, "hello world");
        assertTrue("Result should be a String (which implements CharSequence)", charSeqResult instanceof String);
        assertEquals("String value should be unchanged", "hello world", charSeqResult);

        // Convert a Boolean to Boolean (identity)
        Type boolType = Boolean.class;
        Object boolResult = reader.toJava(boolType, Boolean.TRUE);
        assertTrue("Result should be a Boolean", boolResult instanceof Boolean);
        assertEquals("Boolean value should be unchanged", Boolean.TRUE, boolResult);

        // -----------------------------------------------------------------
        // 3) Root‑level array handling – supply a List as the root object.
        //    When the requested type is List.class the method should return
        //    the same List instance (the library treats List as a valid root
        //    array type). This exercises the “isRootArray” branch.
        // -----------------------------------------------------------------
        List<String> sourceList = new ArrayList<>();
        sourceList.add("a");
        sourceList.add("b");
        sourceList.add("c");

        Type listType = List.class;
        Object listResult = reader.toJava(listType, sourceList);
        // The library returns the same List instance for a root array when the
        // target type is compatible.
        assertSame("Root array should be returned unchanged for compatible type", sourceList, listResult);
    }
}
