package sk.mkrajcovic.proxy.mail;

import java.io.IOException;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@RestController
public class EmailController {

	private static final Logger LOG = LoggerFactory.getLogger(EmailController.class);

	private final JavaMailSender mailSender;
	private final String senderAddress;

	EmailController(
			@Value("${email_sender_address:}") String senderAddress,
			JavaMailSender mailSender) {

		validateSenderAddress(senderAddress);
		this.senderAddress = senderAddress;
		this.mailSender = mailSender;
	}

	@PostMapping(path = "/email", consumes = MediaType.APPLICATION_JSON_VALUE)
	public void sendEmail(
			@Valid @RequestBody EmailRequest emailRequest,
			HttpServletResponse response) throws MessagingException, IOException {

		if (hasNoRecipients(emailRequest)) {
			LOG.info("Rejected email request because it has no recipients");
			response.sendError(HttpServletResponse.SC_BAD_REQUEST, "At least one recipient is required");
			return;
		}
		logEmailSendAttempt(emailRequest);
		mailSender.send(createMimeMessage(emailRequest));
		logEmailAcceptedBySmtp(emailRequest);
	}

	private void logEmailSendAttempt(EmailRequest emailRequest) {
		LOG.debug("Sending email from {} to={}, cc={}, bcc={}, subject={}",
			senderAddress,
			emailRequest.getTo(),
			emailRequest.getCc(),
			emailRequest.getBcc(),
			emailRequest.getSubject()
		);
	}

	private MimeMessage createMimeMessage(EmailRequest emailRequest) throws MessagingException {
		MimeMessage mimeMessage = mailSender.createMimeMessage();
		MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

		helper.setFrom(senderAddress);
		helper.setSubject(emailRequest.getSubject());
		helper.setText(emailRequest.getMessage(), true);

		setTo(helper, emailRequest.getTo());
		setCc(helper, emailRequest.getCc());
		setBcc(helper, emailRequest.getBcc());

		return mimeMessage;
	}

	private boolean hasNoRecipients(EmailRequest emailRequest) {
		return emailRequest.getTo().isEmpty()
			&& emailRequest.getCc().isEmpty()
			&& emailRequest.getBcc().isEmpty();
	}

	private void setTo(MimeMessageHelper helper, Set<String> recipients) throws MessagingException {
		if (!recipients.isEmpty()) {
			helper.setTo(recipients.toArray(new String[0]));
		}
	}

	private void setCc(MimeMessageHelper helper, Set<String> recipients) throws MessagingException {
		if (!recipients.isEmpty()) {
			helper.setCc(recipients.toArray(new String[0]));
		}
	}

	private void setBcc(MimeMessageHelper helper, Set<String> recipients) throws MessagingException {
		if (!recipients.isEmpty()) {
			helper.setBcc(recipients.toArray(new String[0]));
		}
	}

	private void logEmailAcceptedBySmtp(EmailRequest emailRequest) {
		LOG.info("Email sent successfully from {} to={}, cc={}, bcc={}",
			senderAddress,
			emailRequest.getTo(),
			emailRequest.getCc(),
			emailRequest.getBcc()
		);
	}

	private void validateSenderAddress(String senderAddress) {
		if (senderAddress == null || senderAddress.isBlank()) {
			throw new IllegalArgumentException(
				"email_sender_address property is missing and must be defined");
		}
	}
}
