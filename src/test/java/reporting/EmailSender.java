package reporting;

import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.Multipart;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.AddressException;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;
import java.io.File;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;
import java.util.stream.Collectors;

public class EmailSender {

    public static void send(String subject, String htmlBody, List<File> attachments) throws Exception {
        String host = requireEnv("SMTP_HOST");
        String port = requireEnv("SMTP_PORT");
        String user = requireEnv("SMTP_USER");
        String pass = requireEnv("SMTP_PASS");
        String toRaw = requireEnv("EMAIL_TO");
        String fromRaw = requireEnv("EMAIL_FROM");

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", host);
        props.put("mail.smtp.port", port);

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(user, pass);
            }
        });

        MimeMessage message = new MimeMessage(session);

        InternetAddress from = parseSingleAddress(fromRaw, "EMAIL_FROM");
        InternetAddress[] recipients = parseRecipients(toRaw, "EMAIL_TO");

        message.setFrom(from);
        message.setRecipients(Message.RecipientType.TO, recipients);
        message.setSubject(subject);

        MimeBodyPart bodyPart = new MimeBodyPart();
        bodyPart.setContent(htmlBody == null ? "" : htmlBody, "text/html; charset=utf-8");

        Multipart multipart = new MimeMultipart();
        multipart.addBodyPart(bodyPart);

        if (attachments != null) {
            for (File file : attachments) {
                if (file != null && file.exists() && file.isFile()) {
                    MimeBodyPart attachment = new MimeBodyPart();
                    attachment.attachFile(file);
                    multipart.addBodyPart(attachment);
                }
            }
        }

        message.setContent(multipart);
        Transport.send(message);
    }

    private static InternetAddress parseSingleAddress(String raw, String key) throws AddressException {
        String value = raw == null ? "" : raw.trim();
        if (value.isEmpty()) {
            throw new AddressException(key + " is empty");
        }
        InternetAddress address = new InternetAddress(value, true);
        address.validate();
        return address;
    }

    private static InternetAddress[] parseRecipients(String raw, String key) throws AddressException {
        String value = raw == null ? "" : raw.trim();
        if (value.isEmpty()) {
            throw new AddressException(key + " is empty");
        }

        // Accept both ';' and ',' separators and remove empty entries.
        String normalized = value.replace(';', ',');
        String cleaned = Arrays.stream(normalized.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.joining(","));

        if (cleaned.isEmpty()) {
            throw new AddressException(key + " has no valid addresses");
        }

        InternetAddress[] addresses = InternetAddress.parse(cleaned, true);
        for (InternetAddress a : addresses) {
            a.validate();
        }
        return addresses;
    }

    private static String requireEnv(String key) {
        String value = System.getenv(key);
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Missing required environment variable: " + key);
        }
        return value.trim();
    }
}