package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.invocation.Invocation;

import java.util.HashMap;
import java.util.ArrayList;
import java.util.Date;
import java.util.UUID;
import java.math.BigDecimal;
import java.util.Set;
import java.util.HashSet;
import java.util.Map;
import java.util.List;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_loadBaseAliasMappings_51_STest {

    /**
     * Minimal definition of the AliasApplier contract used by {@link ReadOptionsBuilder#loadBaseAliasMappings}.
     * The real library provides this interface, but it is not available on the test classpath.
     * Defining it here allows the test to compile and Mockito to create a mock instance.
     */
    public interface AliasApplier {
        void addAlias(String alias, Class<?> clazz);
    }

    @Test
    public void testLoadBaseAliasMappings() {
        // Arrange – create a mock AliasApplier
        AliasApplier mockApplier = Mockito.mock(AliasApplier.class);

        // Act – invoke the static method under test
        ReadOptionsBuilder.loadBaseAliasMappings(mockApplier);

        // Assert – collect all addAlias invocations
        List<Invocation> invocations = Mockito.mockingDetails(mockApplier).getInvocations();
        Map<String, Class<?>> aliasMap = new HashMap<>();

        for (Invocation inv : invocations) {
            if ("addAlias".equals(inv.getMethod().getName())) {
                Object[] args = inv.getArguments();
                String alias = (String) args[0];
                Class<?> clazz = (Class<?>) args[1];
                aliasMap.put(alias, clazz);
            }
        }

        // Verify that a representative subset of the expected base aliases is present
        assertEquals("ArrayList alias missing or incorrect",
                ArrayList.class, aliasMap.get("java.util.ArrayList"));
        assertEquals("HashMap alias missing or incorrect",
                HashMap.class, aliasMap.get("java.util.HashMap"));
        assertEquals("Date alias missing or incorrect",
                Date.class, aliasMap.get("java.util.Date"));
        assertEquals("BigDecimal alias missing or incorrect",
                BigDecimal.class, aliasMap.get("java.math.BigDecimal"));
        assertEquals("UUID alias missing or incorrect",
                UUID.class, aliasMap.get("java.util.UUID"));

        // Ensure that at least the five expected aliases were registered
        Set<String> expectedAliases = new HashSet<>();
        expectedAliases.add("java.util.ArrayList");
        expectedAliases.add("java.util.HashMap");
        expectedAliases.add("java.util.Date");
        expectedAliases.add("java.math.BigDecimal");
        expectedAliases.add("java.util.UUID");

        assertTrue("Not all expected aliases were registered",
                aliasMap.keySet().containsAll(expectedAliases));
    }
}
