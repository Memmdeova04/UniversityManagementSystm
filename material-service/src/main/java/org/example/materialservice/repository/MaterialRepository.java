package org.example.materialservice.repository;



import org.example.materialservice.entity.Material;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MaterialRepository extends JpaRepository<Material, Long> {
    List<Material> findBySubjectId(Long subjectId);
    List<Material> findByTeacherId(Long teacherId);
}