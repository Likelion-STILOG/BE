package com.stilog.be.work;

import static com.stilog.be.avatar.AvatarService.startsWith;

import com.stilog.be.global.error.ApiException;
import com.stilog.be.global.error.ErrorCode;
import com.stilog.be.global.security.LoginUserId;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.springframework.http.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class AttachmentController {
    private final WorkService works;
    private final AttachmentRepository files;

    AttachmentController(WorkService works, AttachmentRepository files) {
        this.works = works;
        this.files = files;
    }

    @GetMapping("/api/works/{workId}/files")
    public List<AttachmentInfo> list(@LoginUserId Long userId, @PathVariable Long workId) {
        works.getWork(userId, workId);
        return files.listFiles(workId);
    }

    @PostMapping(value = "/api/works/{workId}/files", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public AttachmentInfo upload(@LoginUserId Long userId, @PathVariable Long workId,
                                 @RequestPart("file") MultipartFile file) throws IOException {
        String name = file.getOriginalFilename();
        if (name == null || name.isBlank() || name.length() > 180 || file.getSize() > 5242880
                || name.matches("(?s).*[\\\\/\":;\\p{Cntrl}].*")) {
            throw new ApiException(ErrorCode.INVALID_ATTACHMENT);
        }
        byte[] data = file.getBytes();
        String type;
        if (startsWith(data, '%','P','D','F','-') && name.matches("(?i).+\\.pdf")) {
            type = MediaType.APPLICATION_PDF_VALUE;
        } else if (startsWith(data, 255,216,255) && name.matches("(?i).+\\.jpe?g")) {
            type = MediaType.IMAGE_JPEG_VALUE;
        } else if (startsWith(data, 137,80,78,71,13,10,26,10) && name.matches("(?i).+\\.png")) {
            type = MediaType.IMAGE_PNG_VALUE;
        } else {
            throw new ApiException(ErrorCode.INVALID_ATTACHMENT);
        }
        Work work = works.lockOwned(userId, workId);
        Attachment saved = files.save(new Attachment(work, name, type, data));
        return new AttachmentInfo(saved.id, name, type, data.length);
    }

    @GetMapping("/api/files/{id}")
    public ResponseEntity<byte[]> download(@LoginUserId Long userId, @PathVariable Long id) {
        Attachment file = owned(userId, id);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(file.filename, StandardCharsets.UTF_8).build().toString())
                .contentType(MediaType.APPLICATION_OCTET_STREAM).body(file.data);
    }

    @DeleteMapping("/api/files/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void delete(@LoginUserId Long userId, @PathVariable Long id) {
        files.delete(owned(userId, id));
    }

    private Attachment owned(Long userId, Long id) {
        return files.findByIdAndWorkUserId(id, userId).orElseThrow(() -> new ApiException(ErrorCode.FILE_NOT_FOUND));
    }
}
