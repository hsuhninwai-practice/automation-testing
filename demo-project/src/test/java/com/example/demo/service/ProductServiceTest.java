package com.example.demo.service;

import com.example.demo.exception.ProductNotFoundException;
import com.example.demo.model.Product;
import com.example.demo.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository repository;

    @InjectMocks
    private ProductService service;

    private Product sample;

    @BeforeEach
    void setUp() {
        sample = new Product("Keyboard", 25000);
        sample.setId(1L);
    }

    @Test
    void getAll_returnsAllProducts() {
        when(repository.findAll()).thenReturn(List.of(sample));

        List<Product> result = service.getAll();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Keyboard");
    }

    @Test
    void getById_whenExists_returnsProduct() {
        when(repository.findById(1L)).thenReturn(Optional.of(sample));

        Product result = service.getById(1L);

        assertThat(result.getName()).isEqualTo("Keyboard");
    }

    @Test
    void getById_whenMissing_throwsNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(99L))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void create_savesAndReturnsProduct() {
        when(repository.save(any(Product.class))).thenReturn(sample);

        Product result = service.create(new Product("Keyboard", 25000));

        assertThat(result.getId()).isEqualTo(1L);
        verify(repository, times(1)).save(any(Product.class));
    }

    @Test
    void delete_whenMissing_throwsNotFound() {
        when(repository.existsById(anyLong())).thenReturn(false);

        assertThatThrownBy(() -> service.delete(5L))
                .isInstanceOf(ProductNotFoundException.class);

        verify(repository, never()).deleteById(anyLong());
    }
}
