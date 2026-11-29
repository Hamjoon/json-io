package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.JsonWriterSettings;
import org.junit.Test;

import java.io.StringWriter;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonWriter_getObjsReferenced_3_SBTest {

    // Simple POJO used for the test
    public static class SimpleBean {
        public String value;
        public SimpleBean ref;
    }

    @Test
    public void testGetObjsReferenced() {
        // Create two objects that reference each other (circular reference)
        SimpleBean bean1 = new SimpleBean();
        bean1.value = "first";

        SimpleBean bean2 = new SimpleBean();
        bean2.value = "second";

        bean1.ref = bean2;
        bean2.ref = bean1;   // creates a cycle

        // Serialize the object graph using JsonWriter
        StringWriter out = new StringWriter();
        JsonWriterSettings settings = new JsonWriterSettings(); // default settings
        JsonWriter writer = new JsonWriter(bean1, out, settings);

        // Retrieve the map of objects that were referenced during serialization
        Map<Object, Long> objsReferenced = writer.getObjsReferenced();

        // Verify that both objects are present in the map
        assertNotNull("The objsReferenced map should not be null", objsReferenced);
        assertEquals("Exactly two distinct objects should be referenced", 2, objsReferenced.size());
        assertTrue("bean1 should be present in the referenced map", objsReferenced.containsKey(bean1));
        assertTrue("bean2 should be present in the referenced map", objsReferenced.containsKey(bean2));

        // Verify that each entry has a non‑null Long identifier
        Long id1 = objsReferenced.get(bean1);
        Long id2 = objsReferenced.get(bean2);
        assertNotNull("Reference id for bean1 should not be null", id1);
        assertNotNull("Reference id for bean2 should not be null", id2);
        // The ids should be distinct
        assertNotEquals("Reference ids for the two beans should be different", id1, id2);
    }
}
