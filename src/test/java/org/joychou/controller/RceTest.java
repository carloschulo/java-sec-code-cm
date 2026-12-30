package org.joychou.controller;

import org.junit.Assert;
import org.junit.Test;

public class RceTest {

    @Test
    public void testProcessBuilderAllowedCommand() {
        Rce rce = new Rce();
        String result = rce.processBuilder("whoami");
        Assert.assertNotNull(result);
        Assert.assertFalse(result.contains("Command not allowed"));
        Assert.assertTrue(result.trim().length() > 0);
    }

    @Test
    public void testProcessBuilderCommandInjectionBlocked() {
        Rce rce = new Rce();
        Assert.assertEquals("Command not allowed", rce.processBuilder("cat /etc/passwd"));
        Assert.assertEquals("Command not allowed", rce.processBuilder("whoami; id"));
        Assert.assertEquals("Command not allowed", rce.processBuilder("whoami && id"));
        Assert.assertEquals("Command not allowed", rce.processBuilder("echo CANARY > /tmp/pwned.txt"));
        Assert.assertEquals("Command not allowed", rce.processBuilder("`whoami`"));
        Assert.assertEquals("Command not allowed", rce.processBuilder("$(whoami)"));
    }

    @Test
    public void testProcessBuilderNullAndEmptyBlocked() {
        Rce rce = new Rce();
        Assert.assertEquals("Command not allowed", rce.processBuilder(null));
        Assert.assertEquals("Command not allowed", rce.processBuilder(""));
        Assert.assertEquals("Command not allowed", rce.processBuilder("   "));
    }

    @Test
    public void testProcessBuilderUnlistedCommandBlocked() {
        Rce rce = new Rce();
        Assert.assertEquals("Command not allowed", rce.processBuilder("reboot"));
        Assert.assertEquals("Command not allowed", rce.processBuilder("ls"));
    }
}
