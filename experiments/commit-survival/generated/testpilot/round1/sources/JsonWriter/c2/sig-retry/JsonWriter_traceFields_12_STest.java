package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.util.ArrayDeque;
import java.util.Deque;

import static org.junit.Assert.*;

public class JsonWriter_traceFields_12_STest {

    // Simple POJO used for the test
    public static class SimpleBean {
        public int id;
        public String name;

        public SimpleBean(int id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    // POJO that references another instance of the same type, creating a cycle
    public static class CyclicNode {
        public String label;
        public CyclicNode next;

        public CyclicNode(String label) {
            this.label = label;
        }
    }

    @Test
    public void testTraceFields() {
        // -----------------------------------------------------------------
        // 1. Verify that traceFields does not leave any residue on the stack
        //    after processing a normal (non‑cyclic) object graph.
        // -----------------------------------------------------------------
        JsonWriter writer = new JsonWriter(new ByteArrayOutputStream()); // JsonWriter requires an OutputStream
        Deque<Object> stack = new ArrayDeque<>();

        SimpleBean bean = new SimpleBean(42, "answer");
        // The method is protected, but because this test class lives in the same package
        // we can invoke it directly.
        writer.traceFields(stack, bean);

        // After the call the stack must be exactly as it was before – empty.
        assertTrue("Stack should be empty after processing a simple bean", stack.isEmpty());

        // -----------------------------------------------------------------
        // 2. Verify that traceFields safely handles a cyclic object graph.
        //    The method should detect the cycle via the `stack.contains`
        //    check and avoid infinite recursion.
        // -----------------------------------------------------------------
        CyclicNode nodeA = new CyclicNode("A");
        CyclicNode nodeB = new CyclicNode("B");
        nodeA.next = nodeB;
        nodeB.next = nodeA;          // creates a cycle A -> B -> A

        // Reset the stack to a clean state.
        stack.clear();

        // The call must complete without throwing StackOverflowError or any other exception.
        try {
            writer.traceFields(stack, nodeA);
        } catch (Throwable t) {
            fail("traceFields threw an unexpected exception when processing a cyclic graph: " + t);
        }

        // The stack must again be empty because traceFields removes the objects it
        // pushes once it finishes processing each branch.
        assertTrue("Stack should be empty after processing a cyclic graph", stack.isEmpty());
    }
}
