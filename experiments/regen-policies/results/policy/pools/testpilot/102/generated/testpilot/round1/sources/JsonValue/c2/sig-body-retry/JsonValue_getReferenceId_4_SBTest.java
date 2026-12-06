package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test for {@link JsonValue#getReferenceId()}.
 *
 * The original test tried to instantiate {@code JsonValue} directly, but the class is abstract.
 * To exercise the concrete behaviour we create a minimal concrete subclass that simply forwards
 * to the protected constructor of {@code JsonValue}.  All abstract methods are implemented as
 * trivial pass‑throughs so the test focuses solely on the {@code getReferenceId()} contract.
 */
public class JsonValue_getReferenceId_4_SBTest {

    /** Minimal concrete implementation of the abstract {@code JsonValue}. */
    private static class ConcreteJsonValue extends JsonValue {
        ConcreteJsonValue(Object value, Long referenceId, boolean isReference) {
            super(value, referenceId, isReference);
        }

        // The abstract methods in JsonValue (as of the current library version) are
        // getValue() and isReference().  They are implemented by delegating to the
        // superclass implementation, which already stores the supplied data.
        @Override
        public Object getValue() {
            return super.getValue();
        }

        @Override
        public boolean isReference() {
            return super.isReference();
        }
    }

    @Test
    public void testGetReferenceId() {
        // JsonValue with a non‑null reference id
        JsonValue withId = new ConcreteJsonValue("someValue", 42L, false);
        assertEquals(Long.valueOf(42L), withId.getReferenceId());

        // JsonValue with a null reference id
        JsonValue withoutId = new ConcreteJsonValue("otherValue", null, false);
        assertNull(withoutId.getReferenceId());
    }
}
