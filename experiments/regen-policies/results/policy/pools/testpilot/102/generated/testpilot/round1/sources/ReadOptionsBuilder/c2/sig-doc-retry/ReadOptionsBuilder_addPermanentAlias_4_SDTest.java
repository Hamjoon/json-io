package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentAlias_4_SDTest {

    @Test
    public void testAddPermanentAlias() {
        // Arrange – pick a class that is guaranteed to exist
        Class<?> sourceClass = java.util.ArrayList.class;
        String className = sourceClass.getName();
        String alias = "ArrayListAlias";

        // Act – register a permanent alias
        ReadOptionsBuilder.addPermanentAlias(sourceClass, alias);

        // Assert – the alias can be retrieved via MetaUtils (global state)
        // MetaUtils works with Class objects for the forward lookup
        String retrievedAlias = MetaUtils.getAlias(sourceClass);
        assertEquals("The alias stored in MetaUtils should match the one supplied",
                     alias, retrievedAlias);

        // Also verify the reverse lookup works (alias → class name)
        String resolvedClassName = MetaUtils.getClassNameFromAlias(alias);
        assertEquals("The class name resolved from the alias should match the original class name",
                     className, resolvedClassName);
    }
}
