package com.allpiper.pdfreplacer;

import com.allpiper.pdfreplacer.util.ImageComparator;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.io.RandomAccessReadBuffer;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;

/** @author Klaus Pfeiffer - klaus@allpiper.com */
public class CompareTest {

    static boolean writeOutImageOnFail = true;

    static final String EMBEDDED_FONT = "classpath:/Noto_Sans/NotoSans-Bold.ttf";

    @Test
    public void checkCorrectEmptyReplacement() throws Exception {
        PDFTextLocations locations = new PDFTextLocations();
        locations.add(new PDFTextSearchLocation("###FIELD1###"));
        locations.add(new PDFTextSearchLocation("###FIELD2###"));

        try (PDDocument document = Loader.loadPDF(new RandomAccessReadBuffer(getClass().getResourceAsStream("/test.pdf")))) {

            PDFTextReplacer locator = new PDFTextReplacer(document, locations);

            locator.searchAndReplace();

            document.setAllSecurityToBeRemoved(true);
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            document.save(output);
            byte[] outputBytes = output.toByteArray();
            document.close();

            // compare
            BufferedImage empty = new PDFRenderer(Loader.loadPDF(new RandomAccessReadBuffer(getClass().getResourceAsStream("/test_empty_field3.pdf")))).renderImageWithDPI(0, 300);
            BufferedImage processed = new PDFRenderer(Loader.loadPDF(outputBytes)).renderImageWithDPI(0, 300);

            assertNoPixelDifference(empty, processed);
        }
    }

    @Test
    public void checkCorrectEmptyReplacement_Append2() throws Exception {
        PDFTextLocations locations = new PDFTextLocations();
        locations.add(dotInEmbeddedFont("###FIELD1###"));

        try (PDDocument document = Loader.loadPDF(new RandomAccessReadBuffer(getClass().getResourceAsStream("/test.pdf")))) {

            PDFTextReplacer locator = new PDFTextReplacer(document, locations);

            try (PDDocument appendableDocument = Loader.loadPDF(new RandomAccessReadBuffer(getClass().getResourceAsStream("/test_empty.pdf")))) {
                locator.searchAndAddToDifferentDocument(appendableDocument);

                appendableDocument.setAllSecurityToBeRemoved(true);
                ByteArrayOutputStream output = new ByteArrayOutputStream();
                appendableDocument.save(output);
                byte[] outputBytes = output.toByteArray();
                appendableDocument.close();

                // compare
                BufferedImage empty = new PDFRenderer(Loader.loadPDF(new RandomAccessReadBuffer(getClass().getResourceAsStream("/test_empty.pdf")))).renderImageWithDPI(0, 300);
                BufferedImage processed = new PDFRenderer(Loader.loadPDF(outputBytes)).renderImageWithDPI(0, 300);

                assertPixelDifference(empty, processed, 74L);
            }
            document.close();
        }
    }

    @Test
    public void checkCorrectEmptyReplacementAppendTwoPages() throws Exception {
        PDFTextLocations locations = new PDFTextLocations();
        locations.add(dotInEmbeddedFont("###FIELD1###"));

        PDFTextReplacer locator;

        try (PDDocument document = Loader.loadPDF(new RandomAccessReadBuffer(getClass().getResourceAsStream("/test2.pdf")))) {

            locator = new PDFTextReplacer(document, locations);

            locator.search();
            document.close();
        }

        try (PDDocument appendableDocument = Loader.loadPDF(new RandomAccessReadBuffer(getClass().getResourceAsStream("/test2_empty.pdf")))) {

            locator.addChangedText(appendableDocument);

            appendableDocument.setAllSecurityToBeRemoved(true);
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            appendableDocument.save(output);
            byte[] outputBytes = output.toByteArray();
            appendableDocument.close();

            // compare
            PDDocument emptyDoc = Loader.loadPDF(new RandomAccessReadBuffer(getClass().getResourceAsStream("/test2_empty.pdf")));
            PDDocument processedDoc = Loader.loadPDF(outputBytes);

            {
                int page = 0;
                BufferedImage empty = new PDFRenderer(emptyDoc).renderImageWithDPI(page, 300);
                BufferedImage processed = new PDFRenderer(processedDoc).renderImageWithDPI(page, 300);
                assertPixelDifference(empty, processed, 0L);
            }
            {
                int page = 1;
                BufferedImage empty = new PDFRenderer(emptyDoc).renderImageWithDPI(page, 300);
                BufferedImage processed = new PDFRenderer(processedDoc).renderImageWithDPI(page, 300);
                assertPixelDifference(empty, processed, 74L);
            }
        }

    }

