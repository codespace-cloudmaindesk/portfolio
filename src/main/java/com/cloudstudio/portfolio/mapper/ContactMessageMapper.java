
package com.cloudstudio.portfolio.mapper;

import com.cloudstudio.portfolio.dto.ContactMessageDto;
import com.cloudstudio.portfolio.entity.ContactMessage;

public final class ContactMessageMapper {

    private ContactMessageMapper() {
    }

    public static ContactMessage toEntity(ContactMessageDto dto) {
        return new ContactMessage(
                dto.getName().trim(),
                dto.getEmail().trim(),
                dto.getMessage().trim()
        );
    }
}