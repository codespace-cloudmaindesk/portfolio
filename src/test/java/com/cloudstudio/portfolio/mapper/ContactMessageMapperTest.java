package com.cloudstudio.portfolio.mapper;

import com.cloudstudio.portfolio.dto.ContactMessageDto;
import com.cloudstudio.portfolio.entity.ContactMessage;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

public class ContactMessageMapperTest {
    @Test
        void toEntityMapsFieldsAndTrimsWhitespace() {
            ContactMessageDto dto = new ContactMessageDto();
            dto.setName("  John Doe  ");
            dto.setEmail("  john@example.com  ");
            dto.setMessage("  I would like to discuss a project.  ");

            ContactMessage result = ContactMessageMapper.toEntity(dto);

            assertThat(result.getName()).isEqualTo("John Doe");
            assertThat(result.getEmail()).isEqualTo("john@example.com");
            assertThat(result.getMessage())
                    .isEqualTo("I would like to discuss a project.");
        }
    }
