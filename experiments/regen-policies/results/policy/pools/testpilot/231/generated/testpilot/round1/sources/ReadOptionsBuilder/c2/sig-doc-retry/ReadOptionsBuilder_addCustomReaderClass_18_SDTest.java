package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addCustomReaderClass_18_SDTest {

    // simple POJO used for the custom‑reader test
    public static class MyClass {
        private String value;

        public MyClass() { }

        public MyClass(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }
    }

    @Test
    public void testAddCustomReaderClass() {
        // flag that will be set by the custom reader when it is invoked
        AtomicBoolean readerInvoked = new AtomicBoolean(false);

        // custom reader that records its invocation and returns a MyClass instance with a known value
        JsonReader.JsonClassReader customReader = new JsonReader.JsonClassReader() {
            @Override
            public Object read(JsonReader reader, JsonObject jsonObject, Object target) {
                readerInvoked.set(true);
                // we ignore the incoming jsonObject and simply return a new instance
                return new MyClass("custom");
            }
        };

        // build the ReadOptions with the custom reader registered for MyClass
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.addCustomReaderClass(MyClass.class, customReader);
        ReadOptions options = builder.build();

        // JSON that refers to MyClass via the @type marker
        String json = "{\"@type\":\"" + MyClass.class.getName() + "\"}";

        // deserialize using the options that contain the custom reader
        JsonReader jsonReader = new JsonReader(options);
        Object result = jsonReader.read(json);

        // verify that the custom reader was actually called
        assertTrue("Custom reader should have been invoked", readerInvoked.get());

        // verify that the returned object is the one produced by the custom reader
        assertTrue("Result should be an instance of MyClass", result instanceof MyClass);
        MyClass myResult = (MyClass) result;
        assertEquals("custom", myResult.getValue());
    }
}
