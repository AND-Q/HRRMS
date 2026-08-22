package com.hrrms.resume.service;

import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.hwpf.HWPFDocument;
import org.apache.poi.hwpf.extractor.WordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

/**
 * 文件解析服务
 *
 * @author Zhengyang
 * @since 2025-7-7
 */
@Slf4j
@Service
public class FileParserService {

    /**
     * 从上传的文件中提取文本内容
     *
     * @param file 上传的文件
     * @return 提取的文本内容
     * @throws IOException 文件读取异常
     */
    public String extractTextFromFile(MultipartFile file) throws IOException {
        String filename = file.getOriginalFilename();
        if (filename == null) {
            throw new IllegalArgumentException("Invalid file name");
        }

        log.info("开始提取文件文本: {}", filename);

        if (filename.toLowerCase().endsWith(".pdf")) {
            return extractTextFromPDF(file);
        } else if (filename.toLowerCase().endsWith(".docx")) {
            return extractTextFromDOCX(file);
        } else if (filename.toLowerCase().endsWith(".doc")) {
            return extractTextFromDOC(file);
        } else {
            throw new IllegalArgumentException("Unsupported file format. Only PDF supported.");
        }
    }

    /**
     * 从PDF文件提取文本
     */
    private String extractTextFromPDF(MultipartFile file) throws IOException {
        try (PDDocument doc = PDDocument.load(file.getInputStream())) {
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(doc);
            log.info("PDF文本提取成功，长度: {}", text.length());
            return text;
        }
    }

    /**
     * 从DOCX文件提取文本
     */
    private String extractTextFromDOCX(MultipartFile file) throws IOException {
        try (XWPFDocument doc = new XWPFDocument(file.getInputStream());
             XWPFWordExtractor extractor = new XWPFWordExtractor(doc)) {
            String text = extractor.getText();
            log.info("DOCX文本提取成功，长度: {}", text.length());
            return text;
        }
    }

    /**
     * 从DOC文件提取文本
     */
    private String extractTextFromDOC(MultipartFile file) throws IOException {
        try (HWPFDocument doc = new HWPFDocument(file.getInputStream());
             WordExtractor extractor = new WordExtractor(doc)) {
            String text = extractor.getText();
            log.info("DOC文本提取成功，长度: {}", text.length());
            return text;
        }
    }

    /**
     * 从本地文件中提取文本内容
     *
     * @param file 本地文件
     * @return 提取的文本内容
     * @throws IOException 文件读取异常
     */
    public String extractTextFromFile(File file) throws IOException {
        String filename = file.getName();
        log.info("开始提取本地文件文本: {}", filename);

        if (filename.toLowerCase().endsWith(".pdf")) {
            return extractTextFromPDF(file);//只用到了这个

        } else if (filename.toLowerCase().endsWith(".docx")) {
            return extractTextFromDOCX(file);
        } else if (filename.toLowerCase().endsWith(".doc")) {
            return extractTextFromDOC(file);
        } else {
            throw new IllegalArgumentException("Unsupported file format. Only PDF, DOC, DOCX are supported.");
        }
    }

    /**
     * 检查文件类型是否支持
     *
     * @param filename 文件名
     * @return 是否支持
     */
    public boolean isSupportedFileType(String filename) {
        if (filename == null) {
            return false;
        }

        String lowerName = filename.toLowerCase();
        return lowerName.endsWith(".pdf") ||
                lowerName.endsWith(".doc") ||
                lowerName.endsWith(".docx");
    }

    // 处理File对象的私有方法
    // Apache PDFBox
    private String extractTextFromPDF(File file) throws IOException {
        try (PDDocument doc = PDDocument.load(file)) {
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(doc);
            log.info("PDF文本提取成功，长度: {}", text.length());
            return text;
        }
    }

    private String extractTextFromDOCX(File file) throws IOException {
        try (FileInputStream fis = new FileInputStream(file);
             XWPFDocument doc = new XWPFDocument(fis);
             XWPFWordExtractor extractor = new XWPFWordExtractor(doc)) {
            String text = extractor.getText();
            log.info("DOCX文本提取成功，长度: {}", text.length());
            return text;
        }
    }

    private String extractTextFromDOC(File file) throws IOException {
        try (FileInputStream fis = new FileInputStream(file);
             HWPFDocument doc = new HWPFDocument(fis);
             WordExtractor extractor = new WordExtractor(doc)) {
            String text = extractor.getText();
            log.info("DOC文本提取成功，长度: {}", text.length());
            return text;
        }
    }
}
