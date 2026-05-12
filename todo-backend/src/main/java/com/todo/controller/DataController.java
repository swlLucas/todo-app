package com.todo.controller;

import com.todo.dto.ApiResponse;
import com.todo.dto.DataDto;
import com.todo.security.SecurityUtils;
import com.todo.service.DataService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/data")
@RequiredArgsConstructor
public class DataController {

    private final DataService dataService;

    @GetMapping("/export/json")
    public ApiResponse<DataDto.JsonExport> exportJson() {
        return ApiResponse.success(dataService.exportJson(SecurityUtils.currentUserId()));
    }

    @PostMapping("/import/json")
    public ApiResponse<DataDto.ImportResult> importJson(@RequestBody DataDto.JsonExport data) {
        return ApiResponse.success("导入完成",
                dataService.importJson(SecurityUtils.currentUserId(), data));
    }
}
