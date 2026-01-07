package com.example.online_banking_system.dto;

// 19. DTO (Clean API Response) — calm, clear, file-by-file.
// Stop returning JPA entities (which expose account, user, password)
//Return only safe, required fields to the client.
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TransactionResponseDTO {

    private Long id;
    private String type;
    private BigDecimal amount;
    private BigDecimal balanceAfter;
    private LocalDateTime timestamp;

    public TransactionResponseDTO(
            Long id,
            String type,
            BigDecimal amount,
            BigDecimal balanceAfter,
            LocalDateTime timestamp
    ){
        this.id = id;
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.timestamp = timestamp;
    }

    public Long getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public BigDecimal getBalanceAfter() {
        return balanceAfter;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

}
