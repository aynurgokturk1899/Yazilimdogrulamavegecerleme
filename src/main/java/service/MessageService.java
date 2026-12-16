package service;

import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.RequestScope;

import entity.Message;
import entity.User;
import enums.RoleEnum;
import repository.MessageRepository;
import repository.UserRepository;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequestScope
public class MessageService {

    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final jakarta.servlet.http.HttpServletRequest request;

    public MessageService(MessageRepository messageRepository, UserRepository userRepository, jakarta.servlet.http.HttpServletRequest request) {
        this.messageRepository = messageRepository;
        this.userRepository = userRepository;
        this.request = request;
    }

    private Long recipientId;
    private String messageContent;
    private User selectedRecipient;

    private User getCurrentUser() {
        return (User) request.getSession().getAttribute("user");
    }

    public void loadSelectedRecipient() {
        if (recipientId != null && selectedRecipient == null) {
            selectedRecipient = userRepository.find(recipientId);
        }
    }

    public String sendMessage() {
        User sender = getCurrentUser();

        if (messageContent == null || messageContent.trim().isEmpty() || recipientId == null) {
            request.setAttribute("notice", "Lütfen tüm alanları doldurun!");
            return null;
        }

        User recipient = userRepository.find(recipientId);

        if (sender != null && recipient != null) {
            Message newMessage = new Message();
            newMessage.setSender(sender);
            newMessage.setRecipient(recipient);
            newMessage.setContent(messageContent);
            newMessage.setSentAt(new Date());
            messageRepository.create(newMessage);

            this.messageContent = "";
            this.recipientId = null;
            this.selectedRecipient = null;

            
            request.setAttribute("notice", "Mesajınız gönderildi.");

            // Yönlendirme
            if (RoleEnum.PATIENT.equals(sender.getRole()))   return "dashboard";
            if (RoleEnum.DOCTOR.equals(sender.getRole()))    return "doctor_dashboard";
            if (RoleEnum.DIETITIAN.equals(sender.getRole())) return "dietitian_dashboard";
        }
        return null;
    }

    public List<Message> getIncomingMessages() {
        User k = getCurrentUser();
        if (k != null) {
            return messageRepository.findByRecipient(k.getId());
        }
        return new ArrayList<>();
    }

    public List<User> getRecipients() {
        User sender = getCurrentUser();
        List<User> recipients = new ArrayList<>(userRepository.getDoctorPatients(sender.getId()));
        recipients.addAll(userRepository.findByRoleEnum(sender.getRole() == RoleEnum.DOCTOR
                ? RoleEnum.DIETITIAN : RoleEnum.DOCTOR));
        return recipients;
    }

    public Long getRecipientId() { return recipientId; }
    public void setRecipientId(Long recipientId) { this.recipientId = recipientId; }
    public String getMessageContent() { return messageContent; }
    public void setMessageContent(String messageContent) { this.messageContent = messageContent; }
    public User getSelectedRecipient() { return selectedRecipient; }
    public void setSelectedRecipient(User selectedRecipient) { this.selectedRecipient = selectedRecipient; }
}
