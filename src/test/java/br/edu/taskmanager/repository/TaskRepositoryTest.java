package br.edu.taskmanager.repository;

import br.edu.taskmanager.entity.Task;
import br.edu.taskmanager.entity.TaskStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
class TaskRepositoryTest {
    @Autowired
    TaskRepository repository;

    @BeforeEach
    void setup() {
        repository.deleteAll();
        repository.saveAll(List.of(
                new Task("Estudar Copilot", "Primeira tarefa", TaskStatus.PENDING),
                new Task("Aprender Spring", "Segunda tarefa", TaskStatus.PENDING),
                new Task("COPILOT Avancado", "Terceira tarefa", TaskStatus.DONE)
        ));
    }

    @Test
    void shouldSearchTitleIgnoringCase() {
        // Arrange
        String title = "copilot";
        // Act
        var result = repository.search(title, null);
        // Assert
        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(task ->
                task.getTitle().toLowerCase().contains(title)));
    }

    @Test
    void shouldSearchWithCombinedTitleAndStatusFilters() {
        // Arrange
        String title = "copilot";
        TaskStatus status = TaskStatus.PENDING;
        // Act
        var result = repository.search(title, status);
        // Assert
        assertEquals(1, result.size());
        assertEquals("Estudar Copilot", result.getFirst().getTitle());
        assertEquals(TaskStatus.PENDING, result.getFirst().getStatus());
    }

    @Test
    void shouldSearchByStatusWithoutTitle() {
        // Arrange
        TaskStatus status = TaskStatus.PENDING;
        // Act
        var result = repository.search(null, status);
        // Assert
        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(task -> task.getStatus() == status));
    }

    @Test
    void shouldReturnAllTasksWithoutFilters() {
        // Arrange
        int expectedTaskCount = 3;
        // Act
        var result = repository.search(null, null);
        // Assert
        assertEquals(expectedTaskCount, result.size());
    }
}
