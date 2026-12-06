package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JavaObjectBuilder;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class JsonIo_toJava_5_SBTest {

    @Test
    public void testToJava() throws Exception {
        // Arrange: create a simple JsonObject and default ReadOptions
        JsonObject json = new JsonObject();
        json.put("name", "John Doe");
        json.put("age", 30);

        ReadOptions options = new ReadOptions(); // use defaults

        // Act: invoke the static method under test
        JavaObjectBuilder builder = JsonIo.toJava(json, options);

        // Assert: the builder is not null and of the expected type
        assertNotNull("Builder should not be null", builder);
        assertEquals("Builder should be an instance of JavaObjectBuilder",
                JavaObjectBuilder.class, builder.getClass());

        // Use reflection to verify that the internal fields were set correctly
        Field jsonField = builder.getClass().getDeclaredField("jsonObject");
        jsonField.setAccessible(true);
        Object jsonFieldValue = jsonField.get(builder);
        assertSame("JsonObject stored in builder should be the same instance passed in", json, jsonFieldValue);

        Field optionsField = builder.getClass().getDeclaredField("readOptions");
        optionsField.setAccessible(true);
        Object optionsFieldValue = optionsField.get(builder);
        assertSame("ReadOptions stored in builder should be the same instance passed in", options, optionsFieldValue);
    }
}
