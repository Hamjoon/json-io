package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonWriter_getObjVisited_2_STest {

    // Simple POJO used for serialization
    public static class SimpleBean {
        public int value = 42;
    }

    // Subclass that exposes the protected getObjVisited() method
    private static class TestWriter extends JsonWriter {
        // JsonWriter does not have a no‑arg constructor – it needs an OutputStream.
        // We provide a default constructor that supplies a dummy ByteArrayOutputStream.
        public TestWriter() {
            super(new ByteArrayOutputStream());
        }

        public Map<Object, Long> exposeGetObjVisited() {
            return super.getObjVisited();
        }
    }

    @Test
    public void testGetObjVisited() {
        // Arrange – create writer and a bean instance
        TestWriter writer = new TestWriter();
        SimpleBean bean = new SimpleBean();

        // Act – before any write the visited map should be empty
        Map<Object, Long> visitedBefore = writer.exposeGetObjVisited();
        assertNotNull("Visited map should never be null", visitedBefore);
        assertTrue("Visited map should be empty before serialization", visitedBefore.isEmpty());

        // Serialize the bean (the write method returns the JSON string)
        writer.write(bean);

        // Assert – after serialization the bean should be recorded as visited
        Map<Object, Long> visitedAfter = writer.exposeGetObjVisited();
        assertNotNull("Visited map should still be non‑null after serialization", visitedAfter);
        assertFalse("Visited map should contain entries after serialization", visitedAfter.isEmpty());
        assertTrue("Visited map should contain the serialized bean instance",
                visitedAfter.containsKey(bean));

        // The associated value should be a positive Long identifier
        Long id = visitedAfter.get(bean);
        assertNotNull("Identifier for visited bean should not be null", id);
        assertTrue("Identifier should be a positive number", id > 0);
    }
}
