package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;

/**
 * Tests the protected {@code cleanup()} method of {@link Resolver}.
 * The test creates a concrete subclass that exposes the method and the
 * internal state, populates the state, invokes {@code cleanup()}, and then
 * verifies that the state has been cleared and that {@code sealedSupplier.seal()}
 * was called exactly once.
 */
public class Resolver_cleanup_9_SBTest {

    /** Concrete subclass that makes the protected members visible for testing. */
    private static class TestResolver extends Resolver {
        // expose the protected fields via public getters / setters
        public TestResolver() {
            // The Resolver constructor expects a JsonReader and a ReadOptions.
            // Passing null is acceptable for this isolated test.
            super(null, null);
        }

        public void callCleanup() {
            super.cleanup();
        }

        public Map<?, ?> getReferences() { return references; }
        public List<?> getUnresolvedRefs() { return unresolvedRefs; }
        public Map<?, ?> getPrettyMaps() { return prettyMaps; }
        public Map<?, ?> getMissingFields() { return missingFields; }
        public List<?> getStack() { return stack; }
        public Set<?> getVisited() { return visited; }
        public Object getReadOptions() { return readOptions; }
        public Object getSealedSupplier() { return sealedSupplier; }
    }

    @Test
    public void testCleanup() {
        // Arrange – create resolver and populate its internal collections/fields
        TestResolver resolver = new TestResolver();

        Map<String, Object> refs = new HashMap<>();
        refs.put("key", "value");
        resolver.references = refs;

        List<String> unresolved = new ArrayList<>();
        unresolved.add("unresolved");
        resolver.unresolvedRefs = unresolved;

        Map<String, Object> pretty = new HashMap<>();
        pretty.put("p", "q");
        resolver.prettyMaps = pretty;

        Map<String, Object> missing = new HashMap<>();
        missing.put("m", "n");
        resolver.missingFields = missing;

        List<String> stack = new ArrayList<>();
        stack.add("stack");
        resolver.stack = stack;

        Set<String> visited = new HashSet<>();
        visited.add("v");
        resolver.visited = visited;

        Object readOpts = new Object();
        resolver.readOptions = readOpts;

        // Mock the sealed supplier so we can verify that seal() is invoked
        SealedSupplier mockSupplier = Mockito.mock(SealedSupplier.class);
        resolver.sealedSupplier = mockSupplier;

        // Act – invoke the protected cleanup logic
        resolver.callCleanup();

        // Assert – collections should be cleared
        assertTrue("unresolvedRefs should be empty", resolver.getUnresolvedRefs().isEmpty());
        assertTrue("prettyMaps should be empty", resolver.getPrettyMaps().isEmpty());
        assertTrue("missingFields should be empty", resolver.getMissingFields().isEmpty());
        assertTrue("stack should be empty", resolver.getStack().isEmpty());
        assertTrue("visited should be empty", resolver.getVisited().isEmpty());

        // Assert – reference fields should be nulled
        assertNull("references should be null after cleanup", resolver.getReferences());
        assertNull("readOptions should be null after cleanup", resolver.getReadOptions());
        assertNull("sealedSupplier should be null after cleanup", resolver.getSealedSupplier());

        // Verify that seal() was called exactly once on the mocked supplier
        Mockito.verify(mockSupplier, Mockito.times(1)).seal();
    }
}
