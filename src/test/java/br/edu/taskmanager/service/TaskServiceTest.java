package br.edu.taskmanager.service;
import static org.junit.jupiter.api.Assertions.*; import static org.mockito.Mockito.*;
import br.edu.taskmanager.dto.TaskRequest; import br.edu.taskmanager.entity.*; import br.edu.taskmanager.exception.TaskNotFoundException; import br.edu.taskmanager.repository.TaskRepository;
import java.util.List;
import java.util.Optional; import org.junit.jupiter.api.*; import org.mockito.*;
class TaskServiceTest {
 @Mock TaskRepository repository; @InjectMocks TaskService service;
 @BeforeEach void setup(){MockitoAnnotations.openMocks(this);}
 @Test void shouldSearchWithNormalizedTitleAndStatus(){
  when(repository.search("Copilot",TaskStatus.PENDING)).thenReturn(List.of());
  service.search("  Copilot  ",TaskStatus.PENDING);
  verify(repository).search("Copilot",TaskStatus.PENDING);
 }
 @Test void shouldSearchByTitleOnly(){
  // Arrange
  when(repository.search("Copilot",null)).thenReturn(List.of());
  // Act
  var result=service.search("  Copilot  ",null);
  // Assert
  assertEquals(List.of(),result);
  verify(repository).search("Copilot",null);
 }
 @Test void shouldSearchByStatusOnly(){
  // Arrange
  when(repository.search(null,TaskStatus.PENDING)).thenReturn(List.of());
  // Act
  var result=service.search(null,TaskStatus.PENDING);
  // Assert
  assertEquals(List.of(),result);
  verify(repository).search(null,TaskStatus.PENDING);
 }
 @Test void shouldSearchByTitleAndStatus(){
  // Arrange
  when(repository.search("Copilot",TaskStatus.IN_PROGRESS)).thenReturn(List.of());
  // Act
  var result=service.search(" Copilot ",TaskStatus.IN_PROGRESS);
  // Assert
  assertEquals(List.of(),result);
  verify(repository).search("Copilot",TaskStatus.IN_PROGRESS);
 }
 @Test void shouldSearchWithNoFilters(){
  // Arrange
  when(repository.search(null,null)).thenReturn(List.of());
  // Act
  var result=service.search(null,null);
  // Assert
  assertEquals(List.of(),result);
  verify(repository).search(null,null);
 }
 @Test void shouldTreatBlankTitleAsNull(){
  // Arrange
  when(repository.search(null,TaskStatus.DONE)).thenReturn(List.of());
  // Act
  var result=service.search("   ",TaskStatus.DONE);
  // Assert
  assertEquals(List.of(),result);
  verify(repository).search(null,TaskStatus.DONE);
 }
 @Test void shouldCreateTaskWhenInputIsValid(){Task task=new Task("Estudar Copilot","Laboratório",TaskStatus.PENDING);when(repository.save(any(Task.class))).thenReturn(task);var result=service.create(new TaskRequest("Estudar Copilot","Laboratório",TaskStatus.PENDING));assertEquals("Estudar Copilot",result.title());verify(repository).save(any(Task.class));}
 @Test void shouldThrowWhenTaskDoesNotExist(){when(repository.findById(99L)).thenReturn(Optional.empty());assertThrows(TaskNotFoundException.class,()->service.findById(99L));}
 @Test void shouldDeleteExistingTask(){Task task=new Task("Tarefa válida","Descrição",TaskStatus.PENDING);when(repository.findById(1L)).thenReturn(Optional.of(task));service.delete(1L);verify(repository).delete(task);}
 @Test void shouldUpdateExistingTask(){Task task=new Task("Título antigo","Descrição",TaskStatus.PENDING);when(repository.findById(1L)).thenReturn(Optional.of(task));var result=service.update(1L,new TaskRequest("Título novo","Nova descrição",TaskStatus.DONE));assertEquals(TaskStatus.DONE,result.status());assertEquals("Título novo",result.title());}
}
