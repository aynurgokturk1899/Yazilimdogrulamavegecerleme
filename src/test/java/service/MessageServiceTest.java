package service;

import entity.Message;
import entity.User;
import org.mockito.ArgumentCaptor;
import repository.MessageRepository;
import enums.RoleEnum;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import repository.UserRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("Mesaj gönderimi ve alıcı kontrolü")
class MessageServiceTest {
    private final UserRepository users = mock(UserRepository.class);
    private final MockHttpServletRequest request = new MockHttpServletRequest();
    private final MessageRepository messages = mock(MessageRepository.class);
    private final MessageService service = new MessageService(messages, users, request);

    @DisplayName("İçerik boşsa veya alıcı seçilmemişse mesaj gönderilmez")
    @Test
    void blankContentAndMissingRecipientPreventSending() {
        request.getSession().setAttribute("user", new User());
        service.setRecipientId(3L);
        service.setMessageContent("   ");
        assertNull(service.sendMessage());
        assertEquals("Lütfen tüm alanları doldurun!", request.getAttribute("notice"));
        service.setRecipientId(null);
        service.setMessageContent("Merhaba");
        assertNull(service.sendMessage());
        verifyNoInteractions(messages, users);
    }

    @DisplayName("Alıcı kaydı bulunamadığında mesaj kaydedilmez")
    @Test
    void missingRecipientRecordPreventsWrite() {
        request.getSession().setAttribute("user", new User());
        service.setRecipientId(42L);
        service.setMessageContent("Merhaba");
        assertNull(service.sendMessage());
        verify(users).find(42L);
        verifyNoInteractions(messages);
    }

    @DisplayName("Hasta mesajı doğru gönderen ve alıcıyla kaydedilir ve form temizlenir")
    @Test
    void patientMessagePreservesParticipantsAndResetsForm() {
        User sender = new User();
        sender.setRole(RoleEnum.PATIENT);
        request.getSession().setAttribute("user", sender);
        User recipient = new User();
        when(users.find(3L)).thenReturn(recipient);
        service.setRecipientId(3L);
        service.loadSelectedRecipient();
        service.setMessageContent("Merhaba");

        assertEquals("dashboard", service.sendMessage());

        var saved = ArgumentCaptor.forClass(Message.class);
        verify(messages).create(saved.capture());
        Message message = saved.getValue();
        assertSame(sender, message.getSender());
        assertSame(recipient, message.getRecipient());
        assertEquals("Merhaba", message.getContent());
        assertNotNull(message.getSentAt());
        assertNull(service.getRecipientId());
        assertNull(service.getSelectedRecipient());
        assertEquals("", service.getMessageContent());
        assertEquals("Mesajınız gönderildi.", request.getAttribute("notice"));
    }
}
