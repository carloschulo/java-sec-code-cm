package org.joychou.controller;

import org.joychou.security.SecurityUtil;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import java.io.File;

public class FileUploadTest {

    private FileUpload fileUpload;

    private static final byte[] MINIMAL_GIF = new byte[]{
            0x47, 0x49, 0x46, 0x38, 0x39, 0x61, 0x01, 0x00, 0x01, 0x00,
            (byte) 0x80, 0x00, 0x00, (byte) 0xff, (byte) 0xff, (byte) 0xff,
            0x00, 0x00, 0x00, 0x21, (byte) 0xf9, 0x04, 0x01, 0x00,
            0x00, 0x00, 0x00, 0x2c, 0x00, 0x00, 0x00, 0x00,
            0x01, 0x00, 0x01, 0x00, 0x00, 0x02, 0x02, 0x44,
            0x01, 0x00, 0x3b
    };

    @Before
    public void setUp() {
        fileUpload = new FileUpload();
    }

    @After
    public void tearDown() {
        File f = new File("/tmp/test_normal.txt");
        if (f.exists()) {
            f.delete();
        }
        File pic = new File("/tmp/pic_normal.gif");
        if (pic.exists()) {
            pic.delete();
        }
    }

    @Test
    public void testLegitimateFileUpload() {
        byte[] content = "hello world".getBytes();
        MockMultipartFile file = new MockMultipartFile("file", "test_normal.txt", "text/plain", content);
        RedirectAttributesModelMap redirectAttributes = new RedirectAttributesModelMap();

        String result = fileUpload.singleFileUpload(file, redirectAttributes);

        Assert.assertEquals("redirect:/file/status", result);
        Assert.assertEquals("You successfully uploaded '/tmp/test_normal.txt'", redirectAttributes.getFlashAttributes().get("message"));
        Assert.assertTrue(new File("/tmp/test_normal.txt").exists());
    }

    @Test
    public void testPathTraversalFileUploadBlocked() {
        byte[] content = "malicious payload".getBytes();
        String canaryPath = "/tmp/canary_test_traversal.txt";
        File canaryFile = new File(canaryPath);
        if (canaryFile.exists()) {
            canaryFile.delete();
        }

        MockMultipartFile file = new MockMultipartFile("file", "../tmp/canary_test_traversal.txt", "text/plain", content);
        RedirectAttributesModelMap redirectAttributes = new RedirectAttributesModelMap();

        String result = fileUpload.singleFileUpload(file, redirectAttributes);

        Assert.assertEquals("redirect:/file/status", result);
        Assert.assertEquals("upload failed", redirectAttributes.getFlashAttributes().get("message"));
        Assert.assertFalse(canaryFile.exists());
    }

    @Test
    public void testUploadPictureLegitimate() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "pic_normal.gif", "image/gif", MINIMAL_GIF);
        String result = fileUpload.uploadPicture(file);
        Assert.assertEquals("You successfully uploaded '/tmp/pic_normal.gif'", result);
        Assert.assertTrue(new File("/tmp/pic_normal.gif").exists());
    }

    @Test
    public void testUploadPictureTraversalBlocked() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "../var/tmp/pic_traversal.gif", "image/gif", MINIMAL_GIF);
        String result = fileUpload.uploadPicture(file);
        Assert.assertEquals("Upload failed", result);
        Assert.assertFalse(new File("/var/tmp/pic_traversal.gif").exists());
    }

    @Test
    public void testPathFilterSecurityUtil() {
        Assert.assertNull(SecurityUtil.pathFilter(null));
        Assert.assertNull(SecurityUtil.pathFilter(""));
        Assert.assertNull(SecurityUtil.pathFilter("../etc/passwd"));
        Assert.assertNull(SecurityUtil.pathFilter("/etc/passwd"));
        Assert.assertNull(SecurityUtil.pathFilter("\\etc\\passwd"));
        Assert.assertNull(SecurityUtil.pathFilter("%2e%2e/etc/passwd"));
        Assert.assertEquals("safe_file.txt", SecurityUtil.pathFilter("safe_file.txt"));
    }
}
