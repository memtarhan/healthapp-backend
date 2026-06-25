package com.wellcalm.report.controller;

import com.wellcalm.common.dto.MobileCrashLogDTO;
import com.wellcalm.report.service.MobileCrashLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports/crash-logs")
@RequiredArgsConstructor
public class MobileCrashLogController {

    private final MobileCrashLogService service;

    @PostMapping
    public ResponseEntity<MobileCrashLogDTO> logCrash(@RequestBody MobileCrashLogDTO dto) {
        return new ResponseEntity<>(service.saveCrashLog(dto), HttpStatus.CREATED);
    }
}
