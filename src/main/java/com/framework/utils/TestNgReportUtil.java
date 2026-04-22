package com.framework.utils;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.File;
import java.math.BigDecimal;
import java.math.RoundingMode;

public final class TestNgReportUtil {

    private TestNgReportUtil() {
    }

    public static ResultSummary parse(String filePath) {
        try {
            File file = new File(filePath);
            if (!file.exists()) {
                throw new IllegalArgumentException("Report file not found: " + filePath);
            }

            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(file);
            document.getDocumentElement().normalize();

            NodeList nodeList = document.getElementsByTagName("test-method");
            int passed = 0;
            int failed = 0;
            int skipped = 0;

            for (int i = 0; i < nodeList.getLength(); i++) {
                Element element = (Element) nodeList.item(i);
                String isConfig = element.getAttribute("is-config");
                if ("true".equalsIgnoreCase(isConfig)) {
                    continue;
                }

                String status = element.getAttribute("status");
                switch (status) {
                    case "PASS" -> passed++;
                    case "FAIL" -> failed++;
                    case "SKIP" -> skipped++;
                    default -> {
                    }
                }
            }

            int total = passed + failed + skipped;
            if (total == 0) {
                throw new IllegalStateException("No executable test methods found in report: " + filePath);
            }

            BigDecimal passPercentage = BigDecimal.valueOf(passed * 100.0 / total)
                    .setScale(2, RoundingMode.HALF_UP);

            return new ResultSummary(passed, failed, skipped, total, passPercentage);
        } catch (Exception e) {
            throw new RuntimeException("Unable to parse TestNG report", e);
        }
    }

    public record ResultSummary(int passed, int failed, int skipped, int total, BigDecimal passPercentage) {
    }
}
