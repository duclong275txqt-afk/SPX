package com.spx.truckplanner.controller;

import com.spx.truckplanner.model.TruckPlanResult;
import com.spx.truckplanner.service.TruckPlanService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

@Controller
public class TruckPlannerController {

    private final TruckPlanService truckPlanService;

    public TruckPlannerController(TruckPlanService truckPlanService) {
        this.truckPlanService = truckPlanService;
    }

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @PostMapping("/upload")
    public String uploadExcel(@RequestParam("file") MultipartFile file, Model model, HttpSession session) {
        try {
            TruckPlanResult result = truckPlanService.planFromExcel(file.getInputStream());
            session.setAttribute("truckPlanResult", result);
            model.addAttribute("result", result);
            return "result";
        } catch (Exception ex) {
            model.addAttribute("error", "Không thể xử lý file: " + ex.getMessage());
            return "index";
        }
    }

    @GetMapping("/download")
    public ResponseEntity<byte[]> downloadExcel(HttpSession session) {
        TruckPlanResult result = (TruckPlanResult) session.getAttribute("truckPlanResult");
        if (result == null) {
            return ResponseEntity.badRequest().body(new byte[0]);
        }
        try {
            byte[] bytes = truckPlanService.createExcel(result);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=SPX_Truck_Plan_Final.xlsx")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(bytes);
        } catch (Exception ex) {
            return ResponseEntity.internalServerError().body(new byte[0]);
        }
    }
}
