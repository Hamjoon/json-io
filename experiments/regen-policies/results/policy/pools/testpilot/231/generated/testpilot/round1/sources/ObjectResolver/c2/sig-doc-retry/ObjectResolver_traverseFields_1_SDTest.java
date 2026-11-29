package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class ObjectResolver_traverseFields_1_SDTest {

    /**
     * Verify that {@link ObjectResolver#traverseFields(JsonObject)} copies values from a
     * {@link JsonObject} into the fields of the target Java object, performing the necessary
     * type conversion (e.g., String → int).
     */
    @Test
    public void testTraverseFields() throws Exception {
        // ----- arrange -------------------------------------------------------
        // a simple POJO that will receive the values
        TestBean bean = new TestBean();

        // JsonObject that mimics the structure produced by JsonReader
        JsonObject json = new JsonObject();
        // tell the resolver which object it should populate
        json.setTarget(bean);
        // fields to be copied – note that the int field is supplied as a String
        json.put("intValue", "123");
        json.put("str", "hello world");

        // ----- act -----------------------------------------------------------
        // ObjectResolver now requires three collaborators; we can use their default
        // constructors for the purpose of this unit test.
        ReadOptions readOptions = new ReadOptions();
        ReferenceTracker referenceTracker = new ReferenceTracker();
        Converter converter = new Converter();

        ObjectResolver resolver = new ObjectResolver(readOptions, referenceTracker, converter);
        resolver.traverseFields(json);

        // ----- assert --------------------------------------------------------
        assertEquals(123, bean.intValue);
        assertEquals("hello world", bean.str);
    }

    // Simple bean used for the test – fields are public for easy reflection access
    public static class TestBean {
        public int intValue;
        public String str;
    }
}
