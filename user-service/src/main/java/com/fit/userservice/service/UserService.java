package com.fit.userservice.service;

import com.fit.userservice.constant.PredefinedRole;
import com.fit.userservice.constant.UserLevel;
import com.fit.userservice.dto.request.UserCreationRequest;
import com.fit.userservice.dto.request.UserUpdateRequest;
import com.fit.userservice.dto.response.PageResponse;
import com.fit.userservice.dto.response.UserResponse;
import com.fit.userservice.entity.Role;
import com.fit.userservice.entity.User;
import com.fit.userservice.exception.AppException;
import com.fit.userservice.exception.ErrorCode;
import com.fit.userservice.mapper.UserMapper;
import com.fit.userservice.repository.RoleRepository;
import com.fit.userservice.repository.UserReponsitory;
import jakarta.transaction.Transactional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class UserService {
    UserReponsitory userReponsitory;
    RoleRepository roleRepository;
    UserMapper userMapper;
    PasswordEncoder  passwordEncoder;


    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public UserResponse createUser(UserCreationRequest request){
        if(userReponsitory.existsByUsername(request.getUsername())){
            throw new AppException(ErrorCode.USER_EXISTED);
        }
        if(userReponsitory.existsByEmail(request.getEmail())){
            throw  new AppException(ErrorCode.EMAIL_EXISTED);
        }
        User user = userMapper.toUser(request);
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        // Mặc định đặt UserLevel là UNDETERMINED khi tạo user mới
        user.setUserLevel(UserLevel.UNDETERMINED);

        HashSet<Role> roles = new HashSet<>();
        roleRepository.findByName(PredefinedRole.LEARNER_ROLE).ifPresent(role -> {

            roles.add(role);
        });
        
        if (roles.isEmpty()) {
            log.warn("LEARNER role not found! User will be created without any roles.");
        }
        
        user.setRoles(roles);
        User savedUser=userReponsitory.save(user);
        return userMapper.toUserResponse(userReponsitory.save(savedUser));
    }

    public List<UserResponse> getUsers() {
        log.info("In method get Users");
        return userReponsitory.findAll().stream().map(userMapper::toUserResponse).toList();
    }
    
    /**
     * Lấy danh sách users với pagination và filtering
     * @param page Số trang (0-based)
     * @param size Kích thước trang
     * @param sortBy Trường để sort (username, email, fullname, createdDate)
     * @param sortDirection Hướng sort (ASC, DESC)
     * @param username Filter theo username (tìm kiếm gần đúng)
     * @param email Filter theo email (tìm kiếm gần đúng)
     * @param fullname Filter theo fullname (tìm kiếm gần đúng)
     * @param roleName Filter theo role name
     * @return PageResponse chứa danh sách users và thông tin phân trang
     */
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public PageResponse<UserResponse> getUsersWithPagination(
            int page, 
            int size, 
            String sortBy, 
            String sortDirection,
            String username,
            String email, 
            String fullname,
            String roleName) {
        
        log.info("Getting users with pagination - page: {}, size: {}, sortBy: {}, sortDirection: {}", 
                page, size, sortBy, sortDirection);
        
        // Tạo Sort object
        Sort.Direction direction = "DESC".equalsIgnoreCase(sortDirection) ? Sort.Direction.DESC : Sort.Direction.ASC;
        String sortField = StringUtils.hasText(sortBy) ? sortBy : "username";
        Sort sort = Sort.by(direction, sortField);
        
        // Tạo Pageable
        Pageable pageable = PageRequest.of(page, size, sort);
        
        // Tạo Specification cho filtering
        Specification<User> spec = createUserSpecification(username, email, fullname, roleName);
        
        // Thực hiện query
        Page<User> userPage = userReponsitory.findAll(spec, pageable);
        
        // Convert to UserResponse
        List<UserResponse> userResponses = userPage.getContent()
                .stream()
                .map(userMapper::toUserResponse)
                .toList();
        
        // Tạo PageResponse
        return PageResponse.<UserResponse>builder()
                .content(userResponses)
                .page(userPage.getNumber())
                .size(userPage.getSize())
                .totalElements(userPage.getTotalElements())
                .totalPages(userPage.getTotalPages())
                .first(userPage.isFirst())
                .last(userPage.isLast())
                .empty(userPage.isEmpty())
                .numberOfElements(userPage.getNumberOfElements())
                .build();
    }
    
    /**
     * Tạo Specification cho filtering users
     */

    private Specification<User> createUserSpecification(String username, String email, String fullname, String roleName) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            
            // Filter theo username (LIKE - không phân biệt hoa thường)
            if (StringUtils.hasText(username)) {
                predicates.add(criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("username")), 
                    "%" + username.toLowerCase() + "%"
                ));
            }
            
            // Filter theo email (LIKE - không phân biệt hoa thường)
            if (StringUtils.hasText(email)) {
                predicates.add(criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("email")), 
                    "%" + email.toLowerCase() + "%"
                ));
            }
            
            // Filter theo fullname (LIKE - không phân biệt hoa thường)
            if (StringUtils.hasText(fullname)) {
                predicates.add(criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("fullname")), 
                    "%" + fullname.toLowerCase() + "%"
                ));
            }
            
            // Filter theo role name
            if (StringUtils.hasText(roleName)) {
                predicates.add(criteriaBuilder.equal(
                    root.join("roles").get("name"), 
                    roleName
                ));
            }
            
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
    public UserResponse getUser(UUID id) {
        return userMapper.toUserResponse(
                userReponsitory.findById(id).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED)));
    }
    public UserResponse getUserByName(String username) {
        return userMapper.toUserResponse(
                userReponsitory.findByUsername(username).orElseThrow(()->new AppException(ErrorCode.USER_NOT_EXISTED))
        );
    }
    public UserResponse getMyProfile(){
        System.out.println("UserService.getMyProfile() - START");
        var context= SecurityContextHolder.getContext();
        System.out.println("UserService.getMyProfile() - Got SecurityContext: " + (context != null));
        
        if (context == null || context.getAuthentication() == null) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }
        
        String name=context.getAuthentication().getName();
        System.out.println("UserService.getMyProfile() - Authentication name: " + name);
        log.info("name auth: {}", name);
        User user= userReponsitory.findByEmail(name).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));
        System.out.println("UserService.getMyProfile() - Found user: " + user.getUsername());
        return userMapper.toUserResponse(user);
    }
    @PreAuthorize("isAuthenticated()")
    @Transactional
    public UserResponse updateUserSelf ( UserUpdateRequest request) {
        var context= SecurityContextHolder.getContext();
        if (context == null || context.getAuthentication() == null) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }

        String name=context.getAuthentication().getName();
        User user= userReponsitory.findByEmail(name).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        userMapper.updateUser(user, request);

        return userMapper.toUserResponse(userReponsitory.save(user));
    }
    @Transactional

    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse updateUser(UUID userId, UserUpdateRequest request){
        User user=userReponsitory.findById(userId).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        userMapper.updateUser(user,request);
        if(request.getRoles()!=null && !request.getRoles().isEmpty()){
            var roles =roleRepository.findAllById(request.getRoles());
            user.setRoles(new HashSet<>(roles));
        }
        return userMapper.toUserResponse(userReponsitory.save(user));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public void deleteUser(UUID userId){
        userReponsitory.deleteById(userId);
    }


    public UserResponse getUserByEmail(String email) {
        User user = userReponsitory.findByEmail(email)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));
        return userMapper.toUserResponse(user);
    }
    public boolean existsByEmail(String email){
        return userReponsitory.existsByEmail(email);
    }
    @Transactional
    @PreAuthorize("isAuthenticated()")
    public UserResponse changePassword(UUID userId, String oldPassword, String newPassword) {
        User user = userReponsitory.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new AppException(ErrorCode.INVALID_PASSWORD);
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        return userMapper.toUserResponse(userReponsitory.save(user));
    }
    @Transactional
    public UserResponse forgetPassword (String email, String password){
        User user=userReponsitory.findByEmail(email)
                .orElseThrow(()-> new AppException(ErrorCode.USER_NOT_EXISTED));
        user.setPassword(passwordEncoder.encode(password));
        return userMapper.toUserResponse(userReponsitory.save(user));

    }

    // Hiển thị level của user
    public UserLevel getUserLevel(UUID userId) {
        User user = userReponsitory.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));
        return user.getUserLevel();
    }


    // Cập nhật level của user (Áp dụng cho sau khi roadmap thành công)
    public UserResponse updateUserLevel(UUID userId, UserLevel newLevel) {
        User user = userReponsitory.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        // Cập nhật level
        user.setUserLevel(newLevel);

        return userMapper.toUserResponse(userReponsitory.save(user));
    }


}
