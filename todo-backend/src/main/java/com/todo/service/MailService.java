package com.todo.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.io.UnsupportedEncodingException;

@Slf4j
@Service
public class MailService {

    @Autowired(required = false)
    private JavaMailSender mailSender;

    @Value("${app.mail.from:}")
    private String from;

    @Value("${app.mail.from-name:Todo App}")
    private String fromName;

    public void sendResetEmail(String to, String username, String resetUrl) {
        if (mailSender == null) {
            throw new IllegalStateException("JavaMailSender 未配置，请检查 MAIL_HOST/USERNAME/PASSWORD 环境变量");
        }
        try {
            MimeMessage msg = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(msg, true, "UTF-8");
            helper.setFrom(new InternetAddress(from, fromName, "UTF-8"));
            helper.setTo(to);
            helper.setSubject("重置你的 Todo App 密码");
            helper.setText(buildHtml(username, resetUrl), true);
            mailSender.send(msg);
            log.info("Password reset email sent to {}", to);
        } catch (MessagingException | UnsupportedEncodingException e) {
            throw new RuntimeException("邮件发送失败: " + e.getMessage(), e);
        }
    }

    private String buildHtml(String username, String resetUrl) {
        return """
                <!DOCTYPE html>
                <html lang="zh-CN">
                <head>
                  <meta charset="UTF-8">
                  <meta name="viewport" content="width=device-width,initial-scale=1">
                  <title>重置密码</title>
                </head>
                <body style="margin:0;padding:0;background:#f4f4f5;font-family:-apple-system,BlinkMacSystemFont,'Segoe UI',sans-serif;">
                  <table width="100%%" cellpadding="0" cellspacing="0" style="background:#f4f4f5;padding:40px 16px;">
                    <tr><td align="center">
                      <table width="520" cellpadding="0" cellspacing="0"
                             style="background:#fff;border-radius:12px;overflow:hidden;box-shadow:0 2px 12px rgba(0,0,0,0.08);">

                        <!-- header -->
                        <tr>
                          <td style="background:#1a1a2e;padding:28px 40px;text-align:center;">
                            <span style="font-size:20px;font-weight:300;letter-spacing:.2em;color:#fff;text-transform:uppercase;">
                              TASKS
                            </span>
                          </td>
                        </tr>

                        <!-- body -->
                        <tr>
                          <td style="padding:40px 40px 32px;">
                            <p style="margin:0 0 8px;font-size:13px;color:#9ca3af;letter-spacing:.05em;text-transform:uppercase;">
                              密码重置请求
                            </p>
                            <h1 style="margin:0 0 24px;font-size:26px;font-weight:600;color:#111827;line-height:1.2;">
                              你好，%s
                            </h1>
                            <p style="margin:0 0 24px;font-size:15px;color:#374151;line-height:1.7;">
                              我们收到了重置你账户密码的请求。点击下方按钮设置新密码，链接 <strong>15 分钟</strong>内有效。
                            </p>

                            <!-- CTA -->
                            <table cellpadding="0" cellspacing="0" style="margin:0 auto 32px;">
                              <tr>
                                <td style="background:#6366f1;border-radius:8px;">
                                  <a href="%s"
                                     style="display:inline-block;padding:14px 36px;font-size:15px;font-weight:600;
                                            color:#fff;text-decoration:none;letter-spacing:.02em;">
                                    重置密码
                                  </a>
                                </td>
                              </tr>
                            </table>

                            <p style="margin:0 0 8px;font-size:13px;color:#6b7280;line-height:1.6;">
                              如果按钮无法点击，复制以下链接到浏览器：
                            </p>
                            <p style="margin:0 0 28px;font-size:12px;color:#9ca3af;word-break:break-all;">
                              %s
                            </p>

                            <hr style="border:none;border-top:1px solid #e5e7eb;margin:0 0 24px;">

                            <p style="margin:0;font-size:13px;color:#9ca3af;line-height:1.6;">
                              如果你没有发起此请求，请忽略本邮件，你的密码不会有任何变化。
                            </p>
                          </td>
                        </tr>

                        <!-- footer -->
                        <tr>
                          <td style="background:#f9fafb;padding:20px 40px;text-align:center;border-top:1px solid #e5e7eb;">
                            <p style="margin:0;font-size:12px;color:#9ca3af;">
                              Todo App · 此邮件由系统自动发送，请勿回复
                            </p>
                          </td>
                        </tr>

                      </table>
                    </td></tr>
                  </table>
                </body>
                </html>
                """.formatted(username, resetUrl, resetUrl);
    }
}
