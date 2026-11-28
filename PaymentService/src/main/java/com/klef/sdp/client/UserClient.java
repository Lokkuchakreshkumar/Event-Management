package com.klef.sdp.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import com.klef.sdp.configuration.FeignConfig;
import com.klef.sdp.dto.UserResponse;

@FeignClient(name = "UserService", url = "${user.service.url:http://localhost:2005}", configuration = FeignConfig.class)
public interface UserClient {
	@GetMapping("/user/authorize/user")
	UserResponse authorizeUser();

	@GetMapping("/user/authorize/admin")
	UserResponse authorizeAdmin();
}
