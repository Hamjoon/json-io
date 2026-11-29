package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JavaObjectBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class JsonIo_toJava_5_SBTest {

    @Test
    public void testToJava() throws Exception {
        // Arrange – create a simple JsonObject and default ReadOptions
        JsonObject json = new JsonObject();
        json.put("key", "value");
        ReadOptions readOptions = new ReadOptions(); // default options

        // Act – invoke the method under test
        JavaObjectBuilder builder = JsonIo.toJava(json, readOptions);

        // Assert – the builder is not null and is of the expected type
        assertNotNull("Builder should not be null", builder);
        assertTrue("Builder should be an instance of JavaObjectBuilder",
                builder instanceof JavaObjectBuilder);

        // Use reflection to verify that the builder holds the exact objects we passed in
        Field jsonField = JavaObjectBuilder.class.getDeclaredField("jsonObject");
        jsonField.setAccessible(true);
        Object jsonInBuilder = jsonField.get(builder);
        assertSame("JsonObject stored in builder must be the same instance passed in", json, jsonInBuilder);

        Field optionsField = JavaObjectBuilder.class.getDeclaredField("readOptions");
        optionsField.setAccessible(true);
        Object optionsInBuilder = optionsField.get(builder);
        assertSame("ReadOptions stored in builder must be the same instance passed in", readOptions, optionsInBuilder);
    }
}
