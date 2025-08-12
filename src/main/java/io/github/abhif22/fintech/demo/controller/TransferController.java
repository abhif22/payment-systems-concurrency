package io.github.abhif22.fintech.demo.controller;

import java.math.BigDecimal;
import java.util.Map;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.github.abhif22.fintech.demo.service.TransferServicePessimistic;

@RestController
@RequestMapping("/api/transfer")
public class TransferController {

    private final TransferServicePessimistic transferService;

    public TransferController(TransferServicePessimistic transferService) {
        this.transferService = transferService;
    }

    @PostMapping
    public String transfer(@RequestBody Map<String, Object> payload) {
        Long fromId = Long.valueOf(payload.get("fromId").toString());
        Long toId = Long.valueOf(payload.get("toId").toString());
        BigDecimal amount = new BigDecimal(payload.get("amount").toString());
        String targetCurrencyCode = payload.get("targetCurrency").toString();
        transferService.transfer(fromId, toId, amount, targetCurrencyCode);
        return "Transfer successful";
    }
}
