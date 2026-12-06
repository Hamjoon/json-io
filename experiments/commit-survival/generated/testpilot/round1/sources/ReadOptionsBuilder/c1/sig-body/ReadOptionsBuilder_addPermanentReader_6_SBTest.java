package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentReader_6_SBTest {

    // a simple dummy class used as a key in the permanent readers map
    private static class Dummy {}

    @Test
    public void testAddPermanentReader() throws Exception {
        // obtain the private static BASE_READERS map via reflection
        Field baseReadersField = ReadOptionsBuilder.class.getDeclaredField("BASE_READERS");
        baseReadersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.JsonClassReader> baseReaders =
                (Map<Class<?>, JsonReader.JsonClassReader>) baseReadersField.get(null);

        // make sure the map does not already contain our dummy entry
        assertFalse("Map should not contain Dummy before test", baseReaders.containsKey(Dummy.class));

        // create a mock JsonClassReader
        JsonReader.JsonClassReader mockReader = Mockito.mock(JsonReader.JsonClassReader.class);

        // invoke the method under test
        ReadOptionsBuilder.addPermanentReader(Dummy.class, mockReader);

        // verify that the map now contains the entry we added
        assertTrue("Map should contain Dummy after addPermanentReader", baseReaders.containsKey(Dummy.class));
        assertSame("The stored reader should be the same instance that was added",
                mockReader, baseReaders.get(Dummy.class));

        // clean up: remove the entry so other tests are not affected
        baseReaders.remove(Dummy.class);
    }
}
