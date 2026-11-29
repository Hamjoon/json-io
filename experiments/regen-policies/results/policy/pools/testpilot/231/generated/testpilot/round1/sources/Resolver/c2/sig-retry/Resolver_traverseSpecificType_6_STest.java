package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;

public class Resolver_traverseSpecificType_6_STest {

    @Test
    public void testTraverseSpecificType() throws Exception {
        // Arrange – create a JsonObject that represents a Date instance
        JsonObject jsonObj = new JsonObject();
        jsonObj.put("$type", "java.util.Date");
        jsonObj.put("$val", 0L);               // epoch time 0

        // Mock the dependencies required by Resolver's constructor
        ReadOptions mockReadOptions = Mockito.mock(ReadOptions.class);
        ReferenceTracker mockReferenceTracker = Mockito.mock(ReferenceTracker.class);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Create a concrete Resolver that implements the abstract method(s) and
        // exposes the protected traverseSpecificType method for testing
        Resolver resolver = new Resolver(mockReadOptions, mockReferenceTracker, mockConverter) {
            // The abstract method that Resolver requires – not needed for this test
            @Override
            public void resolveArray(Type type, List<Object> list) {
                // no‑op
            }

            // expose the protected method for the test
            public void callTraverseSpecificType(JsonObject obj) {
                super.traverseSpecificType(obj);
            }
        };

        // Act – invoke the protected method via the public wrapper
        resolver.callTraverseSpecificType(jsonObj);

        // Resolve the target object that Resolver stored inside the JsonObject
        Field targetField = JsonObject.class.getDeclaredField("target");
        targetField.setAccessible(true);
        Object target = targetField.get(jsonObj);

        // Assert – the target should be a Date with epoch 0
        assertNotNull("Resolver should have set a target object", target);
        assertTrue("Target should be a java.util.Date", target instanceof Date);
        assertEquals("Date should represent epoch 0", 0L, ((Date) target).getTime());
    }
}
