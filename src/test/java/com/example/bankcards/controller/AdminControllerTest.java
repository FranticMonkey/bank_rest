package com.example.bankcards.controller;

import com.example.bankcards.dto.request.CardCreateDto;
import com.example.bankcards.dto.response.CardDto;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.service.AdminCardService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.driverClassName=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.liquibase.enabled=false"
})
class AdminControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AdminCardService adminCardService;

    @Autowired
    private ObjectMapper objectMapper;

    private final Long userId = 1L;
    private final Long cardId = 10L;

    @Test
    @WithMockUser(roles = "ADMIN")
    void getAllCards_ShouldReturnPageOfCards() throws Exception {
        CardDto cardDto = CardDto.builder()
                .id(cardId)
                .maskedNumber("**** **** **** 1234")
                .ownerName("John Doe")
                .expiryDate("12/25")
                .status(CardStatus.ACTIVE)
                .balance(BigDecimal.valueOf(1000))
                .build();
        Page<CardDto> page = new PageImpl<>(List.of(cardDto), PageRequest.of(0, 10), 1);
        when(adminCardService.getAllCards(any())).thenReturn(page);

        mockMvc.perform(get("/admin/cards")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(cardId))
                .andExpect(jsonPath("$.content[0].maskedNumber").value("**** **** **** 1234"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createCard_ShouldReturnCreatedCard() throws Exception {
        CardCreateDto createDto = new CardCreateDto();
        createDto.setCardNumber("1234567890123456");
        createDto.setOwnerName("John Doe");
        createDto.setExpiryDate("12/25");
        createDto.setInitialBalance(BigDecimal.valueOf(500));

        CardDto responseDto = CardDto.builder()
                .id(1L)
                .maskedNumber("**** **** **** 3456")
                .ownerName("John Doe")
                .expiryDate("12/25")
                .status(CardStatus.ACTIVE)
                .balance(BigDecimal.valueOf(500))
                .build();

        when(adminCardService.createCardForUser(any(CardCreateDto.class), eq(userId))).thenReturn(responseDto);

        mockMvc.perform(post("/admin/cards")
                .with(csrf())
                .param("userId", userId.toString())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createDto)))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.maskedNumber").value("**** **** **** 3456"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void changeCardStatus_ShouldReturnOk() throws Exception {
        doNothing().when(adminCardService).updateCardStatus(cardId, CardStatus.BLOCKED);

        mockMvc.perform(patch("/admin/cards/{cardId}/status", cardId)
                .with(csrf())
                .param("status", "BLOCKED"))
                        .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().string("Status updated"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteCard_ShouldReturnNoContent() throws Exception {
        doNothing().when(adminCardService).deleteCard(cardId);

        mockMvc.perform(delete("/admin/cards/{cardId}", cardId)
                .with(csrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    void accessWithoutAuth_ShouldReturnUnauthorized() throws Exception {
        mockMvc.perform(get("/admin/cards"))
                .andDo(print())
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "USER")
    void accessWithUserRole_ShouldReturnForbidden() throws Exception {
        mockMvc.perform(get("/admin/cards"))
                .andDo(print())
                .andExpect(status().isForbidden());
    }
}
