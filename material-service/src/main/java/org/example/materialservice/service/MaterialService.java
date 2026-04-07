package org.example.materialservice.service;



import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.materialservice.client.AcademicServiceClient;
import org.example.materialservice.client.AuthServiceClient;
import org.example.materialservice.dto.MaterialResponse;
import org.example.materialservice.dto.StudentDto;
import org.example.materialservice.dto.SubjectDto;
import org.example.materialservice.dto.TeacherDto;
import org.example.materialservice.entity.Material;
import org.example.materialservice.exception.MaterialNotFoundException;
import org.example.materialservice.repository.MaterialRepository;
import org.example.materialservice.util.MaterialType;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class MaterialService {

    private final MaterialRepository materialRepository;
    private final MinioService minioService;
    private final AuthServiceClient authServiceClient;
    private final AcademicServiceClient academicServiceClient;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    // ==================== FAYL YÜKLƏ ====================
    @Transactional
    public MaterialResponse uploadMaterial(Long subjectId,
                                           Long teacherId,Long groupId,
                                           String description,
                                           MultipartFile file) {
        String fileName = minioService.uploadFile(file);
        String fileUrl = minioService.getFileUrl(fileName);

        Material material = new Material();
        material.setSubjectId(subjectId);
        material.setTeacherId(teacherId);
        material.setGroupId(groupId);
        material.setFileName(file.getOriginalFilename());
        material.setFileUrl(fileName); // MinIO-da saxlanılan ad
        material.setType(detectType(file.getOriginalFilename()));
        material.setDescription(description);
        material = materialRepository.save(material);

        // Kafka notification göndər
        sendMaterialNotification(material);

        MaterialResponse response = enrichResponse(material);
        response.setFileUrl(fileUrl); // download üçün presigned URL
        return response;
    }

    // ==================== LİNK ƏLAVƏ ET ====================
    @Transactional
    public MaterialResponse addLink(Long subjectId,
                                    Long teacherId,
                                    Long groupId,
                                    String link,
                                    String description) {
        Material material = new Material();
        material.setSubjectId(subjectId);
        material.setTeacherId(teacherId);
        material.setFileName(link);
        material.setFileUrl(link);
        material.setGroupId(groupId);
        material.setType(MaterialType.LINK);
        material.setDescription(description);
        material = materialRepository.save(material);

        sendMaterialNotification(material);
        return enrichResponse(material);
    }

    // ==================== GET BY ID ====================
    public MaterialResponse getMaterial(Long id) {
        Material material = materialRepository.findById(id)
                .orElseThrow(() -> new MaterialNotFoundException("Material tapılmadı, id: " + id));

        MaterialResponse response = enrichResponse(material);

        // Fayl isə presigned URL yenilə
        if (material.getType() != MaterialType.LINK) {
            response.setFileUrl(minioService.getFileUrl(material.getFileUrl()));
        }
        return response;
    }

    // ==================== GET BY SUBJECT ====================
    public List<MaterialResponse> getMaterialsBySubject(Long subjectId) {
        return materialRepository.findBySubjectId(subjectId)
                .stream()
                .map(m -> {
                    MaterialResponse r = enrichResponse(m);
                    if (m.getType() != MaterialType.LINK) {
                        r.setFileUrl(minioService.getFileUrl(m.getFileUrl()));
                    }
                    return r;
                })
                .collect(Collectors.toList());
    }

    // ==================== GET BY TEACHER ====================
    public List<MaterialResponse> getMaterialsByTeacher(Long teacherId) {
        return materialRepository.findByTeacherId(teacherId)
                .stream()
                .map(m -> {
                    MaterialResponse r = enrichResponse(m);
                    if (m.getType() != MaterialType.LINK) {
                        r.setFileUrl(minioService.getFileUrl(m.getFileUrl()));
                    }
                    return r;
                })
                .collect(Collectors.toList());
    }

    // ==================== SİL ====================
    @Transactional
    public void deleteMaterial(Long id) {
        Material material = materialRepository.findById(id)
                .orElseThrow(() -> new MaterialNotFoundException("Material tapılmadı, id: " + id));

        if (material.getType() != MaterialType.LINK) {
            minioService.deleteFile(material.getFileUrl());
        }
        materialRepository.deleteById(id);
        log.info("Material silindi, id: {}", id);
    }

    // ==================== ENRICH RESPONSE ====================
    private MaterialResponse enrichResponse(Material material) {
        MaterialResponse response = new MaterialResponse();
        response.setId(material.getId());
        response.setSubjectId(material.getSubjectId());
        response.setTeacherId(material.getTeacherId());
        response.setFileName(material.getFileName());
        response.setFileUrl(material.getFileUrl());
        response.setType(material.getType());
        response.setDescription(material.getDescription());
        response.setCreatedAt(material.getCreatedAt());

        try {
            SubjectDto subject = academicServiceClient.getSubjectById(material.getSubjectId());
            response.setSubjectName(subject.getName());
        } catch (Exception e) {
            log.warn("Subject məlumatı alına bilmədi: {}", e.getMessage());
        }

        try {
            TeacherDto teacher = authServiceClient.getTeacherById(material.getTeacherId());
            response.setTeacherName(teacher.getFirstName() + " " + teacher.getLastName());
        } catch (Exception e) {
            log.warn("Teacher məlumatı alına bilmədi: {}", e.getMessage());
        }

        return response;
    }

    // ==================== TİP TƏYİN ET ====================
    private MaterialType detectType(String fileName) {
        if (fileName == null) return MaterialType.DOC;
        String lower = fileName.toLowerCase();
        if (lower.endsWith(".pdf")) return MaterialType.PDF;
        if (lower.endsWith(".ppt") || lower.endsWith(".pptx")) return MaterialType.PPT;
        return MaterialType.DOC;
    }

    // ==================== KAFKA ====================
// ==================== KAFKA ====================
    private void sendMaterialNotification(Material material) {
        try {
            SubjectDto subject = academicServiceClient.getSubjectById(material.getSubjectId());

            List<StudentDto> students = authServiceClient
                    .getStudentsByGroupId(material.getGroupId());

            for (StudentDto student : students) {
                Map<String, String> event = new HashMap<>();
                event.put("type", "NEW_MATERIAL");
                event.put("email", student.getEmail());
                event.put("subjectId", material.getSubjectId().toString());
                event.put("subjectName", subject.getName());
                event.put("materialName", material.getFileName());
                kafkaTemplate.send("material-notifications", event);
            }

            log.info("Material notifications göndərildi - subjectId: {}",
                    material.getSubjectId());
        } catch (Exception e) {
            log.warn("Material notification göndərilə bilmədi: {}", e.getMessage());
        }
    }
}
