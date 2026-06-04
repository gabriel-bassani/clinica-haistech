package com.haistech.clinica.service;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

class OpenAiDtos {

    @Data
    static class ChatRequest {
        private String model;
        private List<Message> messages;
        private Integer max_tokens;
        private Double temperature;
    }

    @Data
    static class Message {
        private String role;
        private String content;

        static Message system(String content) {
            Message m = new Message(); m.role = "system"; m.content = content; return m;
        }
        static Message user(String content) {
            Message m = new Message(); m.role = "user"; m.content = content; return m;
        }
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    static class ChatResponse {
        private List<Choice> choices;
        private Usage usage;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    static class Choice {
        private Message message;
        private String finish_reason;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    static class Usage {
        private int prompt_tokens;
        private int completion_tokens;
        private int total_tokens;
    }
}
