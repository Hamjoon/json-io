package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentAlias_4_SDTest {

    @Test
    public void testAddPermanentAlias() {
        // Arrange – pick a class and an alias that is unlikely to be used elsewhere
        Class<?> targetClass = java.util.ArrayList.class;
        String alias = "ArrayListAlias";

        // Act – add a permanent alias via the static builder method
        ReadOptionsBuilder.addPermanentAlias(targetClass, alias);

        // Assert – the alias should now be visible through MetaUtils
        // MetaUtils provides a static method getAlias(Class<?>) for this purpose.
        String storedAlias = MetaUtils.getAlias(targetClass);
        assertEquals("The permanent alias should be stored and retrievable via MetaUtils",
                     alias, storedAlias);
    }
}
