package com.brian.transaction_importer_spring.controller.api;

import com.brian.transaction_importer_spring.dto.TransactionDTO;
import com.brian.transaction_importer_spring.dto.TransactionSearchDTO;
import com.brian.transaction_importer_spring.entity.Category;
import com.brian.transaction_importer_spring.entity.Transaction;
import com.brian.transaction_importer_spring.repository.CategoryRepository;
import com.brian.transaction_importer_spring.repository.TransactionRepository;
import com.brian.transaction_importer_spring.service.TransactionImporterService;
import com.brian.transaction_importer_spring.service.TransactionService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@AllArgsConstructor
@Slf4j
@RequestMapping("/api/transactions")
public class TransactionApiController {

    private TransactionService transactionService;

    private TransactionImporterService transactionImporterService;

    private TransactionRepository transactionRepository;

    private CategoryRepository categoryRepository;

    @GetMapping
    public List<TransactionDTO> getTransactions(
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String vendor,
            @RequestParam(required = false) String notes,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {

        TransactionSearchDTO searchDTO = new TransactionSearchDTO();
        searchDTO.setDescription(description);
        searchDTO.setCategory(category);
        searchDTO.setVendor(vendor);
        searchDTO.setNotes(notes);

        // Parse dates if provided
        if (startDate != null && !startDate.isEmpty()) {
            searchDTO.setStartDate(Timestamp.valueOf(startDate + " 00:00:00"));
        }
        if (endDate != null && !endDate.isEmpty()) {
            searchDTO.setEndDate(Timestamp.valueOf(endDate + " 23:59:59"));
        }

        return transactionService.searchTransactions(searchDTO);
    }

    @GetMapping("/")
    public List<TransactionDTO> listTransactions() {
        return transactionRepository.findTop100ByOrderByIdDesc().stream().map(TransactionDTO::new).collect(Collectors.toList());
    }

    @GetMapping("/unknown")
    public List<TransactionDTO> listUnknownTransactions() {
        Category unknown = categoryRepository.findByName("Unknown");
        return transactionRepository.findTransactionByCategory(unknown).stream().map(TransactionDTO::new).collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public TransactionDTO findTransactionJsonById(@PathVariable final Long id) {
        Transaction transaction = transactionRepository.findById(id).get();
        if (transaction == null) {
            return null;
        }

        return new TransactionDTO(transaction);
    }

    @DeleteMapping("/{id}")
    @Transactional
    public void deleteTransactionById(@PathVariable final Long id) {
        transactionRepository.deleteById(id);
    }

    @Deprecated(forRemoval = true)
    @PostMapping("/{id}")
    @Transactional
    public TransactionDTO updateTransaction(@PathVariable final Long id, @RequestBody final TransactionDTO transactionDTO) {
        Optional<Transaction> updatedTransaction = transactionService.updateTransaction(id, transactionDTO);
        if (updatedTransaction.isPresent()) {
            return new TransactionDTO(updatedTransaction.get());
        } else {
            throw new NullPointerException("Transaction not found with id " + id);
        }
    }

    @PutMapping("/{id}")
    @Transactional
    public TransactionDTO updateTransactionWithPut(@PathVariable final Long id, @RequestBody final TransactionDTO transactionDTO) {
        Optional<Transaction> updatedTransaction = transactionService.updateTransaction(id, transactionDTO);
        if (updatedTransaction.isPresent()) {
            return new TransactionDTO(updatedTransaction.get());
        } else {
            throw new NullPointerException("Transaction not found with id " + id);
        }
    }

    @PostMapping("/create")
    @Transactional
    public TransactionDTO createTransaction(@RequestBody final TransactionDTO transactionDTO) {
        Optional<Transaction> createdTransaction = transactionService.createTransaction(transactionDTO);
        if (createdTransaction.isPresent()) {
            return new TransactionDTO(createdTransaction.get());
        } else {
            throw new NullPointerException("Transaction could not be created");
        }
    }

    @PostMapping(value = "/import")
    @Transactional
    public ResponseEntity<List<TransactionDTO>> importTransactions(@RequestBody String content) {
        try {
            List<TransactionDTO> transactions = transactionImporterService.importTransactions(content);
            return ResponseEntity.ok(transactions);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping(value = "/mail/import")
    @Transactional
    public ResponseEntity<List<TransactionDTO>> importMailTransactions() {
        try {
            List<TransactionDTO> transactions = transactionImporterService.importMailTransactions();
            return ResponseEntity.ok(transactions);
        } catch (Exception e) {
            log.error("Error while importing mail transactions", e);
            return ResponseEntity.badRequest().build();
        }
    }
}
