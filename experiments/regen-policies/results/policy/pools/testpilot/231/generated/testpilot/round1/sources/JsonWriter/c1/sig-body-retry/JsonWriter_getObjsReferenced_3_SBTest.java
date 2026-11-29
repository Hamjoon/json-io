package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonWriter_getObjsReferenced_3_SBTest {

    /** Simple POJO used for serialization */
    public static class Simple {
        public int value;
        public Simple(int v) { this.value = v; }
    }

    @Test
    public void testGetObjsReferenced() throws Exception {
        // -------------------------------------------------
        // Scenario 1: an object appears more than once → it should be recorded
        // -------------------------------------------------
        ByteArrayOutputStream baos1 = new ByteArrayOutputStream();
        JsonWriter writer1 = new JsonWriter(baos1);

        Simple shared = new Simple(5);
        List<Simple> listWithDup = new ArrayList<>();
        listWithDup.add(shared);
        listWithDup.add(shared);               // duplicate reference

        writer1.write(listWithDup);             // perform serialization

        Map<Object, Long> refs1 = writer1.getObjsReferenced();

        // Exactly one entry (the duplicated object) should be present
        assertEquals("Expected exactly one referenced object", 1, refs1.size());
        assertTrue("Map should contain the shared instance as a key", refs1.containsKey(shared));
        Long id = refs1.get(shared);
        assertNotNull("Reference id should not be null", id);
        assertTrue("Reference id should be a positive number", id > 0);

        // -------------------------------------------------
        // Scenario 2: no duplicate references → map should be empty
        // -------------------------------------------------
        ByteArrayOutputStream baos2 = new ByteArrayOutputStream();
        JsonWriter writer2 = new JsonWriter(baos2);

        Simple a = new Simple(1);
        Simple b = new Simple(2);
        List<Simple> listNoDup = Arrays.asList(a, b); // distinct objects

        writer2.write(listNoDup);

        Map<Object, Long> refs2 = writer2.getObjsReferenced();

        assertTrue("When no objects are duplicated the map must be empty", refs2.isEmpty());
    }
}
