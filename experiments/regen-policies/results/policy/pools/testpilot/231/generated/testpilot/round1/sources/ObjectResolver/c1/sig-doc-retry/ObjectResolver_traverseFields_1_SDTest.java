package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.util.io.ReadOptions;          // <-- added import
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ObjectResolver_traverseFields_1_SDTest {

    // Simple POJO used for the test
    public static class TestBean {
        public int count;          // primitive int
        public String name;        // reference type
        private boolean flag;      // private field

        public boolean isFlag() {
            return flag;
        }
    }

    @Test
    public void testTraverseFields() throws Exception {
        // ------------------------------------------------------------
        // 1. Prepare the target Java object that will receive the values
        // ------------------------------------------------------------
        TestBean bean = new TestBean();

        // ------------------------------------------------------------
        // 2. Build a JsonObject that mimics the structure produced by
        //    json‑io during deserialization.  The "$id" entry is the
        //    reference identifier that ObjectResolver uses to locate the
        //    target instance.
        // ------------------------------------------------------------
        JsonObject json = new JsonObject();
        json.put("$id", 1);               // identifier used by the resolver
        json.put("count", 10.0);          // JSON numbers are Double by default
        json.put("name", "test-value");   // simple String
        json.put("flag", true);           // boolean

        // ------------------------------------------------------------
        // 3. Initialise an ObjectResolver with the internal maps that it
        //    expects.  The resolver keeps three maps:
        //      - referenceMap : id -> actual Java object
        //      - jsonObjectMap: id -> JsonObject being processed
        //      - pending      : id -> placeholder (not used here)
        // ------------------------------------------------------------
        Map<Integer, Object> referenceMap = new HashMap<>();
        Map<Integer, JsonObject> jsonObjectMap = new HashMap<>();
        Map<Integer, Object> pending = new HashMap<>();

        referenceMap.put(1, bean);
        jsonObjectMap.put(1, json);

        // The constructor now requires a ReadOptions instance as the first argument.
        ReadOptions readOptions = new ReadOptions();   // default options
        ObjectResolver resolver = new ObjectResolver(readOptions, referenceMap, jsonObjectMap, pending);

        // ------------------------------------------------------------
        // 4. Invoke the method under test.
        // ------------------------------------------------------------
        resolver.traverseFields(json);

        // ------------------------------------------------------------
        // 5. Verify that the fields on the bean have been populated
        //    correctly, including conversion from Double to int.
        // ------------------------------------------------------------
        assertEquals("Primitive int field should be converted from Double", 10, bean.count);
        assertEquals("String field should be set directly", "test-value", bean.name);

        // The private field 'flag' is set via reflection inside the resolver.
        // Use reflection to read its value for verification.
        Field flagField = TestBean.class.getDeclaredField("flag");
        flagField.setAccessible(true);
        boolean flagValue = (boolean) flagField.get(bean);
        assertTrue("Private boolean field should be set to true", flagValue);
    }
}
