package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentReader_6_SBTest {

    // a simple dummy class used as a key for the permanent reader map
    private static class Dummy {}

    @Test
    public void testAddPermanentReader() throws Exception {
        // arrange – create a mock JsonClassReader
        JsonReader.JsonClassReader mockReader = Mockito.mock(JsonReader.JsonClassReader.class);

        // act – add the permanent reader for the Dummy class
        ReadOptionsBuilder.addPermanentReader(Dummy.class, mockReader);

        // assert – verify that the internal map now contains the entry
        Field baseReadersField = ReadOptionsBuilder.class.getDeclaredField("BASE_READERS");
        baseReadersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.JsonClassReader> baseReaders =
                (Map<Class<?>, JsonReader.JsonClassReader>) baseReadersField.get(null);

        assertTrue("BASE_READERS should contain the Dummy class key", baseReaders.containsKey(Dummy.class));
        assertSame("The stored reader should be the mock we added", mockReader, baseReaders.get(Dummy.class));

        // clean‑up – remove the entry so other tests are not affected
        baseReaders.remove(Dummy.class);
    }
}
