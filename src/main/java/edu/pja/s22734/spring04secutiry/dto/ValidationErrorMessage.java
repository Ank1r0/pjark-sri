package edu.pja.s22734.spring04secutiry.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ValidationErrorMessage {
    @Builder.Default
    private LocalDateTime occuranceDateTime = LocalDateTime.now();
    private Map<String, List<String>> errors;
}
