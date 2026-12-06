package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.ArrayList;

/**
 * Tests for {@link Resolver#traverseSpecificType(JsonObject)}.
 */
public class Resolver_traverseSpecificType_6_STest {

    @Test
    public void testTraverseSpecificType() {
        // Arrange – create a JsonObject that declares a concrete type.
        JsonObject jsonObj = new JsonObject();
        jsonObj.setType("java.util.ArrayList");   // the type string the resolver must translate

        // The Resolver needs a JsonReader (it is used for class‑loader handling etc.).
        // We can safely mock it because the method under test only calls Class.forName().
        JsonReader mockReader = Mockito.mock(JsonReader.class);
        Resolver resolver = new Resolver(mockReader);

        // Act – resolve the specific type.
        resolver.traverseSpecificType(jsonObj);

        // Assert – the JsonObject should now hold the resolved Class object.
        assertThat("Resolver should translate the type string to the correct Class",
                jsonObj.getTargetClass(), Matchers.equalTo(ArrayList.class));
    }
}
