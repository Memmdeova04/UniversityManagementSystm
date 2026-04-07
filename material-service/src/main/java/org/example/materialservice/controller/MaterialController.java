package org.example.materialservice.controller;

import lombok.RequiredArgsConstructor;
import org.example.materialservice.dto.MaterialResponse;
import org.example.materialservice.service.MaterialService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/materials")
@RequiredArgsConstructor
public class MaterialController {

    private final MaterialService materialService;

    @PostMapping("/link")
    public ResponseEntity<MaterialResponse> addLink(
            @RequestParam Long subjectId,
            @RequestParam Long teacherId,
            @RequestParam Long groupId,
            @RequestParam String link,
            @RequestParam(required = false) String description) {
        return ResponseEntity.ok(materialService.addLink(subjectId, teacherId, groupId, link, description));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MaterialResponse> getMaterial(@PathVariable Long id) {
        return ResponseEntity.ok(materialService.getMaterial(id));
    }

    @GetMapping("/subject/{subjectId}")
    public ResponseEntity<List<MaterialResponse>> getMaterialsBySubject(@PathVariable Long subjectId) {
        return ResponseEntity.ok(materialService.getMaterialsBySubject(subjectId));
    }

    @GetMapping("/teacher/{teacherId}")
    public ResponseEntity<List<MaterialResponse>> getMaterialsByTeacher(@PathVariable Long teacherId) {
        return ResponseEntity.ok(materialService.getMaterialsByTeacher(teacherId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMaterial(@PathVariable Long id) {
        materialService.deleteMaterial(id);
        return ResponseEntity.noContent().build();
    }
    // MaterialController-də:
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<MaterialResponse> uploadMaterial(
            @RequestParam Long subjectId,
            @RequestParam Long teacherId,
            @RequestParam Long groupId,
            @RequestParam(required = false) String description,
            @RequestPart MultipartFile file) {
        return ResponseEntity.ok(
                materialService.uploadMaterial(subjectId, teacherId, groupId, description, file));
    }
}
