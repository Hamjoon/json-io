package com.cedarsoftware.io;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonWriter_getObjVisited_2_STest {

    // Simple bean used for serialization
    public static class SimpleBean {
        private String name;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }

    // Subclass that makes the protected getObjVisited() method public for testing
    private static class TestableJsonWriter extends JsonWriter {
        public TestableJsonWriter() {
            // JsonWriter expects an OutputStream; use a ByteArrayOutputStream for the test
            super(new ByteArrayOutputStream());
        }

        public Map<Object, Long> exposeGetObjVisited() {
            return super.getObjVisited();
        }
    }

    @Test
    public void testGetObjVisited() throws Exception {
        // Create writer and verify the visited map is initially empty
        TestableJsonWriter writer = new TestableJsonWriter();
        Map<Object, Long> visitedBefore = writer.exposeGetObjVisited();
        assertNotNull("Visited map should not be null", visitedBefore);
        assertTrue("Visited map should be empty before any write", visitedBefore.isEmpty());

        // Serialize a simple object – this should cause the writer to record the object in the visited map
        SimpleBean bean = new SimpleBean();
        bean.setName("test");
        writer.write(bean);   // JsonWriter.write may throw IOException; let the test propagate it

        // Verify that the visited map now contains the bean with a positive identifier
        Map<Object, Long> visitedAfter = writer.exposeGetObjVisited();
        assertNotNull("Visited map should still be non‑null after write", visitedAfter);
        assertFalse("Visited map should contain entries after write", visitedAfter.isEmpty());
        assertTrue("Visited map should contain the serialized bean as a key", visitedAfter.containsKey(bean));

        Long id = visitedAfter.get(bean);
        assertNotNull("Identifier for the bean should not be null", id);
        assertTrue("Identifier should be a positive number", id > 0);
    }
}
