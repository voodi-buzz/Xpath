
package com.example.webscanner;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/api")
public class ScanController {

    @Autowired
    private WebScannerService scannerService;

    public static class ScanRequest {
        public String url;
        public long waitMillis = 2000;
    }

    @PostMapping("/scan")
    public ResponseEntity<InputStreamResource> scan(@RequestBody ScanRequest req) throws Exception {

        List<ElementInfo> list = scannerService.scan(req.url, req.waitMillis);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Workbook wb = new XSSFWorkbook();
        Sheet sh = wb.createSheet("elements");

        String[] cols = {"S.No","Tag","XPath","ID","Class","Name","Href/Src","Text"};

        Row header = sh.createRow(0);
        for(int i=0;i<cols.length;i++) header.createCell(i).setCellValue(cols[i]);

        int r=1;
        for(int i=0;i<list.size();i++){
            Row row = sh.createRow(r++);
            ElementInfo e = list.get(i);
            row.createCell(0).setCellValue(i+1);
            row.createCell(1).setCellValue(e.getTag());
            row.createCell(2).setCellValue(e.getXpath());
            row.createCell(3).setCellValue(e.getId());
            row.createCell(4).setCellValue(e.getClassName());
            row.createCell(5).setCellValue(e.getName());
            row.createCell(6).setCellValue(e.getHrefOrSrc());
            row.createCell(7).setCellValue(e.getText());
        }

        wb.write(baos);
        wb.close();

        InputStreamResource res = new InputStreamResource(new ByteArrayInputStream(baos.toByteArray()));
        String fname = "scan_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".xlsx";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + fname)
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(res);
    }
}
