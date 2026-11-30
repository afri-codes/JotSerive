package tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HexFormat;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/** Minimal files with the real signatures of each type, for content-based mime detection. */
final class SampleFiles {

    private SampleFiles() {
    }

    static byte[] pdf() {
        return "%PDF-1.4\n1 0 obj<<>>endobj\ntrailer<<>>\n%%EOF\n".getBytes(StandardCharsets.US_ASCII);
    }

    static byte[] png() {
        return concat(HexFormat.of().parseHex("89504e470d0a1a0a0000000d49484452"), new byte[40]);
    }

    static byte[] jpg() {
        return concat(HexFormat.of().parseHex("ffd8ffe000104a46494600010100"), new byte[40]);
    }

    static byte[] docx() {
        return zip("[Content_Types].xml", "_rels/.rels", "word/document.xml");
    }

    static byte[] xlsx() {
        return zip("[Content_Types].xml", "_rels/.rels", "xl/workbook.xml");
    }

    static byte[] doc() {
        return ole("WordDocument");
    }

    static byte[] xls() {
        return ole("Workbook");
    }

    static byte[] txt() {
        return "hello world".getBytes(StandardCharsets.US_ASCII);
    }

    static String base64(byte[] data) {
        return Base64.getEncoder().encodeToString(data);
    }

    private static byte[] ole(String streamName) {
        byte[] header = HexFormat.of().parseHex("d0cf11e0a1b11ae1");
        return concat(concat(header, new byte[504]),
                concat(streamName.getBytes(StandardCharsets.UTF_16LE), new byte[1000]));
    }

    private static byte[] zip(String... entries) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream();
             ZipOutputStream zip = new ZipOutputStream(out)) {
            for (String entry : entries) {
                zip.putNextEntry(new ZipEntry(entry));
                zip.write("<x/>".getBytes(StandardCharsets.UTF_8));
                zip.closeEntry();
            }
            zip.finish();
            return out.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private static byte[] concat(byte[] a, byte[] b) {
        byte[] result = new byte[a.length + b.length];
        System.arraycopy(a, 0, result, 0, a.length);
        System.arraycopy(b, 0, result, a.length, b.length);
        return result;
    }
}
