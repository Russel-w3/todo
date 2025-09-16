package org.example.todo;

import com.google.gson.Gson;
import com.jayway.jsonpath.JsonPath;
import org.example.todo.entity.Todo;
import org.example.todo.repository.TodoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class TodoControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TodoRepository todoRepository;

    @BeforeEach
    public void setUp() {
        todoRepository.deleteAll();
    }

    @Test
    void should_response_empty_list_when_index_with_no_any_todo() throws Exception {
        MockHttpServletRequestBuilder request = get("/todos")
                .contentType("application/json");

        mockMvc.perform(request)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void should_response_one_todo_when_index_with_one_todo() throws Exception {
        Todo todo = new Todo(null, "Buy milk", false);
        todoRepository.save(todo);

        MockHttpServletRequestBuilder request = get("/todos")
                .contentType("application/json");

        mockMvc.perform(request)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").exists())
                .andExpect(jsonPath("$[0].text").value("Buy milk"))
                .andExpect(jsonPath("$[0].done").value(false));
    }

    @Test
    void should_response_todo_when_create_todo() throws Exception {
        Gson gson = new Gson();
        String todo = gson.toJson(new Todo(null, "Buy milk", false));
        MockHttpServletRequestBuilder request = post("/todos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(todo);

        mockMvc.perform(request)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.text").value("Buy milk"))
                .andExpect(jsonPath("$.done").value(false));
    }

    @Test
    void should_return_unprocessable_error_when_create_todo_with_empty_text() throws Exception {
        Gson gson = new Gson();
        String todo = gson.toJson(new Todo(null, "", false));
        MockHttpServletRequestBuilder request = post("/todos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(todo);

        mockMvc.perform(request)
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void should_ignore_client_sent_id_when_create_todo() throws Exception {
        Gson gson = new Gson();
        String todo = gson.toJson(new Todo("1", "Buy milk", false));
        MockHttpServletRequestBuilder request = post("/todos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(todo);

        mockMvc.perform(request)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", not("1")))
                .andExpect(jsonPath("$.text").value("Buy milk"))
                .andExpect(jsonPath("$.done").value(false));
    }

    @Test
    void should_update_both_fields_when_put() throws Exception {
        Gson gson = new Gson();
        String todo = gson.toJson(new Todo(null, "Buy milk", false));
        String updatedTodo = gson.toJson(new Todo(null, "Buy bread", true));
        MockHttpServletRequestBuilder request = post("/todos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(todo);

        MvcResult result = mockMvc.perform(request)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.text").value("Buy milk"))
                .andExpect(jsonPath("$.done").value(false))
                .andReturn();

        String responseContent = result.getResponse().getContentAsString();
        String createdId = JsonPath.read(responseContent, "$.id");

        MockHttpServletRequestBuilder putRequest = put("/todos/" + createdId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(updatedTodo);

        mockMvc.perform(putRequest)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(createdId))
                .andExpect(jsonPath("$.text").value("Buy bread"))
                .andExpect(jsonPath("$.done").value(true));
    }

    @Test
    void should_ignore_surplus_id_when_put() throws Exception {
        Gson gson = new Gson();
        String todo = gson.toJson(new Todo(null, "Buy milk", false));
        String updatedTodo = gson.toJson(new Todo("surplus_id", "Buy bread", true));
        MockHttpServletRequestBuilder request = post("/todos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(todo);

        MvcResult result = mockMvc.perform(request)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.text").value("Buy milk"))
                .andExpect(jsonPath("$.done").value(false))
                .andReturn();

        String responseContent = result.getResponse().getContentAsString();
        String createdId = JsonPath.read(responseContent, "$.id");

        MockHttpServletRequestBuilder putRequest = put("/todos/" + createdId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(updatedTodo);

        mockMvc.perform(putRequest)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(createdId))
                .andExpect(jsonPath("$.text").value("Buy bread"))
                .andExpect(jsonPath("$.done").value(true));
    }

    @Test
    void should_reject_for_non_existing_id_when_put() throws Exception {
        Gson gson = new Gson();
        String todo = gson.toJson(new Todo(null, "Buy milk", false));
        MockHttpServletRequestBuilder request = put("/todos/" + "non-existing")
                .contentType(MediaType.APPLICATION_JSON)
                .content(todo);

        mockMvc.perform(request)
                .andExpect(status().isNotFound());
    }

    @Test
    void should_reject_for_an_empty_todo_when_put() throws Exception {
        Gson gson = new Gson();
        String todo = gson.toJson(new Todo(null, "Buy milk", false));
        String updatedTodo = gson.toJson(new Todo(null, null, null));
        MockHttpServletRequestBuilder request = post("/todos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(todo);

        MvcResult result = mockMvc.perform(request)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.text").value("Buy milk"))
                .andExpect(jsonPath("$.done").value(false))
                .andReturn();

        String responseContent = result.getResponse().getContentAsString();
        String createdId = JsonPath.read(responseContent, "$.id");

        MockHttpServletRequestBuilder putRequest = put("/todos/" + createdId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(updatedTodo);

        mockMvc.perform(putRequest)
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void should_remove_todo_when_delete() throws Exception {
        Gson gson = new Gson();
        String todo = gson.toJson(new Todo(null, "Buy milk", false));
        MockHttpServletRequestBuilder request = post("/todos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(todo);

        MvcResult result = mockMvc.perform(request)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.text").value("Buy milk"))
                .andExpect(jsonPath("$.done").value(false))
                .andReturn();

        String responseContent = result.getResponse().getContentAsString();
        String createdId = JsonPath.read(responseContent, "$.id");

        MockHttpServletRequestBuilder deleteRequest = delete("/todos/" + createdId)
                .contentType(MediaType.APPLICATION_JSON);

        mockMvc.perform(deleteRequest)
                .andExpect(status().isNoContent());
    }

    @Test
    void should_return_not_found_when_delete_with_non_existing_id() throws Exception {
        MockHttpServletRequestBuilder request = delete("/todos/" + "non-existing")
                .contentType(MediaType.APPLICATION_JSON);

        mockMvc.perform(request)
                .andExpect(status().isNotFound());
    }

    @Test
    void should_allow_cors() throws Exception {
        MockHttpServletRequestBuilder request = options("/todos")
                .header("Access-Control-Request-Method", "GET", "POST", "PUT", "DELETE")
                .header("Origin", "http://localhost:3000");

        mockMvc.perform(request)
                .andExpect(status().isOk());
    }
}
