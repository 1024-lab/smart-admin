package net.lab1024.sa.admin.module.system.support;

import net.lab1024.sa.base.common.domain.RequestUser;
import net.lab1024.sa.base.common.domain.ResponseDTO;
import net.lab1024.sa.base.common.enumeration.UserTypeEnum;
import net.lab1024.sa.base.common.util.SmartRequestUtil;
import net.lab1024.sa.base.handler.GlobalExceptionHandler;
import net.lab1024.sa.base.module.support.operatelog.OperateLogService;
import net.lab1024.sa.base.module.support.operatelog.domain.OperateLogQueryForm;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AdminOperateLogControllerTest {

    private static final String QUERY_URL = "/support/operateLog/page/query";
    private static final String LOGIN_URL = "/support/operateLog/page/query/login";

    private OperateLogService operateLogService;
    private LocalValidatorFactoryBean validator;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        operateLogService = mock(OperateLogService.class);
        when(operateLogService.queryByPage(any())).thenReturn(ResponseDTO.ok());

        AdminOperateLogController controller = new AdminOperateLogController();
        ReflectionTestUtils.setField(controller, "operateLogService", operateLogService);

        validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();

        RequestUser requestUser = mock(RequestUser.class);
        when(requestUser.getUserId()).thenReturn(100L);
        when(requestUser.getUserType()).thenReturn(UserTypeEnum.ADMIN_EMPLOYEE);
        SmartRequestUtil.setRequestUser(requestUser);
    }

    @AfterEach
    void tearDown() {
        SmartRequestUtil.remove();
        validator.destroy();
    }

    @Test
    void queryByPageRejectsMissingPageSize() throws Exception {
        mockMvc.perform(post(QUERY_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"pageNum\":1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(false))
                .andExpect(jsonPath("$.msg").value(containsString("每页数量不能为空")));
        verify(operateLogService, never()).queryByPage(any());
    }

    @Test
    void queryByPageRejectsMissingPageNum() throws Exception {
        mockMvc.perform(post(QUERY_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"pageSize\":10}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(false))
                .andExpect(jsonPath("$.msg").value(containsString("分页参数不能为空")));
        verify(operateLogService, never()).queryByPage(any());
    }

    @Test
    void queryByPageRejectsPageSizeAboveLimit() throws Exception {
        mockMvc.perform(post(QUERY_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"pageNum\":1,\"pageSize\":501}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(false))
                .andExpect(jsonPath("$.msg").value(containsString("每页最大为500")));
        verify(operateLogService, never()).queryByPage(any());
    }

    @Test
    void queryByPageAcceptsPageSizeAtLimit() throws Exception {
        mockMvc.perform(post(QUERY_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"pageNum\":1,\"pageSize\":500}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true));
        verify(operateLogService).queryByPage(any());
    }

    @Test
    void queryByPageLoginRejectsMissingPageSize() throws Exception {
        mockMvc.perform(post(LOGIN_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"pageNum\":1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(false))
                .andExpect(jsonPath("$.msg").value(containsString("每页数量不能为空")));
        verify(operateLogService, never()).queryByPage(any());
    }

    @Test
    void queryByPageLoginRejectsMissingPageNum() throws Exception {
        mockMvc.perform(post(LOGIN_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"pageSize\":10}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(false))
                .andExpect(jsonPath("$.msg").value(containsString("分页参数不能为空")));
        verify(operateLogService, never()).queryByPage(any());
    }

    @Test
    void queryByPageLoginRejectsPageSizeAboveLimit() throws Exception {
        mockMvc.perform(post(LOGIN_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"pageNum\":1,\"pageSize\":501}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(false))
                .andExpect(jsonPath("$.msg").value(containsString("每页最大为500")));
        verify(operateLogService, never()).queryByPage(any());
    }

    @Test
    void queryByPageLoginAcceptsPageSizeAtLimit() throws Exception {
        mockMvc.perform(post(LOGIN_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"pageNum\":1,\"pageSize\":500}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true));
        ArgumentCaptor<OperateLogQueryForm> captor = ArgumentCaptor.forClass(OperateLogQueryForm.class);
        verify(operateLogService).queryByPage(captor.capture());
        assertEquals(100L, captor.getValue().getOperateUserId());
        assertEquals(1, captor.getValue().getOperateUserType());
    }
}
