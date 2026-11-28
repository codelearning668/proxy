package sk.mkrajcovic.proxy.mail.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
public class ProxyAuthenticationFilter extends OncePerRequestFilter {

	private static final String AUTHORIZATION_HEADER = "x-proxy-mail-auth-token";
	private static final String EMAIL_PATH = "/email";

	private final String expectedToken;

	public ProxyAuthenticationFilter(@Value("${proxy.mail.auth-token:}") String expectedToken) {
		this.expectedToken = expectedToken;
	}

	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) {
		return !EMAIL_PATH.equals(request.getServletPath());
	}

	@Override
	protected void doFilterInternal(
			HttpServletRequest request,
			HttpServletResponse response,
			FilterChain filterChain) throws ServletException, IOException {

		String providedToken = request.getHeader(AUTHORIZATION_HEADER);

		if (!tokensMatch(providedToken, expectedToken)) {
			response.sendError(HttpStatus.UNAUTHORIZED.value(), "Unauthorized");
			return;
		}

		filterChain.doFilter(request, response);
	}

	private boolean tokensMatch(String providedToken, String expectedToken) {
		// this prevents the configuration of this server to load not null token also
		// so this will not happen: provided token = "" equals expected token = ""
		if (providedToken == null || expectedToken.isBlank()) {
			return false;
		}
		return expectedToken.equals(providedToken);
	}
}
