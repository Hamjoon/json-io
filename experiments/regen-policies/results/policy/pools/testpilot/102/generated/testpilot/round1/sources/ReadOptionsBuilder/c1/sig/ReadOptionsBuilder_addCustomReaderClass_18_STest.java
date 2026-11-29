package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.util.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addCustomReaderClass_18_STest {

    // Simple POJO used for the test
    public static class MyClass {
        public int value;

        public MyClass() { }

        public MyClass(int value) {
            this.value = value;
        }
    }

    @Test
    public void testAddCustomReaderClass() {
        // JSON that would normally be deserialized into MyClass with value = 123
        String json = "{\"@type\":\"" + MyClass.class.getName() + "\",\"value\":123}";

        // Custom reader that ignores the JSON content and always returns a MyClass with value = 999
        JsonReader.JsonClassReader customReader = new JsonReader.JsonClassReader() {
            @Override
            public Object read(JsonReader reader, JsonObject jsonObject, Class<?> clazz) {
                return new MyClass(999);
            }
        };

        // Build the ReadOptions with the custom reader registered
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addCustomReaderClass(MyClass.class, customReader);

        // Verify the builder returns itself (fluent API)
        assertSame("addCustomReaderClass should return the same builder instance",
                builder, builder.addCustomReaderClass(MyClass.class, customReader));

        // Perform the read using the custom options
        Object result = JsonReader.read(json, builder.build());

        // Verify that the custom reader was used
        assertTrue("Result should be an instance of MyClass", result instanceof MyClass);
        MyClass myResult = (MyClass) result;
        assertEquals("Custom reader should set value to 999", 999, myResult.value);
    }
}
