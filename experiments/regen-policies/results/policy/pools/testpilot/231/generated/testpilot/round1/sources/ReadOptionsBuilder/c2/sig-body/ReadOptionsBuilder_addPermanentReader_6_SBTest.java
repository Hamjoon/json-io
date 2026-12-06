package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentReader_6_SBTest {

    // a simple dummy class used only for testing
    private static class Dummy {}

    @Test
    public void testAddPermanentReader() throws Exception {
        // create two mock readers
        JsonReader.JsonClassReader firstReader = Mockito.mock(JsonReader.JsonClassReader.class);
        JsonReader.JsonClassReader secondReader = Mockito.mock(JsonReader.JsonClassReader.class);

        // add the first reader for Dummy.class
        ReadOptionsBuilder.addPermanentReader(Dummy.class, firstReader);

        // obtain the private static BASE_READERS map via reflection
        Field baseReadersField = ReadOptionsBuilder.class.getDeclaredField("BASE_READERS");
        baseReadersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.JsonClassReader> baseReaders =
                (Map<Class<?>, JsonReader.JsonClassReader>) baseReadersField.get(null);

        // verify that the map contains the entry we just added
        assertTrue("BASE_READERS should contain Dummy.class after first add", baseReaders.containsKey(Dummy.class));
        assertSame("The stored reader should be the first mock", firstReader, baseReaders.get(Dummy.class));

        // add a second reader for the same class – it should replace the previous one
        ReadOptionsBuilder.addPermanentReader(Dummy.class, secondReader);
        assertSame("The stored reader should be replaced by the second mock", secondReader, baseReaders.get(Dummy.class));
    }
}
