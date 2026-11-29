package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonWriter;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_setCustomWrittenClasses_34_SBDTest {

    @Test
    public void testSetCustomWrittenClasses() {
        // create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        /* -------------------------------------------------
         * First custom writer map – writes a String
         * ------------------------------------------------- */
        Map<Class<?>, JsonWriter.JsonClassWriter<?>> firstMap = new HashMap<>();

        JsonWriter.JsonClassWriter<String> stringWriter = new JsonWriter.JsonClassWriter<String>() {
            @Override
            public void writeJson(String obj, JsonWriter jsonWriter, WriteOptions options) {
                jsonWriter.writeString(obj);
            }
        };
        firstMap.put(String.class, stringWriter);

        // apply the first map
        builder.setCustomWrittenClasses(firstMap);

        // obtain the built options and verify contents
        WriteOptions optsAfterFirst = builder.build();
        assertEquals("Builder should contain one custom writer after first set", 1,
                optsAfterFirst.customWrittenClasses.size());
        assertSame("The stored writer for String should be the one we supplied",
                stringWriter, optsAfterFirst.customWrittenClasses.get(String.class));

        /* -------------------------------------------------
         * Second custom writer map – writes an Integer
         * ------------------------------------------------- */
        Map<Class<?>, JsonWriter.JsonClassWriter<?>> secondMap = new HashMap<>();

        JsonWriter.JsonClassWriter<Integer> intWriter = new JsonWriter.JsonClassWriter<Integer>() {
            @Override
            public void writeJson(Integer obj, JsonWriter jsonWriter, WriteOptions options) {
                jsonWriter.writeNumber(obj.intValue());
            }
        };
        secondMap.put(Integer.class, intWriter);

        // apply the second map – this should replace the first
        builder.setCustomWrittenClasses(secondMap);

        // obtain the built options again and verify that only the Integer writer remains
        WriteOptions optsAfterSecond = builder.build();
        assertEquals("Builder should contain one custom writer after second set", 1,
                optsAfterSecond.customWrittenClasses.size());
        assertNull("String writer should have been removed after second set",
                optsAfterSecond.customWrittenClasses.get(String.class));
        assertSame("The stored writer for Integer should be the one we supplied",
                intWriter, optsAfterSecond.customWrittenClasses.get(Integer.class));
    }
}
