package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.JsonWriter;   // corrected import
import org.junit.Test;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNonRef_5_SDTest {

    /** Simple immutable class used for the test. */
    public static class SimpleImmutable {
        public final int x;

        public SimpleImmutable(int x) {
            this.x = x;
        }
    }

    @Test
    public void testAddPermanentNonRef() {
        // Register SimpleImmutable as a permanent non‑referenceable class
        WriteOptionsBuilder.addPermanentNonRef(SimpleImmutable.class);

        // Build a structure that contains two references to the same SimpleImmutable instance
        SimpleImmutable shared = new SimpleImmutable(42);
        List<Object> list = new ArrayList<>();
        list.add(shared);
        list.add(shared);               // duplicate reference

        // Serialize – the shared object should be written out twice, without @id/@ref
        String json = JsonWriter.objectToJson(list);
        assertFalse("JSON for permanent non‑ref class should not contain @id", json.contains("@id"));
        assertFalse("JSON for permanent non‑ref class should not contain @ref", json.contains("@ref"));

        // Verify the normal behaviour for a class that has NOT been registered as permanent non‑ref
        Date now = new Date(0);
        List<Object> dateList = new ArrayList<>();
        dateList.add(now);
        dateList.add(now);              // duplicate reference

        String dateJson = JsonWriter.objectToJson(dateList);
        assertTrue("JSON for regular class should contain @id", dateJson.contains("@id"));
        assertTrue("JSON for regular class should contain @ref", dateJson.contains("@ref"));
    }
}
