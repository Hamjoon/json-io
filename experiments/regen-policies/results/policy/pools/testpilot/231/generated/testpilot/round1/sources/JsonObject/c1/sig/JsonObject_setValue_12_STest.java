package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link JsonObject#setValue(Object)}.
 */
public class JsonObject_setValue_12_STest {

    @Test
    public void testSetValue() {
        // Create a fresh JsonObject instance
        JsonObject jsonObject = new JsonObject();

        // 1. Set a simple String value and verify retrieval
        String stringValue = "Hello, World!";
        jsonObject.setValue(stringValue);
        assertEquals("The value should be the string that was set", stringValue, jsonObject.getValue());

        // 2. Overwrite with an Integer value and verify retrieval
        Integer intValue = 42;
        jsonObject.setValue(intValue);
        assertEquals("The value should be the integer that was set", intValue, jsonObject.getValue());

        // 3. Set a mutable List and verify that the same reference is stored
        List<String> listValue = new ArrayList<>();
        listValue.add("first");
        listValue.add("second");
        jsonObject.setValue(listValue);
        assertSame("The stored value should be the exact same List instance", listValue, jsonObject.getValue());

        // Mutate the list after setting it to ensure the JsonObject reflects the change (since it stores the reference)
        listValue.add("third");
        @SuppressWarnings("unchecked")
        List<String> retrievedList = (List<String>) jsonObject.getValue();
        assertEquals("The list inside JsonObject should reflect external mutations", 3, retrievedList.size());
        assertEquals("third", retrievedList.get(2));

        // 4. Set a null value and verify that getValue returns null
        jsonObject.setValue(null);
        assertNull("The value should be null after setting null", jsonObject.getValue());
    }
}
