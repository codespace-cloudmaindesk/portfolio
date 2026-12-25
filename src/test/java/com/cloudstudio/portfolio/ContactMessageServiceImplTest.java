package com.cloudstudio.portfolio;

import com.cloudstudio.portfolio.entity.ContactMessage;
import com.cloudstudio.portfolio.repository.ContactMessageRepository;
import com.cloudstudio.portfolio.service.ContactMessageServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ContactMessageServiceImplTest {

    @Mock
    private ContactMessageRepository contactMessageRepository;

    @InjectMocks
    private ContactMessageServiceImpl contactMessageService;

    @Test
    void saveMessageDelegatesToRepositoryAndReturnsSavedMessage() {
        ContactMessage message = new ContactMessage(
                "John Doe",
                "john@example.com",
                "Project enquiry"
        );

        when(contactMessageRepository.save(message)).thenReturn(message);

        ContactMessage result = contactMessageService.saveMessage(message);

        assertThat(result).isSameAs(message);
        verify(contactMessageRepository).save(message);
    }

    @Test
    void getAllContactMessagesReturnsRepositoryResults() {
        List<ContactMessage> messages = List.of(
                new ContactMessage("John", "john@example.com", "First message"),
                new ContactMessage("Jane", "jane@example.com", "Second message")
        );

        when(contactMessageRepository.findAll()).thenReturn(messages);

        List<ContactMessage> result =
                contactMessageService.getAllContactMessages();

        assertThat(result).containsExactlyElementsOf(messages);
        verify(contactMessageRepository).findAll();
    }
}
