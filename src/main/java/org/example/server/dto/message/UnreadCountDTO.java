package org.example.server.dto.message;

import lombok.Getter;
import lombok.Setter;

import java.util.Map;

@Getter @Setter
public class UnreadCountDTO {
    private int total;
    private Map<String, Integer> byChat;
    private Map<String, Integer> bySender;
}
