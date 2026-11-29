package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentReader_6_SDTest {

    // a simple dummy class used only for the test
    private static class Dummy {}

    @Test
    public void testAddPermanentReader() throws Exception {
        // create a mock JsonClassReader – we only need an instance, its behaviour is irrelevant for this test
        JsonReader.JsonClassReader<Object> mockReader = new JsonReader.JsonClassReader<Object>() {
            @Override
            public Object read(JsonReader reader, Object json) {
                return null;
            }
        };

        // invoke the static method under test
        ReadOptionsBuilder.addPermanentReader(Dummy.class, mockReader);

        // locate the private static map that holds the permanent readers
        Field mapField = null;
        for (Field f : ReadOptionsBuilder.class.getDeclaredFields()) {
            if (java.lang.reflect.Modifier.isStatic(f.getModifiers())
                    && Map.class.isAssignableFrom(f.getType())) {
                // the field is static and a Map – assume this is the one we need
                mapField = f;
                break;
            }
        }
        assertNotNull("Could not locate the static Map field inside ReadOptionsBuilder", mapField);
        mapField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.JsonClassReader<?>> permanentMap =
                (Map<Class<?>, JsonReader.JsonClassReader<?>>) mapField.get(null);

        // verify that the map now contains our entry
        assertTrue("Permanent readers map should contain the Dummy class key", permanentMap.containsKey(Dummy.class));
        assertSame("The stored reader must be the same instance that was added",
                mockReader, permanentMap.get(Dummy.class));
    }
}
