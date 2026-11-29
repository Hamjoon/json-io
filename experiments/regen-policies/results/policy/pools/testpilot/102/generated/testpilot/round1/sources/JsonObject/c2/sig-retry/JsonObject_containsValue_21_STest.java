package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_containsValue_21_STest {

    @Test
    public void testContainsValue() {
        // Arrange – create a JsonObject with a variety of values
        JsonObject obj = new JsonObject();
        obj.put("int", 42);
        obj.put("str", "hello");
        obj.put("nullVal", null);

        JsonObject inner = new JsonObject();
        inner.put("innerKey", "innerValue");
        obj.put("nested", inner);

        // Act & Assert – positive cases
        assertTrue("Should contain the integer value 42", obj.containsValue(42));
        assertTrue("Should contain the string value \"hello\"", obj.containsValue("hello"));
        assertTrue("Should contain a null value", obj.containsValue(null));
        assertTrue("Should contain the nested JsonObject instance", obj.containsValue(inner));

        // Act & Assert – negative cases
        assertFalse("Should not contain the integer value 100", obj.containsValue(100));
        assertFalse("Should not contain the string value \"world\"", obj.containsValue("world"));

        // A different JsonObject with the same content is considered equal by JsonObject's
        // implementation of equals (it performs a deep comparison). Therefore containsValue
        // should return true for anotherInner.
        JsonObject anotherInner = new JsonObject();
        anotherInner.put("innerKey", "innerValue");
        assertTrue("Should consider a different JsonObject instance with identical content equal", 
                   obj.containsValue(anotherInner));
    }
}
