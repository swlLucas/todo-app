package com.todo.controller;

import com.todo.dto.ApiResponse;
import com.todo.dto.InviteCodeDto;
import com.todo.security.SecurityUtils;
import com.todo.service.InviteCodeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/invite-codes")
@RequiredArgsConstructor
public class InviteCodeController {

    private final InviteCodeService inviteCodeService;

    @GetMapping
    public ApiResponse<List<InviteCodeDto.CodeInfo>> list() {
        return ApiResponse.success(inviteCodeService.listAll());
    }

    @PostMapping("/generate")
    public ApiResponse<List<InviteCodeDto.CodeInfo>> generate(
            @RequestBody InviteCodeDto.GenerateRequest req) {
        return ApiResponse.success("邀请码已生成",
                inviteCodeService.generate(SecurityUtils.currentUserId(), req));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> revoke(@PathVariable Long id) {
        inviteCodeService.revoke(id);
        return ApiResponse.success("邀请码已撤销", null);
    }
}
