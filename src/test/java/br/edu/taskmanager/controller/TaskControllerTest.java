package br.edu.taskmanager.controller;

import br.edu.taskmanager.entity.TaskStatus;
import br.edu.taskmanager.service.TaskService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TaskController.class)
class TaskControllerTest {
    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    TaskService taskService;

    @Test
    void shouldReturnBadRequestJsonForInvalidStatus() throws Exception {
        mockMvc.perform(get("/api/tasks").param("status", "FOO"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Dados inválidos"))
                .andExpect(jsonPath("$.errors.status").value("Parâmetro inválido"));
    }

    @Test
    void shouldSearchByTitleOnly() throws Exception {
        // Arrange
        when(taskService.search("copilot", null)).thenReturn(java.util.List.of());
        // Act
        var result = mockMvc.perform(get("/api/tasks").param("title", "copilot"));
        // Assert
        result.andExpect(status().isOk());
        verify(taskService).search("copilot", null);
    }

    @Test
    void shouldSearchByStatusOnly() throws Exception {
        // Arrange
        when(taskService.search(null, TaskStatus.PENDING)).thenReturn(java.util.List.of());
        // Act
        var result = mockMvc.perform(get("/api/tasks").param("status", "PENDING"));
        // Assert
        result.andExpect(status().isOk());
        verify(taskService).search(null, TaskStatus.PENDING);
    }

    @Test
    void shouldSearchByTitleAndStatus() throws Exception {
        // Arrange
        when(taskService.search("copilot", TaskStatus.DONE)).thenReturn(java.util.List.of());
        // Act
        var result = mockMvc.perform(get("/api/tasks")
                .param("title", "copilot")
                .param("status", "DONE"));
        // Assert
        result.andExpect(status().isOk());
        verify(taskService).search("copilot", TaskStatus.DONE);
    }
}
