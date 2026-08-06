package com.smartexpense.service;

import com.smartexpense.dto.ExpenseRequest;
import com.smartexpense.dto.ExpenseResponse;
import com.smartexpense.entity.Category;
import com.smartexpense.entity.Expense;
import com.smartexpense.entity.User;
import com.smartexpense.exception.ResourceNotFoundException;
import com.smartexpense.mapper.ExpenseMapper;
import com.smartexpense.repository.CategoryRepository;
import com.smartexpense.repository.ExpenseRepository;
import com.smartexpense.repository.UserRepository;
import com.smartexpense.service.impl.ExpenseServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ExpenseServiceTest {

    @Mock
    private ExpenseRepository expenseRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private ExpenseMapper expenseMapper;

    @InjectMocks
    private ExpenseServiceImpl expenseService;

    @Test
    void testCreateExpense_Success() {
        String email = "test@example.com";
        ExpenseRequest request = ExpenseRequest.builder()
                .title("Lunch")
                .description("Office lunch")
                .amount(BigDecimal.valueOf(15.50))
                .date(LocalDate.now())
                .paymentMethod("CASH")
                .categoryId(1L)
                .build();

        User user = User.builder()
                .id(1L)
                .email(email)
                .name("Test User")
                .build();

        Category category = Category.builder()
                .id(1L)
                .name("Food")
                .build();

        Expense expense = Expense.builder()
                .id(1L)
                .title("Lunch")
                .amount(BigDecimal.valueOf(15.50))
                .date(LocalDate.now())
                .paymentMethod(Expense.PaymentMethod.CASH)
                .user(user)
                .category(category)
                .build();

        ExpenseResponse response = ExpenseResponse.builder()
                .id(1L)
                .title("Lunch")
                .amount(BigDecimal.valueOf(15.50))
                .categoryName("Food")
                .build();

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(expenseRepository.save(any(Expense.class))).thenReturn(expense);
        when(expenseMapper.toExpenseResponse(any(Expense.class))).thenReturn(response);

        ExpenseResponse result = expenseService.createExpense(email, request);

        assertNotNull(result);
        assertEquals("Lunch", result.getTitle());
        assertEquals(BigDecimal.valueOf(15.50), result.getAmount());
        assertEquals("Food", result.getCategoryName());
        verify(userRepository).findByEmail(email);
        verify(categoryRepository).findById(1L);
        verify(expenseRepository).save(any(Expense.class));
        verify(expenseMapper).toExpenseResponse(any(Expense.class));
    }

    @Test
    void testGetExpenseById_Success() {
        String email = "test@example.com";
        Long expenseId = 1L;

        User user = User.builder()
                .id(1L)
                .email(email)
                .name("Test User")
                .build();

        Category category = Category.builder()
                .id(1L)
                .name("Food")
                .build();

        Expense expense = Expense.builder()
                .id(expenseId)
                .title("Lunch")
                .amount(BigDecimal.valueOf(15.50))
                .user(user)
                .category(category)
                .build();

        ExpenseResponse response = ExpenseResponse.builder()
                .id(expenseId)
                .title("Lunch")
                .amount(BigDecimal.valueOf(15.50))
                .categoryName("Food")
                .build();

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));
        when(expenseRepository.findById(expenseId)).thenReturn(Optional.of(expense));
        when(expenseMapper.toExpenseResponse(expense)).thenReturn(response);

        ExpenseResponse result = expenseService.getExpenseById(email, expenseId);

        assertNotNull(result);
        assertEquals(expenseId, result.getId());
        assertEquals("Lunch", result.getTitle());
        verify(userRepository).findByEmail(email);
        verify(expenseRepository).findById(expenseId);
    }

    @Test
    void testGetExpenseById_NotFound_ThrowsException() {
        String email = "test@example.com";
        Long expenseId = 99L;

        User user = User.builder()
                .id(1L)
                .email(email)
                .name("Test User")
                .build();

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));
        when(expenseRepository.findById(expenseId)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> expenseService.getExpenseById(email, expenseId));

        assertEquals("Expense not found with id: 99", exception.getMessage());
        verify(userRepository).findByEmail(email);
        verify(expenseRepository).findById(expenseId);
        verify(expenseMapper, never()).toExpenseResponse(any());
    }

    @Test
    void testDeleteExpense_Success() {
        String email = "test@example.com";
        Long expenseId = 1L;

        User user = User.builder()
                .id(1L)
                .email(email)
                .name("Test User")
                .build();

        Category category = Category.builder()
                .id(1L)
                .name("Food")
                .build();

        Expense expense = Expense.builder()
                .id(expenseId)
                .title("Lunch")
                .user(user)
                .category(category)
                .build();

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));
        when(expenseRepository.findById(expenseId)).thenReturn(Optional.of(expense));

        expenseService.deleteExpense(email, expenseId);

        verify(userRepository).findByEmail(email);
        verify(expenseRepository).findById(expenseId);
        verify(expenseRepository).deleteById(expenseId);
    }
}
