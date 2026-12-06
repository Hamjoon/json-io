package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import java.util.Map;
import static org.junit.Assert.*;

public class JsonWriter_traceReferences_11_SBDTest {

    /** Simple node class to create reference cycles. */
    static class Node {
        Node next;
    }

    /** Subclass that exposes the protected traceReferences method and the internal maps. */
    static class TestWriter extends JsonWriter {
        /** Calls the protected traceReferences implementation. */
        void callTrace(Object root) {
            super.traceReferences(root);
        }

        /** Returns the map of objects that were visited (including those with zero id). */
        Map<Object, Long> getVisited() {
            return objVisited;
        }

        /** Returns the map of objects that were determined to be referenced more than once. */
        Map<Object, Long> getReferenced() {
            return objsReferenced;
        }
    }

    @Test
    public void testTraceReferences() {
        // -------------------------------------------------
        // 1. Cycle detection – two nodes referencing each other
        // -------------------------------------------------
        Node a = new Node();
        Node b = new Node();
        a.next = b;
        b.next = a;               // creates a cycle a <-> b

        TestWriter writer = new TestWriter();
        writer.callTrace(a);

        Map<Object, Long> referenced = writer.getReferenced();

        // Both nodes should be recorded as referenced because they are part of a cycle.
        assertEquals("Both nodes in the cycle must be in the referenced map", 2, referenced.size());
        assertTrue("Node 'a' must be referenced", referenced.containsKey(a));
        assertTrue("Node 'b' must be referenced", referenced.containsKey(b));

        // -------------------------------------------------
        // 2. Simple, non‑referenced object – should not appear in referenced map
        // -------------------------------------------------
        TestWriter writer2 = new TestWriter();
        Node c = new Node();      // a solitary node, no cycles, no duplicate references
        writer2.callTrace(c);

        Map<Object, Long> referenced2 = writer2.getReferenced();
        assertTrue("A non‑referenced object must not appear in the referenced map", referenced2.isEmpty());
    }
}
