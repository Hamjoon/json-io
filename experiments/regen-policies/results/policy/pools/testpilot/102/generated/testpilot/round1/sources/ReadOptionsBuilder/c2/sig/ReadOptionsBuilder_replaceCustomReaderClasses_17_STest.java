package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceCustomReaderClasses_17_STest {

    @Test
    public void testReplaceCustomReaderClasses() {
        // create a builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // first custom reader map
        Map<Class<?>, JsonReader.JsonClassReader> firstMap = new HashMap<>();
        JsonReader.JsonClassReader reader1 = Mockito.mock(JsonReader.JsonClassReader.class);
        firstMap.put(Integer.class, reader1);

        // replaceCustomReaderClasses should return the same builder (fluent API)
        ReadOptionsBuilder returnedBuilder = builder.replaceCustomReaderClasses(firstMap);
        assertSame("replaceCustomReaderClasses must return the same builder instance", builder, returnedBuilder);

        // build options and verify the map was stored
        ReadOptions opts1 = builder.build();
        assertNotNull("ReadOptions must not be null", opts1);
        assertEquals("Custom reader map should contain exactly one entry", 1, opts1.getCustomReaderClasses().size());
        assertSame("The stored reader must be the one supplied", reader1, opts1.getCustomReaderClasses().get(Integer.class));

        // second custom reader map – should replace the first one entirely
        Map<Class<?>, JsonReader.JsonClassReader> secondMap = new HashMap<>();
        JsonReader.JsonClassReader reader2 = Mockito.mock(JsonReader.JsonClassReader.class);
        secondMap.put(String.class, reader2);

        builder.replaceCustomReaderClasses(secondMap);
        ReadOptions opts2 = builder.build();

        // verify replacement
        assertEquals("After replacement the map should contain exactly one entry", 1, opts2.getCustomReaderClasses().size());
        assertNull("Old entry must be removed after replacement", opts2.getCustomReaderClasses().get(Integer.class));
        assertSame("New entry must be present after replacement", reader2, opts2.getCustomReaderClasses().get(String.class));
    }
}
