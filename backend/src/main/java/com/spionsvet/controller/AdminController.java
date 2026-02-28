package com.spionsvet.controller;

import com.spionsvet.dto.ApiResponse;
import com.spionsvet.entity.SubmissionRecord;
import com.spionsvet.entity.User;
import com.spionsvet.repository.UserRepository;
import com.spionsvet.service.AdminService;
import com.spionsvet.service.SubmissionService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 管理员控制器
 *
 * @author SpionSvet Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final SubmissionService submissionService;
    private final AdminService adminService;
    private final UserRepository userRepository;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public AdminController(
            SubmissionService submissionService,
            AdminService adminService,
            UserRepository userRepository) {
        this.submissionService = submissionService;
        this.adminService = adminService;
        this.userRepository = userRepository;
    }

    /**
     * 获取所有提交记录（管理员分页）
     */
    @GetMapping("/submissions")
    public ResponseEntity<ApiResponse<Page<SubmissionRecord>>> getSubmissions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String referenceId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("submittedAt").descending());

        LocalDateTime start = parseDate(startDate);
        LocalDateTime end = parseEndDate(endDate);

        Page<SubmissionRecord> submissions = submissionService.getSubmissionsForAdminPaged(
                referenceId, start, end, pageable);

        return ResponseEntity.ok(ApiResponse.success(submissions));
    }

    /**
     * 下载提交文件（管理员）
     */
    @GetMapping("/submissions/{id}/download")
    public ResponseEntity<byte[]> downloadSubmission(@PathVariable Long id) throws IOException {
        SubmissionRecord record = submissionService.getSubmissionForAdmin(id);
        byte[] fileContent = submissionService.generateDownloadFileForAdmin(id);
        String fileName = getFileName(record);

        return ResponseEntity.ok()
                .header(org.springframework.http.HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .contentType(getMediaType(fileName))
                .body(fileContent);
    }

    // =============================================================================
    // 用户管理端点
    // =============================================================================

    /**
     * 获取所有用户（分页）
     */
    @GetMapping("/users")
    public ResponseEntity<ApiResponse<Page<User>>> getUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String keyword
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        Page<User> users = keyword != null
                ? adminService.searchUsers(keyword, pageable)
                : adminService.getAllUsers(pageable);
        return ResponseEntity.ok(ApiResponse.success(users));
    }

    /**
     * 根据 ID 获取用户
     */
    @GetMapping("/users/{id}")
    public ResponseEntity<ApiResponse<User>> getUser(@PathVariable Long id) {
        User user = adminService.getUserById(id);
        return ResponseEntity.ok(ApiResponse.success(user));
    }

    /**
     * 创建用户
     */
    @PostMapping("/users")
    public ResponseEntity<ApiResponse<User>> createUser(@RequestBody CreateUserRequest request) {
        User user = adminService.createUser(request.username(), request.password(), request.role());
        return ResponseEntity.ok(ApiResponse.success("用户创建成功", user));
    }

    /**
     * 更新用户
     */
    @PutMapping("/users/{id}")
    public ResponseEntity<ApiResponse<User>> updateUser(
            @PathVariable Long id,
            @RequestBody UpdateUserRequest request) {
        User user = adminService.updateUser(
                id,
                request.password(),
                request.role(),
                request.status()
        );
        return ResponseEntity.ok(ApiResponse.success("用户更新成功", user));
    }

    /**
     * 删除用户（软删除）
     */
    @DeleteMapping("/users/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long id) {
        adminService.deleteUser(id);
        return ResponseEntity.ok(ApiResponse.success("用户已删除"));
    }

    /**
     * 重置用户密码
     */
    @PostMapping("/users/{id}/reset-password")
    public ResponseEntity<ApiResponse<Void>> resetPassword(
            @PathVariable Long id,
            @RequestBody ResetPasswordRequest request) {
        adminService.resetPassword(id, request.newPassword());
        return ResponseEntity.ok(ApiResponse.success("密码已重置"));
    }

    /**
     * 锁定/解锁用户
     */
    @PostMapping("/users/{id}/toggle-lock")
    public ResponseEntity<ApiResponse<Void>> toggleUserLock(
            @PathVariable Long id,
            @RequestBody ToggleLockRequest request) {
        adminService.toggleUserLock(id, request.locked());
        return ResponseEntity.ok(ApiResponse.success(request.locked() ? "用户已锁定" : "用户已解锁"));
    }

    // =============================================================================
    // 内部类
    // =============================================================================

    public record CreateUserRequest(String username, String password, String role) {}
    public record UpdateUserRequest(String password, String role, String status) {}
    public record ResetPasswordRequest(String newPassword) {}
    public record ToggleLockRequest(boolean locked) {}

    // =============================================================================
    // 私有方法
    // =============================================================================

    /**
     * 解析日期字符串
     */
    private LocalDateTime parseDate(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(dateStr, DATE_FORMATTER).atStartOfDay();
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 解析结束日期（包含当天结束时间）
     */
    private LocalDateTime parseEndDate(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(dateStr, DATE_FORMATTER).plusDays(1).atStartOfDay();
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 获取文件名
     */
    private String getFileName(SubmissionRecord record) {
        String extension = switch (record.getFormat()) {
            case "EXCEL" -> "xlsx";
            case "CSV" -> "csv";
            default -> "txt";
        };
        return "%s_%s.%s".formatted(
                record.getReferenceId(),
                record.getName().replaceAll("[^a-zA-Z0-9\\u4e00-\\u9fa5]", "_"),
                extension
        );
    }

    /**
     * 获取媒体类型
     */
    private org.springframework.http.MediaType getMediaType(String fileName) {
        if (fileName.endsWith(".xlsx")) {
            return org.springframework.http.MediaType.APPLICATION_OCTET_STREAM;
        } else if (fileName.endsWith(".csv")) {
            return org.springframework.http.MediaType.parseMediaType("text/csv; charset=UTF-8");
        }
        return org.springframework.http.MediaType.APPLICATION_OCTET_STREAM;
    }

    /**
     * 获取当前管理员用户 ID
     */
    private Long getCurrentAdminId() {
        return userRepository.findById(1L).map(User::getId).orElse(1L);
    }
}
