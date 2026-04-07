package org.example.materialservice.entity;



import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.example.materialservice.util.MaterialType;

@Entity
@Table(name = "materials")
@Getter
@Setter
public class Material extends BaseEntity {

    @Column(nullable = false)
    private Long subjectId;

    @Column(nullable = false)
    private Long teacherId;

    @Column(nullable = false)
    private String fileName;

    // MinIO-dakı fayl yolu və ya link
    @Column(nullable = false, columnDefinition = "TEXT")
    private String fileUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MaterialType type;

    @Column(columnDefinition = "TEXT")
    private String description;
    @Column
    private Long groupId;

}