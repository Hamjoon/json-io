package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.JsonWriter;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_setCustomWrittenClasses_34_SBDTest {

    @Test
    public void testSetCustomWrittenClasses() {
        // Create a builder instance
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // First custom writer map – writes a String
        Map<Class<?>, JsonWriter.JsonClassWriter> firstMap = new HashMap<>();
        JsonWriter.JsonClassWriter stringWriter = (obj, jsonWriter, options) ->
                jsonWriter.writeString((String) obj);
        firstMap.put(String.class, stringWriter);

        // Apply the first map
        builder.setCustomWrittenClasses(firstMap);

        // Verify that the builder now contains exactly the String writer
        assertEquals("Builder should contain one custom writer after first set", 1,
                builder.getOptions().customWrittenClasses.size());
        assertSame("The stored writer for String should be the one we supplied",
                stringWriter, builder.getOptions().customWrittenClasses.get(String.class));

        // Second custom writer map – writes an Integer
        Map<Class<?>, JsonWriter.JsonClassWriter> secondMap = new HashMap<>();
        JsonWriter.JsonClassWriter intWriter = (obj, jsonWriter, options) ->
                jsonWriter.writeNumber(((Number) obj).intValue());
        secondMap.put(Integer.class, intWriter);

        // Apply the second map, which should replace the first
        builder.setCustomWrittenClasses(secondMap);

        // Verify that the previous writer has been cleared and only the Integer writer remains
        assertEquals("Builder should contain one custom writer after second set", 1,
                builder.getOptions().customWrittenClasses.size());
        assertNull("String writer should have been removed after second set",
                builder.getOptions().customWrittenClasses.get(String.class));
        assertSame("The stored writer for Integer should be the one we supplied",
                intWriter, builder.getOptions().customWrittenClasses.get(Integer.class));
    }
}
