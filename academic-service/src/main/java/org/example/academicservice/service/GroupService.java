package org.example.academicservice.service;


import lombok.RequiredArgsConstructor;
import org.example.academicservice.dto.CreateGroupRequest;
import org.example.academicservice.dto.GroupResponse;
import org.example.academicservice.entity.Group;
import org.example.academicservice.exception.GroupAlreadyExistsException; // yeni import
import org.example.academicservice.exception.GroupNotFoundException;
import org.example.academicservice.mapper.GroupMapper;
import org.example.academicservice.repository.GroupRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GroupService {
    private final GroupRepository groupRepository;
    private final GroupMapper groupMapper;

    public GroupResponse createGroup(CreateGroupRequest request) {
        // name unikal olmalıdır
        if (groupRepository.findByName(request.getName()).isPresent()) {
            throw new GroupAlreadyExistsException("Bu adda grup mövcuddur");
        }
        Group group = new Group();
        group.setName(request.getName());
        group = groupRepository.save(group);
        return groupMapper.toResponse(group);
    }

    public List<GroupResponse> getAllGroups() {
        return groupRepository.findAll().stream()
                .map(groupMapper::toResponse)
                .collect(Collectors.toList());
    }

    public GroupResponse getGroup(Long id) {
        Group group = groupRepository.findById(id)
                .orElseThrow(() -> new GroupNotFoundException("Qrup tapılmadı"));
        return groupMapper.toResponse(group);
    }
}