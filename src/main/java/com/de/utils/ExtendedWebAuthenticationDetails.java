package com.de.utils;

import lombok.Getter;
import org.springframework.security.web.authentication.WebAuthenticationDetails;

import javax.servlet.http.HttpServletRequest;

@Getter
public class ExtendedWebAuthenticationDetails extends WebAuthenticationDetails {

    private final String userId;
    private final String requestUrl;

    public ExtendedWebAuthenticationDetails(HttpServletRequest request, String userId) {
        super(request);
        this.userId = userId;
        this.requestUrl = request.getRequestURI();
    }
}
