package com.ecommerce.product.controller;

import com.ecommerce.product.dto.ProductResponse;
import com.ecommerce.product.exception.GlobalExceptionHandler;
import com.ecommerce.product.exception.ProductNotFoundException;
import com.ecommerce.product.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
@Import(GlobalExceptionHandler.class)
class ProductControllerTest {

    private static final String VALID_JSON = """
            {"name": "Laptop", "description": "Fast", "price": 999.99}""";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @Test
    void create_withValidRequest_returns201AndBody() throws Exception {
        when(productService.create(any())).thenReturn(response(1L));

        mockMvc.perform(json(post("/products"), VALID_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Laptop"))
                .andExpect(jsonPath("$.description").value("Fast"))
                .andExpect(jsonPath("$.price").value(999.99));
    }

    @Test
    void getById_whenProductExists_returns200AndBody() throws Exception {
        when(productService.getById(1L)).thenReturn(response(1L));

        mockMvc.perform(get("/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Laptop"));
    }

    @Test
    void getById_whenProductMissing_returns404() throws Exception {
        when(productService.getById(99L)).thenThrow(new ProductNotFoundException(99L));

        mockMvc.perform(get("/products/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Product with id: 99 is not found"));
    }

    @Test
    void getAll_returns200AndList() throws Exception {
        when(productService.getAll()).thenReturn(List.of(response(1L), response(2L)));

        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[1].id").value(2));
    }

    @Test
    void update_withValidRequest_returns200AndBody() throws Exception {
        when(productService.update(anyLong(), any())).thenReturn(response(1L));

        mockMvc.perform(json(put("/products/1"), VALID_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Laptop"));
    }

    @Test
    void update_whenProductMissing_returns404() throws Exception {
        when(productService.update(anyLong(), any())).thenThrow(new ProductNotFoundException(99L));

        mockMvc.perform(json(put("/products/99"), VALID_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void update_withBlankName_returns400() throws Exception {
        mockMvc.perform(json(put("/products/1"), """
                        {"name": "", "price": 10}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists());

        verifyNoInteractions(productService);
    }

    @Test
    void delete_whenProductExists_returns204() throws Exception {
        mockMvc.perform(delete("/products/1"))
                .andExpect(status().isNoContent());

        verify(productService).delete(1L);
    }

    @Test
    void delete_whenProductMissing_returns404() throws Exception {
        doThrow(new ProductNotFoundException(99L)).when(productService).delete(99L);

        mockMvc.perform(delete("/products/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void create_withBlankName_returns400() throws Exception {
        mockMvc.perform(json(post("/products"), """
                        {"name": "   ", "price": 10}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists());

        verifyNoInteractions(productService);
    }

    @Test
    void create_withNameLongerThan100_returns400() throws Exception {
        mockMvc.perform(json(post("/products"), body("a".repeat(101), "ok", "10")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists());

        verifyNoInteractions(productService);
    }

    @Test
    void create_withDescriptionLongerThan1000_returns400() throws Exception {
        mockMvc.perform(json(post("/products"), body("Laptop", "d".repeat(1001), "10")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.description").exists());

        verifyNoInteractions(productService);
    }

    @Test
    void create_withNullPrice_returns400() throws Exception {
        mockMvc.perform(json(post("/products"), """
                        {"name": "Laptop"}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.price").exists());

        verifyNoInteractions(productService);
    }

    @Test
    void create_withZeroPrice_returns400() throws Exception {
        mockMvc.perform(json(post("/products"), body("Laptop", "ok", "0")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.price").exists());

        verifyNoInteractions(productService);
    }

    @Test
    void create_withNegativePrice_returns400() throws Exception {
        mockMvc.perform(json(post("/products"), body("Laptop", "ok", "-5.00")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.price").exists());

        verifyNoInteractions(productService);
    }

    private MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder builder, String content) {
        return builder.contentType(MediaType.APPLICATION_JSON).content(content);
    }

    private String body(String name, String description, String price) {
        return """
                {"name": "%s", "description": "%s", "price": %s}""".formatted(name, description, price);
    }

    private ProductResponse response(Long id) {
        return new ProductResponse(id, "Laptop", "Fast", new BigDecimal("999.99"));
    }
}
