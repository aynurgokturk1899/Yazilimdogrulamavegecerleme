package controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import service.*;

@Controller
@RequestMapping("/")
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    @GetMapping({"/app/send_message", "/app/messages", "/panel/expert_message"})
    public String page(@RequestParam(required = false) Long recipientId,
                       jakarta.servlet.http.HttpServletRequest request) {
        messageService.setRecipientId(recipientId);
        messageService.loadSelectedRecipient();
        return request.getServletPath().substring(1);
    }

    @PostMapping({"/app/send_message", "/app/messages", "/panel/expert_message"})
    public String send(@RequestParam Long recipientId, @RequestParam String messageContent,
                       jakarta.servlet.http.HttpServletRequest request) {
        messageService.setRecipientId(recipientId);
        messageService.setMessageContent(messageContent);
        String dashboard = messageService.sendMessage();
        if (dashboard == null) return page(recipientId, request);
        return "redirect:" + (dashboard.equals("dashboard") ? "/app/" : "/panel/") + dashboard;
    }

}
