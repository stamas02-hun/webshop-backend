package org.backend.aspect.utils;

import jakarta.servlet.http.HttpServletRequest;
import org.backend.service.UserDetailsImpl;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

public class RequestUtils {
	public static String getClientIp() {
		ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
		if (attributes == null) return "UNKNOWN";

		HttpServletRequest request = attributes.getRequest();
		return request.getRemoteAddr();
	}

	public static String getActorId() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

		if (authentication != null && authentication.getPrincipal() instanceof UserDetailsImpl user) {
			return String.valueOf(user.getId());
		}

		return RequestContextHolder.getRequestAttributes() == null ? "SYSTEM" : "ANONYMOUS";
	}
}
