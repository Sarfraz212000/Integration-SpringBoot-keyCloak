package in.innovation.config;

import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimNames;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.stereotype.Component;

@Component
public class JwtAuthConverter implements Converter<Jwt, AbstractAuthenticationToken> {

	private final JwtGrantedAuthoritiesConverter jwtGrantedAuthoritiesConverter = new JwtGrantedAuthoritiesConverter();
	
	private final JwtAuthConverterProperties properties;

	public JwtAuthConverter(JwtAuthConverterProperties properties) {
		this.properties = properties;
	}

	@Override
	public AbstractAuthenticationToken convert(Jwt jwt) {
		Collection<GrantedAuthority> authorities = Stream
				.concat(jwtGrantedAuthoritiesConverter.convert(jwt).stream(),
						Stream.concat(extractRealmRoles(jwt).stream(), extractResourceRoles(jwt).stream()))
				.collect(Collectors.toSet());

		return new JwtAuthenticationToken(jwt, authorities, getPrincipalClaimName(jwt));
	}

	private String getPrincipalClaimName(Jwt jwt) {
		String claimName = JwtClaimNames.SUB;
		if (properties.getPrincipalAttribute() != null) {
			claimName = properties.getPrincipalAttribute();
		}
		return jwt.getClaim(claimName);
	}

	private Collection<? extends GrantedAuthority> extractRealmRoles(Jwt jwt) {
		Map<String, Object> realmAccess = jwt.getClaim("realm_access");
		if (realmAccess == null) {
			return Set.of();
		}
		Object roles = realmAccess.get("roles");
		if (roles instanceof Collection<?>) {
			return ((Collection<?>) roles).stream().filter(String.class::isInstance)
					.map(role -> new SimpleGrantedAuthority("ROLE_" + role)).collect(Collectors.toSet());
		}
		return Set.of();
	}

	private Collection<? extends GrantedAuthority> extractResourceRoles(Jwt jwt) {
		Map<String, Object> resourceAccess = jwt.getClaim("resource_access");
		if (resourceAccess == null) {
			return Set.of();
		}

		Object resourceObj = resourceAccess.get(properties.getResourceId());
		if (!(resourceObj instanceof Map<?, ?> resource)) {
			return Set.of();
		}

		Object roles = resource.get("roles");
		if (roles instanceof Collection<?>) {
			return ((Collection<?>) roles).stream().filter(String.class::isInstance)
					.map(role -> new SimpleGrantedAuthority("ROLE_" + role)).collect(Collectors.toSet());
		}

		return Set.of();
	}
}
