package com.api.controller.test;

import com.api.controller.StockController;
import com.api.model.Stock;
import com.api.repo.StockRepository;
import com.api.service.StockService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(StockController.class)
class StockControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private StockService stockService;

    //@MockBean
    //private StockRepository stockRepository;

    @Autowired
    private ObjectMapper objectMapper;

    // Test for POST /addStock
    @Test
    void testAddingStocks() throws Exception {
        Stock stock = new Stock(1, "NHPC", new BigDecimal("640.50"));
        Mockito.when(stockService.saveStockDetails(any(Stock.class))).thenReturn(stock);

        mockMvc.perform(post("/stock/addStock")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(stock)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sId").value(1))
                .andExpect(jsonPath("$.name").value("NHPC"))
                .andExpect(jsonPath("$.price").value(640.50));
    }

    // Negative test: invalid stock (name missing, price null)
    @Test
    void testAddingStocksValidationError() throws Exception {
        Stock stock = new Stock(null, "", null); // invalid

        mockMvc.perform(post("/stock/addStock")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(stock)))
                .andExpect(status().isBadRequest());
    }

    // Test for GET /getById/{sid}
    @Test
    void testFetchStockDetails() throws Exception {
        Stock stock = new Stock(1, "TCS", new BigDecimal("3200.00"));
        Mockito.when(stockService.getOneStock(1)).thenReturn(stock);

        mockMvc.perform(get("/stock/getById/{sid}", 1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sId").value(1))
                .andExpect(jsonPath("$.name").value("TCS"))
                .andExpect(jsonPath("$.price").value(3200.00));
    }

    // Test for GET /getAllStocks
    @Test
    void testFetchAllStockDetails() throws Exception {
        List<Stock> stocks = Arrays.asList(
                new Stock(1, "TCS", new BigDecimal("3200.00")),
                new Stock(2, "Infosys", new BigDecimal("1500.00"))
        );
        Mockito.when(stockService.getStockDetails()).thenReturn(stocks);

        mockMvc.perform(get("/stock/getAllStocks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("TCS"))
                .andExpect(jsonPath("$[1].name").value("Infosys"));
    }

    // Test for PUT /updateStock
    @Test
    void testUpdateStockDetails() throws Exception {
        Stock stock = new Stock(1, "Wipro", new BigDecimal("550.00"));

        Mockito.doNothing().when(stockService).updateStockDetails(any(Stock.class));

        mockMvc.perform(put("/stock/updateStock")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(stock)))
                .andExpect(status().isOk())
                .andExpect(content().string("Stock updated successfully."));
    }

    // Test for DELETE /delete/{sid}
    @Test
    void testDeleteOneStock() throws Exception {
        Mockito.doNothing().when(stockService).deleteOneStock(1);

        mockMvc.perform(delete("/stock/delete/{sid}", 1))
                .andExpect(status().isOk())
                .andExpect(content().string("Stock with 1 deleted succesfully"));
    }

    // Test for DELETE /deleteAll
    @Test
    void testDeleteAllStocks() throws Exception {
        Mockito.doNothing().when(stockService).deleteAllStockDetails();

        mockMvc.perform(delete("/stock/deleteAll"))
                .andExpect(status().isOk())
                .andExpect(content().string("All records deleted successfully.."));
    }

    // Test for GET /getUser/{uid}
    @Test
    void testFetchUserDetailByStockId() throws Exception {
        String mockUserResponse = "User with stocks";
        Mockito.when(stockService.getUserDetailsByStockId(eq(1001))).thenReturn(mockUserResponse);

        mockMvc.perform(get("/stock/getUser/{uid}", 1001))
                .andExpect(status().isOk())
                .andExpect(content().string("User with stocks"));
    }
}
