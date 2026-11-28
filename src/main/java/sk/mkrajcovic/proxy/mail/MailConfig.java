package sk.mkrajcovic.proxy.mail;

import java.util.Properties;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

@Configuration
public class MailConfig {

	@Bean
	JavaMailSender javaMailSender(
			@Value("${email_smtp_host:}") String smtpHost,
			@Value("${email_smpt_port:}") Integer smtpPort,
			@Value("${email_username:}") String username,
			@Value("${email_password:}") String password) {

		JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
		mailSender.setHost(smtpHost);
		mailSender.setUsername(username);
		mailSender.setPassword(password);
		mailSender.setPort(smtpPort);

		Properties mailProperties = new Properties();
		mailProperties.put("mail.smtp.starttls.enable", true);
		mailProperties.put("mail.smtp.ssl.trust", smtpHost);
		mailProperties.put("mail.smtp.auth", true);

		mailSender.setJavaMailProperties(mailProperties);
		return mailSender;
	}

}
