package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Resolver_traverseObject_7_STest {

    @Test
    public void testTraverseObject() throws Exception {
        // Arrange – create a Resolver and a JSON structure that contains an $id and a $ref
        Resolver resolver = new Resolver();

        // Object with an identifier
        JsonObject objWithId = new JsonObject();
        objWithId.put("$id", "1");
        objWithId.put("value", "foo");

        // Reference to the above object
        JsonObject refObject = new JsonObject();
        refObject.put("$ref", "1");

        // Root object that contains both the original and the reference
        JsonObject root = new JsonObject();
        root.put("first", objWithId);
        root.put("second", refObject);

        // Act – invoke the protected traverseObject method via reflection
        Method traverseMethod = Resolver.class.getDeclaredMethod("traverseObject", JsonObject.class);
        traverseMethod.setAccessible(true);
        traverseMethod.invoke(resolver, root);

        // Assert – the reference should have been resolved to the original object instance
        Object resolved = root.get("second");
        assertSame("The $ref should resolve to the original JsonObject instance", objWithId, resolved);
    }
}
