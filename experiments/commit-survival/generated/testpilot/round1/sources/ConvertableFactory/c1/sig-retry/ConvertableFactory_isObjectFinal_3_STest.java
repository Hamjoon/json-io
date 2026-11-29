package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.factory.ConvertableFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConvertableFactory_isObjectFinal_3_STest {

    @Test
    public void testIsObjectFinal() {
        // Factory for a final class
        ConvertableFactory finalFactory = new ConvertableFactory(FinalClass.class);
        assertTrue("ConvertableFactory should report true for a final class", finalFactory.isObjectFinal());

        // Factory for a non‑final class
        ConvertableFactory nonFinalFactory = new ConvertableFactory(NonFinalClass.class);
        assertFalse("ConvertableFactory should report false for a non‑final class", nonFinalFactory.isObjectFinal());
    }
}

/* -------------------------------------------------------------------------- */
/* Helper classes – defined as top‑level (package‑private) types.            */
/* -------------------------------------------------------------------------- */

/** A final class – should cause isObjectFinal() to return true */
final class FinalClass {
}

/** A non‑final class – should cause isObjectFinal() to return false */
class NonFinalClass {
}
