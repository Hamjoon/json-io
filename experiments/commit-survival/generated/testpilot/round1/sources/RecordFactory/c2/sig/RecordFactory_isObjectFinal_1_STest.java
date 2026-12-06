package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.factory.RecordFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class RecordFactory_isObjectFinal_1_STest {

    // A simple Java record (implicitly final)
    public record SampleRecord(int id, String name) {}

    // A regular (non‑record) class for contrast
    public static class NormalClass {}

    @Test
    public void testIsObjectFinal() {
        // RecordFactory should report true for a record (records are implicitly final)
        RecordFactory recordFactory = new RecordFactory(SampleRecord.class);
        assertTrue("RecordFactory should consider a record final", recordFactory.isObjectFinal());

        // RecordFactory should report false for a non‑record class
        RecordFactory normalFactory = new RecordFactory(NormalClass.class);
        assertFalse("RecordFactory should not consider a non‑record class final", normalFactory.isObjectFinal());
    }
}
