package com.fit.userservice.controller;

import com.fit.userservice.constant.UserLevel;
import com.fit.userservice.dto.request.*;
import com.fit.userservice.dto.response.PageResponse;
import com.fit.userservice.dto.response.UserResponse;
import com.fit.userservice.service.UserService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;


@RestController
@RequestMapping("/user-service/api/users")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class UserController {
    UserService userService;

    @PostMapping
    ApiResponse<UserResponse> createUser(@RequestBody @Valid UserCreationRequest request){
        return ApiResponse.<UserResponse>builder()
                .result(userService.createUser(request))
                .build();
    }

    @GetMapping
    ApiResponse<List<UserResponse>> getUsers() {
        return ApiResponse.<List<UserResponse>>builder()
                .result(userService.getUsers())
                .build();
    }
    
    /**
     * Lấy danh sách users với pagination và filtering
     * @param page Số trang (mặc định: 0)
     * @param size Kích thước trang (mặc định: 10)
     * @param sortBy Trường để sort (mặc định: username)
     * @param sortDirection Hướng sort (mặc định: ASC)
     * @param username Filter theo username
     * @param email Filter theo email
     * @param fullname Filter theo fullname
     * @param roleName Filter theo role name (ADMIN, LEARNER, TEACHER)
     * @return PageResponse chứa danh sách users và thông tin phân trang
     */
    @GetMapping("/paginated")
    ApiResponse<PageResponse<UserResponse>> getUsersWithPagination(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "username") String sortBy,
            @RequestParam(defaultValue = "ASC") String sortDirection,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String fullname,
            @RequestParam(required = false) String roleName) {
        
        log.info("Getting users with pagination - page: {}, size: {}, filters: username={}, email={}, fullname={}, roleName={}", 
                page, size, username, email, fullname, roleName);
        
        PageResponse<UserResponse> result = userService.getUsersWithPagination(
            page, size, sortBy, sortDirection, username, email, fullname, roleName
        );
        
        return ApiResponse.<PageResponse<UserResponse>>builder()
                .result(result)
                .build();
    }
    @GetMapping("/{userId}")
    ApiResponse<UserResponse> getUser(@PathVariable UUID userId) {
        return ApiResponse.<UserResponse>builder()
                .result(userService.getUser(userId))
                .build();
    }
    @GetMapping("/email/{email}")
    ApiResponse<UserResponse> getUserByEmail(@PathVariable String email) {
        return ApiResponse.<UserResponse>builder()
                .result(userService.getUserByEmail(email))
                .build();
    }

    @GetMapping("/my-info")
    ApiResponse<UserResponse> getMyInfo() {
        System.out.println("UserController.getMyInfo() - START");
        try {
            UserResponse result = userService.getMyProfile();
            System.out.println("UserController.getMyInfo() - SUCCESS");
            return ApiResponse.<UserResponse>builder()
                    .result(result)
                    .build();
        } catch (Exception e) {
            System.out.println("UserController.getMyInfo() - ERROR: " + e.getMessage());
            throw e;
        }
    }

    @DeleteMapping("/{userId}")
    ApiResponse<String> deleteUser(@PathVariable UUID userId) {
        userService.deleteUser(userId);
        return ApiResponse.<String>builder().result("User has been deleted").build();
    }

    @PutMapping("/updateuserself")
    ApiResponse<UserResponse> updateUserSelf( @RequestBody UserUpdateRequest request) {
        log.debug("info request" + request);
        return ApiResponse.<UserResponse>builder()
                .result(userService.updateUserSelf( request))
                .build();
    }
    @PutMapping("/updateuser/{userId}")
    ApiResponse<UserResponse> updateUser(@PathVariable UUID userId, @RequestBody UserUpdateRequest request) {
        log.debug("info request" + request);
        return ApiResponse.<UserResponse>builder()
                .result(userService.updateUser(userId, request))
                .build();
    }


    @PostMapping("/change-password")
    ApiResponse<UserResponse> changePassword(@RequestBody @Valid ChangePasswordRequest request) {
        return ApiResponse.<UserResponse>builder()
                .result(userService.changePassword(request.getUserId(), request.getOldPassword(), request.getNewPassword()))
                .build();
    }
    @PostMapping("/forget-password")
    ApiResponse<UserResponse> forgetPassword(@RequestBody @Valid AuthenticationRequest request){
        return ApiResponse.<UserResponse>builder()
                .result(userService.forgetPassword(request.getEmail(),request.getPassword()))
                .build();


    }

    // Lấy level của user theo userId
    @GetMapping("/{userId}/level")
    ApiResponse<UserLevel> getUserLevel(@PathVariable UUID userId) {
        return ApiResponse.<UserLevel>builder()
                .result(userService.getUserLevel(userId))
                .build();
    }

    // Cập nhật level cho user
    @PutMapping("/{userId}/level")
    ApiResponse<UserResponse> updateUserLevel(
            @PathVariable UUID userId,
            @RequestParam UserLevel value
    ) {
        return ApiResponse.<UserResponse>builder()
                .result(userService.updateUserLevel(userId, value))
                .build();
    }
}
