package com.cedarsoftware.io;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.io.ObjectResolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class ObjectResolver_handleMissingField_3_STest {

    /**
     * Verify that {@code ObjectResolver#handleMissingField(JsonObject, Object, String)}
     * does not modify the target object when the field is truly missing from the JSON
     * representation. The method is protected, so we expose it via a concrete subclass.
     */
    @Test
    public void testHandleMissingField() throws Exception {
        // Arrange – a JsonObject that does NOT contain the field "missing"
        JsonObject json = new JsonObject();
        json.put("present", "value");

        // Target object with a field that is not present in the JSON
        class Target {
            public String missing = "original";
        }
        Target target = new Target();

        // Concrete subclass that makes the protected method accessible.
        // ObjectResolver does not have a no‑arg constructor, so we provide a
        // constructor that forwards nulls (the implementation under test does not
        // depend on these arguments for the handleMissingField logic).
        class TestResolver extends ObjectResolver {
            TestResolver() {
                super(null, null, null);
            }

            void callHandleMissingField(JsonObject jo, Object rhs, String missingField) {
                // invoke the protected method from the superclass
                super.handleMissingField(jo, rhs, missingField);
            }
        }
        TestResolver resolver = new TestResolver();

        // Act – invoke the method under test
        resolver.callHandleMissingField(json, target, "missing");

        // Assert – the field should remain unchanged because the JSON had no value for it
        assertEquals("original", target.missing);
    }
}
