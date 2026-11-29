package com.cedarsoftware.io.factory;

import org.junit.Test;
import static org.junit.Assert.*;

public class RecordFactory_isObjectFinal_1_STest {

    // A Java record (implicitly final)
    public static record MyRecord(String name) {}

    // A regular non‑final class
    public static class MyClass {}

    // An explicitly final class
    public static final class MyFinalClass {}

    @Test
    public void testIsObjectFinal() {
        // Record should be considered final
        RecordFactory recordFactory = new RecordFactory();
        recordFactory.setTargetClass(MyRecord.class);
        assertTrue("RecordFactory should report a record as final", recordFactory.isObjectFinal());

        // Plain class is not final
        RecordFactory classFactory = new RecordFactory();
        classFactory.setTargetClass(MyClass.class);
        assertFalse("RecordFactory should report a non‑final class as not final", classFactory.isObjectFinal());

        // Explicitly final class should be reported as final
        RecordFactory finalFactory = new RecordFactory();
        finalFactory.setTargetClass(MyFinalClass.class);
        assertTrue("RecordFactory should report an explicit final class as final", finalFactory.isObjectFinal());
    }
}
