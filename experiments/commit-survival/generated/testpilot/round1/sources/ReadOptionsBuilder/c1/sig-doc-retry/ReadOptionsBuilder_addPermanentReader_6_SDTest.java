package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.lang.reflect.Field;

/**
 * Tests the {@code ReadOptionsBuilder.addPermanentReader(Class<?>, JsonReader.JsonClassReader)} method.
 */
public class ReadOptionsBuilder_addPermanentReader_6_SDTest {

    @Test
    public void testAddPermanentReader() throws Exception {
        // ----- arrange -------------------------------------------------------
        // a simple POJO that we will associate with a custom reader
        class Dummy {
            public int value;
        }

        // custom JsonClassReader that always creates a Dummy with value = 99
        JsonReader.JsonClassReader customReader = new JsonReader.JsonClassReader() {
            @Override
            public Object read(JsonReader jsonReader,
                               Map<String, Object> jsonObject,
                               Class<?> targetClass) {
                Dummy d = new Dummy();
                d.value = 99;
                return d;
            }
        };

        // register the permanent reader
        ReadOptionsBuilder.addPermanentReader(Dummy.class, customReader);

        // JSON that references the Dummy class via the @type hint
        String json = "{\"@type\":\"" + Dummy.class.getName() + "\",\"value\":1}";

        // ----- act -----------------------------------------------------------
        // JsonReader does not have a static jsonToJava method in the current version;
        // use an instance to read the JSON.
        Object result = new JsonReader().read(json);

        // ----- assert --------------------------------------------------------
        assertTrue("Result should be an instance of Dummy", result instanceof Dummy);
        assertEquals("Custom reader should set value to 99", 99, ((Dummy) result).value);

        // ----- cleanup -------------------------------------------------------
        // Remove the permanent reader to avoid side‑effects for other tests
        Field field = ReadOptionsBuilder.class.getDeclaredField("PERMANENT_READERS");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.JsonClassReader> map =
                (Map<Class<?>, JsonReader.JsonClassReader>) field.get(null);
        map.remove(Dummy.class);
    }
}
