package org.joychou.controller;

import org.apache.commons.codec.binary.Base64;
import org.joychou.security.SecurityUtil;
import org.junit.Assert;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class PathTraversalTest {

    private final PathTraversal controller = new PathTraversal();

    @Test
    public void testGetImageTraversalBlocked() throws IOException {
        String result = controller.getImage("../../../../../etc/passwd");
        Assert.assertEquals("Bad boy. Illegal file path.", result);

        String resultSec = controller.getImageSec("../../../../../etc/passwd");
        Assert.assertEquals("Bad boy. Illegal file path.", resultSec);
    }

    @Test
    public void testGetImageRelativeTraversalBlocked() throws IOException {
        String result = controller.getImage("../../tmp/canary.txt");
        Assert.assertEquals("Bad boy. Illegal file path.", result);
    }

    @Test
    public void testGetImageEncodedTraversalBlocked() throws IOException {
        String result = controller.getImage("%2e%2e%2f%2e%2e%2fetc/passwd");
        Assert.assertEquals("Bad boy. Illegal file path.", result);
    }

    @Test
    public void testGetImageAbsolutePathBlocked() throws IOException {
        String result = controller.getImage("/etc/passwd");
        Assert.assertEquals("Bad boy. Illegal file path.", result);
    }

    @Test
    public void testGetImageLegitimateFile() throws IOException {
        String result = controller.getImage("pom.xml");
        Assert.assertNotNull(result);
        Assert.assertNotEquals("Bad boy. Illegal file path.", result);
        Assert.assertNotEquals("File doesn't exist or is not a file.", result);

        byte[] expectedBytes = Files.readAllBytes(Paths.get("pom.xml"));
        String expectedB64 = new String(Base64.encodeBase64(expectedBytes));
        Assert.assertEquals(expectedB64, result);
    }

    @Test
    public void testPathFilter() {
        Assert.assertNull(SecurityUtil.pathFilter(null));
        Assert.assertNull(SecurityUtil.pathFilter(""));
        Assert.assertNull(SecurityUtil.pathFilter("/etc/passwd"));
        Assert.assertNull(SecurityUtil.pathFilter("../pom.xml"));
        Assert.assertNull(SecurityUtil.pathFilter("%2e%2e/pom.xml"));
        Assert.assertNull(SecurityUtil.pathFilter("%252e%252e/pom.xml"));
        Assert.assertNull(SecurityUtil.pathFilter("C:\\Windows\\win.ini"));
        Assert.assertEquals("pom.xml", SecurityUtil.pathFilter("pom.xml"));
        Assert.assertEquals("src/main/resources/banner.txt", SecurityUtil.pathFilter("src/main/resources/banner.txt"));
    }
}
