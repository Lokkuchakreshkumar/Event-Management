package com.klef.sdb.service;

import java.util.List;
import org.springframework.security.core.userdetails.UserDetails;
import com.klef.sdb.dto.EventResponse;
import com.klef.sdb.dto.LoginRequest;
import com.klef.sdb.dto.UserRequest;
import com.klef.sdb.dto.UserResponse;

public interface UserService {
	UserResponse saveUser(UserRequest request);
	List<UserResponse> getAllUsers();
	UserResponse getUserById(Long id);
	UserResponse updateUser(Long id, UserRequest request);
	void deleteUser(Long id);
	UserResponse userLogin(LoginRequest request);
	List<EventResponse> displayAllEvents();
	UserDetails loadUserByUsername(String username);
}
