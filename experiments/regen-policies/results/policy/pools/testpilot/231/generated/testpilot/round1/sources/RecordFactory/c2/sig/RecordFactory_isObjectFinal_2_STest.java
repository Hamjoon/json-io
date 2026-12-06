package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.factory.RecordFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class RecordFactory_isObjectFinal_2_STest {

    @Test
    public void testIsObjectFinal() {
        // RecordFactory is intended for Java records, which are implicitly final.
        // Therefore, the isObjectFinal() method should report true.
        RecordFactory factory = new RecordFactory();
        boolean isFinal = factory.isObjectFinal();
        assertTrue("RecordFactory should report objects as final (records are final)", isFinal);
    }
}
