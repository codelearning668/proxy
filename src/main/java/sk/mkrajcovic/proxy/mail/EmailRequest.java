package sk.mkrajcovic.proxy.mail;

import java.util.HashSet;
import java.util.Set;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class EmailRequest {

	@NotBlank @Size(max = 150)
	private String subject;

	@NotBlank
	private String message;

	@Size(max = 50)
	private Set<@NotBlank String> to = new HashSet<>();

	@Size(max = 50)
	private Set<@NotBlank String> cc = new HashSet<>();

	@Size(max = 50)
	private Set<@NotBlank String> bcc = new HashSet<>();

}
