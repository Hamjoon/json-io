package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonWriter_getObjsReferenced_3_STest {

    // Simple POJO used for the test
    public static class MyBean {
        public int value;

        public MyBean(int value) {
            this.value = value;
        }
    }

    @Test
    public void testGetObjsReferenced() {
        // Create a single bean instance and reference it twice in a collection
        MyBean bean = new MyBean(42);
        List<Object> list = new ArrayList<>();
        list.add(bean);
        list.add(bean);               // second reference to the same instance

        // JsonWriter works with an OutputStream, so we use a ByteArrayOutputStream.
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(out);

        // Write the object graph; this forces JsonWriter to track object references.
        writer.write(list);
        // Ensure everything is flushed so the internal state is complete.
        writer.flush();

        // Retrieve the map of objects that were referenced during serialization
        Map<Object, Long> refs = writer.getObjsReferenced();

        // Basic sanity checks
        assertNotNull("Reference map must not be null", refs);
        // The bean instance should be the only object that required a reference id
        assertEquals("Exactly one object should be tracked", 1, refs.size());
        assertTrue("The bean instance must be present in the reference map", refs.containsKey(bean));

        // The reference id assigned by JsonWriter is a positive long (starting at 1)
        Long id = refs.get(bean);
        assertNotNull("Reference id for the bean must not be null", id);
        assertTrue("Reference id must be greater than zero", id > 0);
    }
}
