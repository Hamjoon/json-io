package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceCustomReaderClasses_17_SBDTest {

    @Test
    public void testReplaceCustomReaderClasses() {
        // First set of custom readers
        JsonReader.JsonClassReader reader1 = Mockito.mock(JsonReader.JsonClassReader.class);
        Map<Class<?>, JsonReader.JsonClassReader> firstMap = new HashMap<>();
        firstMap.put(String.class, reader1);

        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.replaceCustomReaderClasses(firstMap);
        ReadOptions optsAfterFirst = builder.build();

        // Verify that the first map was stored correctly
        assertNotNull("Options should not be null", optsAfterFirst);
        Map<Class<?>, JsonReader.JsonClassReader> firstCustomReaders = optsAfterFirst.getCustomReaderClasses();
        assertEquals("Should contain exactly one custom reader after first replace",
                1, firstCustomReaders.size());
        assertTrue("Should contain String.class as key",
                firstCustomReaders.containsKey(String.class));
        assertSame("The stored reader should be the one we supplied",
                reader1, firstCustomReaders.get(String.class));

        // Second set of custom readers – should replace the first set
        JsonReader.JsonClassReader reader2 = Mockito.mock(JsonReader.JsonClassReader.class);
        Map<Class<?>, JsonReader.JsonClassReader> secondMap = new HashMap<>();
        secondMap.put(Integer.class, reader2);

        builder.replaceCustomReaderClasses(secondMap);
        ReadOptions optsAfterSecond = builder.build();

        // Verify that the previous entries were cleared and only the second map remains
        assertNotNull("Options should not be null after second replace", optsAfterSecond);
        Map<Class<?>, JsonReader.JsonClassReader> secondCustomReaders = optsAfterSecond.getCustomReaderClasses();
        assertEquals("Should contain exactly one custom reader after second replace",
                1, secondCustomReaders.size());
        assertFalse("Should no longer contain String.class as key",
                secondCustomReaders.containsKey(String.class));
        assertTrue("Should contain Integer.class as key",
                secondCustomReaders.containsKey(Integer.class));
        assertSame("The stored reader should be the second one we supplied",
                reader2, secondCustomReaders.get(Integer.class));
    }
}
