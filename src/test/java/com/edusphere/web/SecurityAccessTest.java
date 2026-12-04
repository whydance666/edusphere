package com.edusphere.web;

import com.edusphere.config.SecurityConfig;
import com.edusphere.controller.AdminController;
import com.edusphere.controller.CourseController;
import com.edusphere.controller.StudentController;
import com.edusphere.controller.TeacherController;
import com.edusphere.service.AssignmentService;
import com.edusphere.service.CourseService;
import com.edusphere.service.DashboardService;
import com.edusphere.service.EnrollmentService;
import com.edusphere.service.StatisticsService;
import com.edusphere.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Разграничение доступа по ролям на уровне HTTP (Spring Security). */
@WebMvcTest(controllers = {AdminController.class, TeacherController.class, StudentController.class, CourseController.class})
@Import(SecurityConfig.class)
class SecurityAccessTest {

    @Autowired MockMvc mvc;

    @MockBean StatisticsService statisticsService;
    @MockBean UserService userService;
    @MockBean CourseService courseService;
    @MockBean DashboardService dashboardService;
    @MockBean EnrollmentService enrollmentService;
    @MockBean AssignmentService assignmentService;

    @Test
    void anonymous_isRedirectedToLogin_forProtectedPages() throws Exception {
        mvc.perform(get("/student/dashboard")).andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
        mvc.perform(get("/admin/dashboard")).andExpect(status().is3xxRedirection());
    }

    @Test
    @WithMockUser(roles = "STUDENT")
    void student_cannotOpenAdminOrTeacherPages() throws Exception {
        mvc.perform(get("/admin/dashboard")).andExpect(status().isForbidden());
        mvc.perform(get("/teacher/courses/new")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "TEACHER")
    void teacher_cannotOpenAdminOrStudentPages_orEnroll() throws Exception {
        mvc.perform(get("/admin/users")).andExpect(status().isForbidden());
        mvc.perform(get("/student/dashboard")).andExpect(status().isForbidden());
        mvc.perform(post("/courses/1/enroll").with(csrf())).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "STUDENT")
    void postWithoutCsrfToken_isRejected() throws Exception {
        mvc.perform(post("/courses/1/enroll")).andExpect(status().isForbidden());
    }

    @Test
    void catalog_isPublic() throws Exception {
        mvc.perform(get("/courses")).andExpect(status().isOk());
    }
}
