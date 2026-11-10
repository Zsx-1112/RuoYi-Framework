package com.ruoyi.aiedu.controller;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Method;
import java.util.Arrays;

import org.junit.jupiter.api.Test;

import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.common.security.annotation.RequiresRoles;

class AiCourseManagementControllerAuthorizationTest {

    @Test
    void scheduleEndpointsDeclareExpectedPermissions() {
        assertPermission(AiScheduleController.class, "list", "aiedu:schedule:list");
        assertPermission(AiScheduleController.class, "add", "aiedu:schedule:add");
        assertPermission(AiScheduleController.class, "edit", "aiedu:schedule:edit");
        assertPermission(AiScheduleController.class, "remove", "aiedu:schedule:remove");
        assertPermission(AiScheduleController.class, "generateSessions", "aiedu:schedule:generate");
    }

    @Test
    void semesterWriteEndpointsRequireAdminRole() {
        assertRole(AiSemesterController.class, "add", "admin");
        assertRole(AiSemesterController.class, "edit", "admin");
        assertRole(AiSemesterController.class, "remove", "admin");
    }

    @Test
    void sessionEndpointsDeclareExpectedPermissions() {
        assertPermission(AiClassSessionController.class, "list", "aiedu:session:list");
        assertPermission(AiClassSessionController.class, "start", "aiedu:session:start");
        assertPermission(AiClassSessionController.class, "end", "aiedu:session:end");
        assertPermission(AiClassSessionController.class, "cancel", "aiedu:session:end");
    }

    @Test
    void adminBackofficeEndpointsDeclareExpectedPermissions() {
        assertPermission(AiAdminOrderController.class, "list", "aiedu:order:list");
        assertPermission(AiAdminOrderController.class, "getInfo", "aiedu:order:query");
        assertPermission(AiAdminOrderController.class, "refund", "aiedu:order:refund");

        assertPermission(AiAdminPlanController.class, "add", "aiedu:plan:add");
        assertPermission(AiAdminPlanController.class, "editStatus", "aiedu:plan:edit");

        assertPermission(AiAdminQuotaController.class, "adjust", "aiedu:quota:edit");

        assertPermission(AiAdminLessonPackageController.class, "remove", "aiedu:lesson-package:remove");

        assertPermission(AiLessonAccountController.class, "adjust", "aiedu:lesson:adjust");
    }

    private void assertRole(Class<?> controller, String methodName, String expectedRole) {
        Method method = methodNamed(controller, methodName);
        RequiresRoles annotation = method.getAnnotation(RequiresRoles.class);
        assertThat(annotation)
                .as("%s.%s must declare @RequiresRoles", controller.getSimpleName(), methodName)
                .isNotNull();
        assertThat(annotation.value()).containsExactly(expectedRole);
    }

    private void assertPermission(Class<?> controller, String methodName, String expectedPermission) {
        Method method = methodNamed(controller, methodName);
        RequiresPermissions annotation = method.getAnnotation(RequiresPermissions.class);
        assertThat(annotation)
                .as("%s.%s must declare @RequiresPermissions", controller.getSimpleName(), methodName)
                .isNotNull();
        assertThat(annotation.value()).containsExactly(expectedPermission);
    }

    private Method methodNamed(Class<?> controller, String methodName) {
        return Arrays.stream(controller.getDeclaredMethods())
                .filter(candidate -> candidate.getName().equals(methodName))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Missing controller method: " + methodName));
    }
}