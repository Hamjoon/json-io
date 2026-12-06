package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonWriter_getObjVisited_2_SBTest {

    /**
     * Subclass of JsonWriter that exposes the protected {@code getObjVisited()} method
     * for testing purposes.
     */
    private static class TestJsonWriter extends JsonWriter {
        public TestJsonWriter(ByteArrayOutputStream out) {
            super(out);
        }

        /** expose the protected map */
        public Map<Object, Long> exposeObjVisited() {
            return super.getObjVisited();
        }
    }

    /** Simple POJO used for serialization */
    public static class SimpleBean {
        public int value = 42;
    }

    @Test
    public void testGetObjVisited() throws Exception {
        // Arrange – create writer and a bean instance
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        TestJsonWriter writer = new TestJsonWriter(baos);
        SimpleBean bean = new SimpleBean();

        // Act – before any write the visited map must be empty
        Map<Object, Long> visitedBefore = writer.exposeObjVisited();
        assertNotNull("Visited map should never be null", visitedBefore);
        assertTrue("Visited map should be empty before serialization", visitedBefore.isEmpty());

        // Serialize the bean – this should populate the visited map
        writer.write(bean);
        Map<Object, Long> visitedAfterFirst = writer.exposeObjVisited();

        // Assert – map now contains exactly one entry for the bean
        assertEquals("Visited map should contain exactly one entry after first write", 1, visitedAfterFirst.size());
        assertTrue("Visited map should contain the bean as a key", visitedAfterFirst.containsKey(bean));
        Long id = visitedAfterFirst.get(bean);
        assertNotNull("The id stored for the bean should not be null", id);
        assertTrue("The id stored for the bean should be a positive number", id > 0);

        // Serialize the same bean again – the map should not grow (object already visited)
        writer.write(bean);
        Map<Object, Long> visitedAfterSecond = writer.exposeObjVisited();
        assertEquals("Visited map size must remain unchanged when the same object is written again", 1, visitedAfterSecond.size());
        assertSame("The map instance should be the same across calls", visitedAfterFirst, visitedAfterSecond);
        assertEquals("The stored id must stay the same for the same object", id, visitedAfterSecond.get(bean));
    }
}
