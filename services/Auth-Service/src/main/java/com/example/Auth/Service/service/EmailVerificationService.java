package com.example.Auth.Service.service;

import com.example.Auth.Service.entity.EmailVerificationToken;
import com.example.Auth.Service.entity.User;
import com.example.Auth.Service.repository.EmailVerificationTokenRepository;
import com.example.Auth.Service.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;
@Slf4j

@Service
@AllArgsConstructor
public class EmailVerificationService {

    private final EmailVerificationTokenRepository emailVerificationTokenRepository;
    private final UserRepository userRepository;
    private final JavaMailSender mailSender;

    private String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            return HexFormat.of()
                    .formatHex(
                            digest.digest(
                                    token.getBytes(StandardCharsets.UTF_8)
                            )
                    );


        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    void sendVerificationEmail(User user)
    {
        String rowToken = UUID.randomUUID().toString();

        EmailVerificationToken emailVerificationToken = new EmailVerificationToken();
        emailVerificationToken.setTokenHash(hashToken(rowToken));
        emailVerificationToken.setUser(user);
        emailVerificationToken.setExpiryDate(
                Instant.now().plus(24, ChronoUnit.HOURS)
        );

        emailVerificationTokenRepository.save(emailVerificationToken);

        String link = "http://localhost:8081/api/v1/auth/verify?token="+rowToken;

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(user.getEmail());
        message.setSubject("Verify your CrewSync account");
        message.setText(
                "Click this link to verify your account:\n" + link
        );
        try {
            mailSender.send(message);
        } catch (MailException e) {
            log.error("Could not send verification email to {}", user.getEmail(), e);
        }

    }

    public void VerifyEmail(String rowToken)
    {
        EmailVerificationToken token =
                emailVerificationTokenRepository.findByTokenHash(hashToken(rowToken))
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.BAD_REQUEST,
                                "Invalid verification token"
                        ));

        if(token.isUsed() || token.getExpiryDate().isBefore(Instant.now()))
        {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Token expired or already used"
            );
        }

        User user = token.getUser();
        user.setEmailVerified(true);
        token.setUsed(true);
        emailVerificationTokenRepository.save(token);
        userRepository.save(user);
    }

    public  void mailStep(User user,String rowToken)
    {
        String link = "http://localhost:8081/api/v1/auth/verify?token="+rowToken;

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(user.getEmail());
        message.setSubject("Verify your CrewSync account");
        message.setText(
                "Click this link to verify your account:\n" + link
        );
        try {
            mailSender.send(message);
        } catch (MailException e) {
            log.error("Could not send verification email to {}", user.getEmail(), e);
        }
    }

    @Transactional
    public void resendVerificationEmail(String email)
    {
        User user = userRepository.findByEmail(email)
                .orElseThrow(
                        ()-> new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "Invalid email or password"
                        )
                );

        if (user.getEmailVerified())
        {
            throw new RuntimeException("Email already verified");
        }

        List<EmailVerificationToken> tokens =
                emailVerificationTokenRepository.findAllByUserAndUsedFalse(user);

        tokens.forEach(token -> token.setUsed(true));

        emailVerificationTokenRepository.saveAll(tokens);

        sendVerificationEmail(user);


    }




}
