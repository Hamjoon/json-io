package com.cedarsoftware.io.factory;

import org.junit.Test;
import static org.junit.Assert.*;

public class RecordFactory_isObjectFinal_1_STest {

    // Simple record (implicitly final)
    public record SampleRecord(int value) {}

    // Plain class (not a record, not final)
    public static class NotRecord {
        int value;
    }

    @Test
    public void testIsObjectFinal() {
        // RecordFactory should report true for a record type (records are final by definition)
        RecordFactory recordFactory = new RecordFactory();
        recordFactory.setTargetClass(SampleRecord.class);
        assertTrue("RecordFactory should consider a record type as final", recordFactory.isObjectFinal());

        // RecordFactory should report false for a non‑record, non‑final type
        RecordFactory nonRecordFactory = new RecordFactory();
        nonRecordFactory.setTargetClass(NotRecord.class);
        assertFalse("RecordFactory should not consider a regular class as final", nonRecordFactory.isObjectFinal());
    }
}
