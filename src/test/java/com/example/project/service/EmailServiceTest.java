package com.example.project.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedConstruction;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class EmailServiceTest {

    @Mock
    private JavaMailSender mailSender;

    @Mock
    private MimeMessage mimeMessage;

    @InjectMocks
    private EmailService emailService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(emailService, "mailFrom", "noreply@example.com");
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
    }

    @Test
    void sendHtmlEmail_withAllRecipients_sendsMessage() throws MessagingException {
        String[] to = {"recipient@example.com"};
        String[] cc = {"cc@example.com"};
        String[] bcc = {"bcc@example.com"};
        String subject = "Test Subject";
        String htmlContent = "<h1>Hello</h1>";

        try (MockedConstruction<MimeMessageHelper> helperMock =
                     mockConstruction(MimeMessageHelper.class, (mock, context) -> {
                         doNothing().when(mock).setFrom(anyString());
                         doNothing().when(mock).setTo(any(String[].class));
                         doNothing().when(mock).setCc(any(String[].class));
                         doNothing().when(mock).setBcc(any(String[].class));
                         doNothing().when(mock).setSubject(anyString());
                         doNothing().when(mock).setText(anyString(), anyBoolean());
                     })) {

            assertDoesNotThrow(() -> emailService.sendHtmlEmail(to, cc, bcc, subject, htmlContent));

            verify(mailSender, times(1)).createMimeMessage();
            verify(mailSender, times(1)).send(mimeMessage);

            MimeMessageHelper helper = helperMock.constructed().get(0);
            verify(helper).setFrom("noreply@example.com");
            verify(helper).setTo(to);
            verify(helper).setCc(cc);
            verify(helper).setBcc(bcc);
            verify(helper).setSubject(subject);
            verify(helper).setText(htmlContent, true);
        }
    }

    @Test
    void sendHtmlEmail_withNullCcAndBcc_doesNotSetCcOrBcc() throws MessagingException {
        String[] to = {"recipient@example.com"};
        String subject = "No CC or BCC";
        String htmlContent = "<p>Content</p>";

        try (MockedConstruction<MimeMessageHelper> helperMock =
                     mockConstruction(MimeMessageHelper.class, (mock, context) -> {
                         doNothing().when(mock).setFrom(anyString());
                         doNothing().when(mock).setTo(any(String[].class));
                         doNothing().when(mock).setSubject(anyString());
                         doNothing().when(mock).setText(anyString(), anyBoolean());
                     })) {

            assertDoesNotThrow(() -> emailService.sendHtmlEmail(to, null, null, subject, htmlContent));

            verify(mailSender, times(1)).send(mimeMessage);

            MimeMessageHelper helper = helperMock.constructed().get(0);
            verify(helper, never()).setCc(any(String[].class));
            verify(helper, never()).setBcc(any(String[].class));
            verify(helper).setTo(to);
            verify(helper).setSubject(subject);
            verify(helper).setText(htmlContent, true);
        }
    }

    @Test
    void sendHtmlEmail_withEmptyCcAndBcc_doesNotSetCcOrBcc() throws MessagingException {
        String[] to = {"recipient@example.com"};
        String[] cc = {};
        String[] bcc = {};
        String subject = "Empty CC BCC";
        String htmlContent = "<p>Content</p>";

        try (MockedConstruction<MimeMessageHelper> helperMock =
                     mockConstruction(MimeMessageHelper.class, (mock, context) -> {
                         doNothing().when(mock).setFrom(anyString());
                         doNothing().when(mock).setTo(any(String[].class));
                         doNothing().when(mock).setSubject(anyString());
                         doNothing().when(mock).setText(anyString(), anyBoolean());
                     })) {

            assertDoesNotThrow(() -> emailService.sendHtmlEmail(to, cc, bcc, subject, htmlContent));

            verify(mailSender, times(1)).send(mimeMessage);

            MimeMessageHelper helper = helperMock.constructed().get(0);
            verify(helper, never()).setCc(any(String[].class));
            verify(helper, never()).setBcc(any(String[].class));
        }
    }

    @Test
    void sendHtmlEmail_withNullMailFrom_doesNotSetFrom() throws MessagingException {
        ReflectionTestUtils.setField(emailService, "mailFrom", null);

        String[] to = {"recipient@example.com"};
        String subject = "No From";