    @Test
    public void checkRegexEmptyReplacement() throws Exception {
        PDFTextLocations locations = new PDFTextLocations();
        locations.add(new PDFTextSearchLocation(MatchMode.REGEX, "###.*", ""));

        try (PDDocument document = Loader.loadPDF(new RandomAccessReadBuffer(getClass().getResourceAsStream("/test.pdf")))) {

            PDFTextReplacer locator = new PDFTextReplacer(document, locations);

            locator.searchAndReplace();

            document.setAllSecurityToBeRemoved(true);
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            document.save(output);
            byte[] outputBytes = output.toByteArray();
            document.close();

            // compare
            BufferedImage empty = new PDFRenderer(Loader.loadPDF(new RandomAccessReadBuffer(getClass().getResourceAsStream("/test_empty.pdf")))).renderImageWithDPI(0, 300);
            BufferedImage processed = new PDFRenderer(Loader.loadPDF(outputBytes)).renderImageWithDPI(0, 300);

            assertNoPixelDifference(empty, processed);
        }
    }

    @Test
    public void checkTransformerEmptyReplacement() throws Exception {
        PDFTextLocations locations = new PDFTextLocations();
        locations.add(new PDFTextSearchLocation(MatchMode.REGEX, "###.*", s -> ""));

        try (PDDocument document = Loader.loadPDF(new RandomAccessReadBuffer(getClass().getResourceAsStream("/test.pdf")))) {

            PDFTextReplacer locator = new PDFTextReplacer(document, locations);

            locator.searchAndReplace();

            document.setAllSecurityToBeRemoved(true);
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            document.save(output);
            byte[] outputBytes = output.toByteArray();
            document.close();

            // compare
            BufferedImage empty = new PDFRenderer(Loader.loadPDF(new RandomAccessReadBuffer(getClass().getResourceAsStream("/test_empty.pdf")))).renderImageWithDPI(0, 300);
            BufferedImage processed = new PDFRenderer(Loader.loadPDF(outputBytes)).renderImageWithDPI(0, 300);

            assertNoPixelDifference(empty, processed);
        }
    }

    @Test
    public void checkTransformerNullReplacement() throws Exception {
        PDFTextLocations locations = new PDFTextLocations();
        locations.add(new PDFTextSearchLocation(MatchMode.REGEX, "###.*", s -> null));

        try (PDDocument document = Loader.loadPDF(new RandomAccessReadBuffer(getClass().getResourceAsStream("/test.pdf")))) {

            PDFTextReplacer locator = new PDFTextReplacer(document, locations);

            locator.searchAndReplace();

            document.setAllSecurityToBeRemoved(true);
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            document.save(output);
            byte[] outputBytes = output.toByteArray();
            document.close();

            // compare
            BufferedImage empty = new PDFRenderer(Loader.loadPDF(new RandomAccessReadBuffer(getClass().getResourceAsStream("/test_empty.pdf")))).renderImageWithDPI(0, 300);
            BufferedImage processed = new PDFRenderer(Loader.loadPDF(outputBytes)).renderImageWithDPI(0, 300);

            assertNoPixelDifference(empty, processed);
        }
    }

    /** Uses an embedded font so the rendered result does not depend on the fonts installed on the machine. */
    private static PDFTextSearchLocation dotInEmbeddedFont(String searchText) {
        PDFTextSearchLocation location = new PDFTextSearchLocation(searchText, ".");
        location.setFont(EMBEDDED_FONT);
        return location;
    }

    private void assertNoPixelDifference(BufferedImage empty, BufferedImage processed) {
        assertPixelDifference(empty, processed, 0L);
    }

    private void assertPixelDifference(BufferedImage empty, BufferedImage processed, long pixelDiff) {
        ImageComparator imageComparator = new ImageComparator(empty, processed);
        ImageComparator.Result difference = imageComparator.getDifference(false);
        System.out.println(difference);

        long pixelDifferenceCount = difference.getPixelDifferenceCount();
        if (writeOutImageOnFail && pixelDifferenceCount != pixelDiff) {
            try {
                File pdfreplacerFile = File.createTempFile("pdfreplacer", ".png");
                ImageIO.write(processed, "PNG", pdfreplacerFile);
                System.out.println("PNG written: " + pdfreplacerFile);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        assertThat(pixelDifferenceCount).isEqualTo(pixelDiff);
        if (pixelDiff <= 0L) {
            assertThat(difference.isDifferent()).isFalse();
        }
    }


}
