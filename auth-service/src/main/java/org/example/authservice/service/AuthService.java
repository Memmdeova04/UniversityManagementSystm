package org.example.authservice.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.authservice.dto.*;
import org.example.authservice.entity.Student;
import org.example.authservice.entity.Teacher;
import org.example.authservice.entity.User;
import org.example.authservice.exception.*;
import org.example.authservice.mapper.StudentMapper;
import org.example.authservice.mapper.TeacherMapper;
import org.example.authservice.mapper.UserMapper;
import org.example.authservice.repository.StudentRepository;
import org.example.authservice.repository.TeacherRepository;
import org.example.authservice.repository.UserRepository;
import org.example.authservice.security.JwtUtil;
import org.example.authservice.util.RoleType;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.kafka.core.KafkaTemplate;


import java.security.SecureRandom;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final UserMapper userMapper;
    private final StudentMapper studentMapper;
    private final TeacherMapper teacherMapper;
    private final KafkaTemplate<String, Object> kafkaTemplate;;


    // ==================== LOGIN (əvvəlki) ====================
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new UserNotFoundException("İstifadəçi tapılmadı!"));

        if (!user.isActive()) {
            throw new AccountDeactivatedException("Hesabınız deaktiv edilib. Adminlə əlaqə saxlayın.");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new InvalidCredentialsException("İstifadəçi adı və ya şifrə yanlışdır.");
        }

        // Əvvəlki kodda exception atılırdı — indi əvəzinə temp token veririk
        if (user.isPasswordResetRequired()) {
            String tempToken = jwtUtil.generateTempToken(user);
            return new LoginResponse(tempToken, null, true);
        }

        String accessToken = jwtUtil.generateAccessToken(user);
        String refreshToken = jwtUtil.generateRefreshToken(user);
        return new LoginResponse(accessToken, refreshToken, false);
    }

    // ==================== CHANGE PASSWORD ====================
    @Transactional
    public void changePassword(ChangePasswordRequest request, Long currentUserId) {
        User user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new UserNotFoundException("İstifadəçi tapılmadı!"));

        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new InvalidCredentialsException("Köhnə şifrə yanlışdır.");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setPasswordResetRequired(false); // şifrə dəyişdirildi, məcburiyyət aradan qalxdı
        userRepository.save(user);
    }

    // ==================== FORGOT PASSWORD ====================
    @Transactional
    public void forgotPassword(ForgotPasswordRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UserNotFoundException("Bu email ilə istifadəçi tapılmadı."));

        // Şifrə sıfırlama tokeni yaradılır (JWT və ya random token)
        String resetToken = UUID.randomUUID().toString(); // sadə random token
        // Tokeni user-də müvəqqəti saxlamaq olar, ya da ayrıca cədvəl. Sadəlik üçün user-da saxlayırıq:
        user.setResetToken(resetToken);
        user.setResetTokenExpiry(System.currentTimeMillis() + 3600000); // 1 saat
        userRepository.save(user);

        // Kafka event-i göndər (email xidməti üçün)
        Map<String, String> event = new HashMap<>();
        event.put("email", user.getEmail());
        event.put("token", resetToken);
        event.put("type", "PASSWORD_RESET");
        kafkaTemplate.send("email-notifications", event);
    }

    // ==================== RESET PASSWORD ====================
    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        User user = userRepository.findByResetToken(request.getToken())
                .orElseThrow(() -> new InvalidTokenException("Yanlış və ya vaxtı keçmiş token."));

        if (user.getResetTokenExpiry() < System.currentTimeMillis()) {
            throw new InvalidTokenException("Tokenin vaxtı keçib.");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setPasswordResetRequired(false);
        user.setResetToken(null);
        user.setResetTokenExpiry(null);
        userRepository.save(user);
    }

    // ==================== CREATE USER (ADMIN) ====================
    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        // İstifadəçi adı və email unikal olmalıdır
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new UserAlreadyExistsException("Bu istifadəçi adı artıq mövcuddur.");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new UserAlreadyExistsException("Bu email artıq qeydiyyatdan keçib.");
        }

        // Random şifrə yaradılır (one-time password)
        String rawPassword = generateRandomPassword(8);
        String encodedPassword = passwordEncoder.encode(rawPassword);

        User user = userMapper.mapToEntity(request);
        user.setPassword(encodedPassword);
        user.setActive(true);
        user.setPasswordResetRequired(true); // ilk girişdə dəyişməlidir
        user = userRepository.save(user);

        // Email göndərmək üçün Kafka event-i
        Map<String, String> event = new HashMap<>();
        event.put("email", user.getEmail());
        event.put("password", rawPassword);
        event.put("type", "WELCOME_NEW_USER");
        kafkaTemplate.send("email-notifications", event);

        return userMapper.mapToResponse(user);
    }

    // ==================== CREATE STUDENT ====================
    @Transactional
    public StudentResponse createStudent(CreateStudentRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new UserNotFoundException("İstifadəçi tapılmadı."));

        if (user.getRole() != RoleType.STUDENT) {
            throw new RuntimeException("Bu istifadəçi student rolunda deyil.");
        }

        Student student = new Student();
        student.setUser(user);
        student.setGroupId(request.getGroupId());
        student.setGpa(0.0);
        student = studentRepository.save(student);

        return studentMapper.mapToResponse(student);
    }

    // ==================== CREATE TEACHER ====================
    @Transactional
    public TeacherResponse createTeacher(CreateTeacherRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new UserNotFoundException("İstifadəçi tapılmadı."));

        if (user.getRole() != RoleType.TEACHER) {
            throw new RuntimeException("Bu istifadəçi teacher rolunda deyil.");
        }

        Teacher teacher = new Teacher();
        teacher.setUser(user);
        teacher = teacherRepository.save(teacher);

        return teacherMapper.mapToResponse(teacher);
    }

    // ==================== GET USER, STUDENT, TEACHER ====================
    public UserResponse getUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("İstifadəçi tapılmadı."));
        return userMapper.mapToResponse(user);
    }

    public StudentResponse getStudent(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Student tapılmadı."));
        return studentMapper.mapToResponse(student);
    }

    public TeacherResponse getTeacher(Long id) {
        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Teacher tapılmadı."));
        return teacherMapper.mapToResponse(teacher);
    }

    // ==================== TOGGLE ACTIVE ====================
    @Transactional
    public void toggleActive(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("İstifadəçi tapılmadı."));
        user.setActive(!user.isActive());
        userRepository.save(user);
    }

    // ==================== RANDOM PASSWORD GENERATOR ====================
    private String generateRandomPassword(int length) {
        SecureRandom random = new SecureRandom();
        byte[] bytes = new byte[length];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes).substring(0, length);
    }
    @Transactional
    public void updateStudentGpa(Long studentId, Double gpa) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student tapılmadı."));
        student.setGpa(gpa);
        studentRepository.save(student);
    }
    // AuthService-də:
    public List<StudentResponse> getStudentsByGroupId(Long groupId) {
        return studentRepository.findAllByGroupId(groupId)
                .stream()
                .map(studentMapper::mapToResponse)
                .collect(Collectors.toList());
    }
}