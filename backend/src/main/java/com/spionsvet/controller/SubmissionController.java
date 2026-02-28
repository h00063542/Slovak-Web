package com.spionsvet.controller;

import com.spionsvet.dto.ApiResponse;
import com.spionsvet.dto.submission.SubmissionRequest;
import com.spionsvet.dto.submission.SubmissionResponse;
import com.spionsvet.entity.SubmissionRecord;
import com.spionsvet.repository.UserRepository;
import com.spionsvet.service.SubmissionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

/**
 * 提交控制器
 *
 * @author SpionSvet Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/submissions")
public class SubmissionController {

    private final SubmissionService submissionService;
    private final UserRepository userRepository;

    public SubmissionController(
            SubmissionService submissionService,
            UserRepository userRepository) {
        this.submissionService = submissionService;
        this.userRepository = userRepository;
    }

    /**
     * 提交购物清单
     */
    @PostMapping
    public ResponseEntity<ApiResponse<SubmissionResponse>> submit(
            @Valid @RequestBody SubmissionRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = getUserIdFromUserDetails(userDetails);

        SubmissionRecord record = submissionService.submitShoppingList(
                request.getShoppingListId(),
                userId,
                request.getSubmissionName(),
                request.getFormat()
        );

        SubmissionResponse response = new SubmissionResponse(
                record.getReferenceId(),
                "/api/submissions/" + record.getId() + "/download"
        );

        return ResponseEntity.ok(ApiResponse.success("提交成功", response));
    }

    /**
     * 获取当前用户的提交记录
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<SubmissionRecord>>> getSubmissions(
            @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = getUserIdFromUserDetails(userDetails);
        List<SubmissionRecord> records = submissionService.getUserSubmissions(userId);
        return ResponseEntity.ok(ApiResponse.success(records));
    }

    /**
     * 获取提交记录详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<SubmissionRecord>> getSubmission(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = getUserIdFromUserDetails(userDetails);
        SubmissionRecord record = submissionService.getSubmission(id, userId);
        return ResponseEntity.ok(ApiResponse.success(record));
    }

    /**
     * 下载提交文件
     */
    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> download(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) throws IOException {
        Long userId = getUserIdFromUserDetails(userDetails);

        byte[] fileContent = submissionService.generateDownloadFile(id, userId);
        String fileName = submissionService.getFileName(id, userId);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .contentType(getMediaType(fileName))
                .body(fileContent);
    }

    /**
     * 根据文件扩展名获取媒体类型
     */
    private MediaType getMediaType(String fileName) {
        if (fileName.endsWith(".xlsx")) {
            return MediaType.APPLICATION_OCTET_STREAM;
        } else if (fileName.endsWith(".csv")) {
            return MediaType.parseMediaType("text/csv; charset=UTF-8");
        }
        return MediaType.APPLICATION_OCTET_STREAM;
    }

    /**
     * 从 UserDetails 获取用户 ID
     */
    private Long getUserIdFromUserDetails(UserDetails userDetails) {
        String username = userDetails.getUsername();
        return userRepository.findByUsernameAndStatusNotDeleted(username)
                .orElseThrow(() -> new RuntimeException("用户不存在"))
                .getId();
    }
}
