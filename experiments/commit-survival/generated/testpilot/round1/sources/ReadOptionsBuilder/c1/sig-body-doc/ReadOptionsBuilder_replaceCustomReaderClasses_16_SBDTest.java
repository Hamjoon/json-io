package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import java.util.HashMap;
import java.util.Map;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceCustomReaderClasses_16_SBDTest {

    @Test
    public void testReplaceCustomReaderClasses() {
        // first set of custom readers
        JsonReader.JsonClassReader reader1 = org.mockito.Mockito.mock(JsonReader.JsonClassReader.class);
        Map<Class<?>, JsonReader.JsonClassReader> firstMap = new HashMap<>();
        firstMap.put(String.class, reader1);

        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.replaceCustomReaderClasses(firstMap);
        ReadOptions optsAfterFirst = builder.build();

        // verify the first map was stored
        assertNotNull("Options should not be null", optsAfterFirst);
        assertEquals("Should contain exactly one custom reader after first replace",
                1, optsAfterFirst.customReaderClasses.size());
        assertTrue("String.class should be present after first replace",
                optsAfterFirst.customReaderClasses.containsKey(String.class));
        assertSame("The stored reader should be the one we supplied",
                reader1, optsAfterFirst.customReaderClasses.get(String.class));

        // second set of custom readers – should replace the first set
        JsonReader.JsonClassReader reader2 = org.mockito.Mockito.mock(JsonReader.JsonClassReader.class);
        Map<Class<?>, JsonReader.JsonClassReader> secondMap = new HashMap<>();
        secondMap.put(Integer.class, reader2);

        builder.replaceCustomReaderClasses(secondMap);
        ReadOptions optsAfterSecond = builder.build();

        // verify the second map replaced the first
        assertNotNull("Options should not be null after second replace", optsAfterSecond);
        assertEquals("Should contain exactly one custom reader after second replace",
                1, optsAfterSecond.customReaderClasses.size());
        assertFalse("String.class should no longer be present after second replace",
                optsAfterSecond.customReaderClasses.containsKey(String.class));
        assertTrue("Integer.class should be present after second replace",
                optsAfterSecond.customReaderClasses.containsKey(Integer.class));
        assertSame("The stored reader should be the second one we supplied",
                reader2, optsAfterSecond.customReaderClasses.get(Integer.class));
    }
}
