package com.tutordesk.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDate;
import java.time.YearMonth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Transactional
class TutordeskWorkflowIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
    }

    @Test
    void fullMultiRoleEndToEndFlow() throws Exception {
        // 1. Owner logs in
        String ownerToken = login("admin@tutordesk.com", "Admin@123", false);

        // 2. Owner creates Branch, Subject, and Manager
        JsonNode branch = postJson("/api/branches", ownerToken, """
                {"name":"North Branch","address":"12 Main St","shareType":"PERCENTAGE","shareValue":20}
                """);
        long branchId = branch.get("id").asLong();

        JsonNode subject = postJson("/api/subjects", ownerToken, """
                {"code":"PHY10","name":"Physics","classLevel":10}
                """);
        long subjectId = subject.get("id").asLong();

        postJson("/api/managers", ownerToken, """
                {"fullName":"Maya Manager","email":"maya@tutordesk.com","phone":"9111111111","tempPassword":"Temp@123","branchId":%d}
                """.formatted(branchId));

        // 3. Owner uploads Study Material & Master Test
        MockMultipartFile pdf = new MockMultipartFile("file", "notes.pdf", "application/pdf", "hello".getBytes());
        MvcResult matResult = mockMvc.perform(multipart("/api/materials")
                        .file(pdf)
                        .param("subjectId", String.valueOf(subjectId))
                        .param("classLevel", "10")
                        .param("title", "Kinematics Notes")
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk())
                .andReturn();
        long materialId = objectMapper.readTree(matResult.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(get("/api/materials/" + materialId + "/download-url")
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.url").isNotEmpty());

        mockMvc.perform(delete("/api/materials/" + materialId)
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isNoContent());

        // 4. Manager logs in (mustResetPassword=true), resets password, provisions Teacher & Student
        String managerToken = login("9111111111", "Temp@123", true);
        mockMvc.perform(patch("/api/auth/reset-password")
                        .header("Authorization", "Bearer " + managerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"newPassword\":\"Manager@123\"}"))
                .andExpect(status().isOk());

        JsonNode teacher = postJson("/api/teachers", managerToken, """
                {"fullName":"Ravi Teacher","email":"ravi@tutordesk.com","phone":"9222222222","tempPassword":"Teach@123","salaryType":"ATTENDANCE_PRORATED","baseSalary":30000,"joinedDate":"2026-01-10","subjectIds":[%d]}
                """.formatted(subjectId));
        long teacherId = teacher.get("id").asLong();

        JsonNode student = postJson("/api/students", managerToken, """
                {"fullName":"Aarav Student","classLevel":10,"guardianPhone":"9333333333"}
                """);
        long studentId = student.get("id").asLong();

        // 5. Manager creates Batch, enrolls Student, adds Timetable + verifies clash returns 409
        JsonNode batch = postJson("/api/batches", managerToken, """
                {"name":"Class 10 Evening Physics","classLevel":10,"subjectId":%d,"teacherId":%d,"academicYear":"2026-27"}
                """.formatted(subjectId, teacherId));
        long batchId = batch.get("id").asLong();

        postJson("/api/batches/" + batchId + "/students", managerToken, """
                {"studentIds":[%d]}
                """.formatted(studentId));

        postJson("/api/timetables", managerToken, """
                {"batchId":%d,"dayOfWeek":"MON","startTime":"16:00","endTime":"17:00"}
                """.formatted(batchId));

        mockMvc.perform(post("/api/timetables")
                        .header("Authorization", "Bearer " + managerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"batchId":%d,"dayOfWeek":"MON","startTime":"16:30","endTime":"17:30"}
                                """.formatted(batchId)))
                .andExpect(status().isConflict());

        // 6. Manager marks Teacher Attendance, generates Fees (partial + paid), Salary, and submits Revenue Share
        String today = LocalDate.now().toString();
        String month = YearMonth.now().toString();

        postJson("/api/attendance/teachers", managerToken, """
                {"attendanceDate":"%s","items":[{"teacherId":%d,"status":"PRESENT"}]}
                """.formatted(today, teacherId));

        JsonNode fees = postJson("/api/fees/generate", managerToken, """
                {"billingMonth":"%s","amountDue":2000,"dueDate":"%s"}
                """.formatted(month, today));
        long feeId = fees.get(0).get("id").asLong();

        postJson("/api/fees/" + feeId + "/pay", managerToken, "{\"amount\":500}");
        JsonNode paidFee = postJson("/api/fees/" + feeId + "/pay", managerToken, "{\"amount\":1500}");
        assertThat(paidFee.get("status").asText()).isEqualTo("PAID");

        JsonNode salaries = postJson("/api/salaries/generate", managerToken, "{\"month\":\"" + month + "\"}");
        long salaryId = salaries.get(0).get("id").asLong();
        mockMvc.perform(patch("/api/salaries/" + salaryId + "/pay")
                        .header("Authorization", "Bearer " + managerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PAID"));

        JsonNode share = postJson("/api/revenue-shares/generate", managerToken, "{\"month\":\"" + month + "\"}");
        long shareId = share.get("id").asLong();
        assertThat(share.get("expectedAmount").asDouble()).isEqualTo(400.0);

        mockMvc.perform(patch("/api/revenue-shares/" + shareId + "/submit")
                        .header("Authorization", "Bearer " + managerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"paidAmount\":400,\"paymentRef\":\"UPI-998877\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUBMITTED"));

        // 7. Teacher logs in, resets password, marks Student Attendance, creates Batch Test, saves Marks
        String teacherToken = login("ravi@tutordesk.com", "Teach@123", true);
        mockMvc.perform(patch("/api/auth/reset-password")
                        .header("Authorization", "Bearer " + teacherToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"newPassword\":\"Teacher@123\"}"))
                .andExpect(status().isOk());

        // Teacher cannot create a student (403 RBAC check)
        mockMvc.perform(post("/api/students")
                        .header("Authorization", "Bearer " + teacherToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"Hack\",\"classLevel\":10,\"guardianPhone\":\"9444444444\"}"))
                .andExpect(status().isForbidden());

        postJson("/api/attendance/students", teacherToken, """
                {"batchId":%d,"attendanceDate":"%s","items":[{"studentId":%d,"status":"PRESENT"}]}
                """.formatted(batchId, today, studentId));

        JsonNode batchTest = postJson("/api/batch-tests", teacherToken, """
                {"batchId":%d,"title":"Weekly Quiz 1","testDate":"%s","totalMarks":50}
                """.formatted(batchId, today));
        long batchTestId = batchTest.get("id").asLong();

        JsonNode marks = postJson("/api/batch-tests/" + batchTestId + "/marks", teacherToken, """
                {"items":[{"studentId":%d,"marksObtained":42,"remarks":"Good job"}]}
                """.formatted(studentId));
        assertThat(marks.get(0).get("passed").asBoolean()).isTrue();

        // 8. Owner verifies submitted Revenue Share
        mockMvc.perform(patch("/api/revenue-shares/" + shareId + "/verify")
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("VERIFIED"));

        // 8b. Task Checklists: Owner creates -> Lower hierarchy completes -> Higher level verifies
        JsonNode l3Created = postJson("/api/checklists", ownerToken, """
                {"checklistGroup":"Daily Audit","title":"Submit attendance log","branchId":%d,"targetRole":"TEACHER"}
                """.formatted(branchId));
        long l3TaskId = l3Created.get(0).get("id").asLong();

        JsonNode l2Created = postJson("/api/checklists", ownerToken, """
                {"checklistGroup":"Monthly Ops","title":"Review unit budget","branchId":%d,"targetRole":"MANAGER"}
                """.formatted(branchId));
        long l2TaskId = l2Created.get(0).get("id").asLong();

        mockMvc.perform(patch("/api/checklists/" + l3TaskId + "/complete")
                        .header("Authorization", "Bearer " + teacherToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"completionNote\":\"Logged for today\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        mockMvc.perform(patch("/api/checklists/" + l3TaskId + "/verify")
                        .header("Authorization", "Bearer " + managerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("VERIFIED"));

        mockMvc.perform(patch("/api/checklists/" + l2TaskId + "/complete")
                        .header("Authorization", "Bearer " + managerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        // Manager cannot self-verify a Level 2 task (403); Owner verifies it
        mockMvc.perform(patch("/api/checklists/" + l2TaskId + "/verify")
                        .header("Authorization", "Bearer " + managerToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(patch("/api/checklists/" + l2TaskId + "/verify")
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("VERIFIED"));

        // 9. Dashboards respond cleanly for all 3 roles
        mockMvc.perform(get("/api/dashboard/owner").header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/dashboard/manager").header("Authorization", "Bearer " + managerToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/dashboard/teacher").header("Authorization", "Bearer " + teacherToken))
                .andExpect(status().isOk());
    }

    private String login(String identifier, String password, boolean expectReset) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"identifier":"%s","password":"%s"}
                                """.formatted(identifier, password)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mustResetPassword").value(expectReset))
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).get("token").asText();
    }

    private JsonNode postJson(String path, String token, String body) throws Exception {
        MvcResult res = mockMvc.perform(post(path)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString());
    }
}
