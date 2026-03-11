package com.example.bankcards.controller;

import com.example.bankcards.dto.request.TransferDto;
import com.example.bankcards.dto.response.CardDto;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.security.CustomUserDetails;
import com.example.bankcards.service.CardService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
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
class CardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CardService cardService;
    
    @Autowired
    private ObjectMapper objectMapper;

    private final Long userId = 1L;

    @BeforeEach
    void setUp() {
        CustomUserDetails userDetails = new CustomUserDetails(
                userId,
                "user",
                "password",
                List.of(new SimpleGrantedAuthority("ROLE_USER"))
        );
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                userDetails, null, userDetails.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    @Test
    void getUserCards_ShouldReturnPageOfCards() throws Exception {
        CardDto cardDto = CardDto.builder()
                .id(10L)
                .maskedNumber("**** **** **** 1234")
                .ownerName("John Doe")
                .expiryDate("12/25")
                .status(CardStatus.ACTIVE)
                .balance(BigDecimal.valueOf(1000))
                .build();
        Page<CardDto> page = new PageImpl<>(List.of(cardDto), PageRequest.of(0, 10), 1);
        when(cardService.getUserCards(anyLong(), any())).thenReturn(page);

        mockMvc.perform(get("/user/cards")
                        .param("page", "0")
                        .param("size", "10")
                        .contentType(MediaType.APPLICATION_JSON))
                                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(10))
                .andExpect(jsonPath("$.content[0].maskedNumber").value("**** **** **** 1234"));
    }

    @Test
    void getBalance_ShouldReturnBalance() throws Exception {
        Long cardId = 10L;
        when(cardService.getCardBalance(cardId, userId)).thenReturn(BigDecimal.valueOf(500));

        mockMvc.perform(get("/user/cards/{cardId}/balance", cardId))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().string("500"));
    }

    @Test
    void transfer_ShouldReturnOk_WhenValid() throws Exception {
        TransferDto transferDto = new TransferDto();
        transferDto.setFromCardId(10L);
        transferDto.setToCardId(11L);
        transferDto.setAmount(BigDecimal.valueOf(200));
        String transferJson = objectMapper.writeValueAsString(transferDto);

        mockMvc.perform(post("/user/cards/transfer")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transferJson))
                                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().string("Transfer successful"));
    }

    @Test
    void accessWithoutAuth_ShouldReturnUnauthorized() throws Exception {
        SecurityContextHolder.clearContext();
        mockMvc.perform(get("/user/cards"))
                .andDo(print())
                .andExpect(status().isUnauthorized());
    }
}
