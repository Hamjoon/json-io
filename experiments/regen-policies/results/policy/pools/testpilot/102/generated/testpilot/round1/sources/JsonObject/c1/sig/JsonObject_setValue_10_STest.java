package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_setValue_10_STest {

    @Test
    public void testSetValue() {
        JsonObject jo = new JsonObject();

        // Initially the value should be null
        assertNull("Initial value should be null", jo.getValue());

        // Set a String value and verify
        String str = "hello world";
        jo.setValue(str);
        assertEquals("Value should be the string that was set", str, jo.getValue());

        // Replace with an Integer value and verify
        Integer num = 42;
        jo.setValue(num);
        assertEquals("Value should be the integer that was set", num, jo.getValue());

        // Replace with a complex object (e.g., an array) and verify
        int[] array = new int[] {1, 2, 3};
        jo.setValue(array);
        assertSame("Value should be the same array instance that was set", array, jo.getValue());

        // Finally set to null and verify
        jo.setValue(null);
        assertNull("Value should be null after setting null", jo.getValue());
    }
}
