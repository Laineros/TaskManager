package com.github.laineros.taskmanager

import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.MethodOrderer
import org.junit.jupiter.api.Order
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestMethodOrder
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.ApplicationContext
import org.springframework.http.MediaType
import org.springframework.test.web.reactive.server.WebTestClient
import reactor.test.StepVerifier
import java.time.Duration
import java.time.LocalDate

/**
 * Интеграционные проверки по сценариям из задания (аналог curl к localhost:8080).
 *
 * Примечание: в API у [com.github.laineros.taskmanager.dto.request.CreateTaskRequest] стоит
 * `@FutureOrPresent` для `deadline`, поэтому тело с `"deadline":"2024-12-31"` при текущей дате после 2024
 * даёт **400** — это ожидаемо; успешное создание задачи в тесте использует дату в будущем.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestMethodOrder(MethodOrderer.OrderAnnotation::class)
class AssignmentCurlScenariosIntegrationTest(
    @Autowired private val applicationContext: ApplicationContext,
) {
    private val client: WebTestClient by lazy {
        WebTestClient.bindToApplicationContext(applicationContext).build()
    }

    @Test
    @Order(1)
    @DisplayName("POST /api/users — создать пользователя (как в задании)")
    fun createUser_likeCurl() {
        client
            .post()
            .uri("/api/users")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue("""{"name":"Алексей","email":"alex@mail.ru"}""")
            .exchange()
            .expectStatus()
            .isCreated
            .expectBody()
            .jsonPath("$.id")
            .isEqualTo(1)
            .jsonPath("$.name")
            .isEqualTo("Алексей")
            .jsonPath("$.email")
            .isEqualTo("alex@mail.ru")
    }

    @Test
    @Order(2)
    @DisplayName("POST /api/tasks — создать задачу (дедлайн в будущем из‑за @FutureOrPresent)")
    fun createTask_likeCurlWithValidDeadline() {
        val deadline = LocalDate.now().plusMonths(6)
        val body =
            """{"userId":1,"title":"Изучить корутины","deadline":"$deadline"}"""

        client
            .post()
            .uri("/api/tasks")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(body)
            .exchange()
            .expectStatus()
            .isCreated
            .expectBody()
            .jsonPath("$.userId")
            .isEqualTo(1)
            .jsonPath("$.title")
            .isEqualTo("Изучить корутины")
            .jsonPath("$.completed")
            .isEqualTo(false)
    }

    @Test
    @Order(3)
    @DisplayName("POST /api/tasks с deadline из примера задания (2024-12-31) — 400, если дата уже в прошлом")
    fun createTask_assignmentDeadlinePast_returns400() {
        client
            .post()
            .uri("/api/tasks")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(
                """{"userId":1,"title":"Изучить корутины","deadline":"2024-12-31"}""",
            ).exchange()
            .expectStatus()
            .isBadRequest
            .expectBody()
            .jsonPath("$.message")
            .isEqualTo("Validation failed")
            .jsonPath("$.errors.deadline")
            .exists()
    }

    @Test
    @Order(4)
    @DisplayName("GET /api/tasks/user/1/dashboard — сводка (async на сервисе)")
    fun dashboard_likeCurl() {
        client
            .get()
            .uri("/api/tasks/user/1/dashboard")
            .exchange()
            .expectStatus()
            .isOk
            .expectBody()
            .jsonPath("$.user.id")
            .isEqualTo(1)
            .jsonPath("$.user.email")
            .isEqualTo("alex@mail.ru")
            .jsonPath("$.totalTasks")
            .isEqualTo(1)
            .jsonPath("$.completedTasks")
            .isEqualTo(0)
            .jsonPath("$.activeTasks")
            .isEqualTo(1)
    }

    @Test
    @Order(5)
    @DisplayName("GET /api/tasks/user/1/stream — text/event-stream (Flow)")
    fun streamTasks_likeCurl() {
        val chunks =
            client
                .get()
                .uri("/api/tasks/user/1/stream")
                .accept(MediaType.TEXT_EVENT_STREAM)
                .exchange()
                .expectStatus()
                .isOk
                .expectHeader()
                .contentTypeCompatibleWith(MediaType.TEXT_EVENT_STREAM)
                .returnResult(String::class.java)
                .responseBody

        StepVerifier
            .create(chunks.take(1).timeout(Duration.ofSeconds(5)))
            .expectNextMatches { it.isNotBlank() }
            .verifyComplete()
    }

    @Test
    @Order(6)
    @DisplayName("POST /api/tasks — валидация: 400 и понятные errors (как curl с userId:-1 и пустым title)")
    fun createTask_validationErrors_likeCurl() {
        client
            .post()
            .uri("/api/tasks")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue("""{"userId":-1,"title":""}""")
            .exchange()
            .expectStatus()
            .isBadRequest
            .expectBody()
            .jsonPath("$.message")
            .isEqualTo("Validation failed")
            .jsonPath("$.errors.userId")
            .exists()
            .jsonPath("$.errors.title")
            .exists()
    }
}
